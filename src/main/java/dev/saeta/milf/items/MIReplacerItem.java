package dev.saeta.milf.items;

import dev.saeta.handbaglib.util.CommonUtil;
import dev.saeta.handbaglib.util.Materials;
import dev.saeta.handbaglib.util.ServerScheduler;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.NotificationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

public class MIReplacerItem extends Item {
    public static final int MAX_CONNECTED_BLOCKS = 109 * 5;
    private static final int KEPT_IN_OFFHAND = 1;

    public MIReplacerItem(Properties properties) {
        super(properties);
    }

    public static Optional<BlockItem> getReplacement(BlockState target, ItemStack offhand) {
        if (!target.is(MILFBlockTags.MI_REPLACER_BLOCKS)) return Optional.empty();
        if (!(offhand.getItem() instanceof BlockItem blockItem)) return Optional.empty();

        Block replacement = blockItem.getBlock();
        if (replacement == target.getBlock() || !replacement.defaultBlockState().is(MILFBlockTags.MI_REPLACER_BLOCKS)) {
            return Optional.empty();
        }

        return Optional.of(blockItem);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState targetState = level.getBlockState(clickedPos);

        var replacement = getReplacement(targetState, player.getOffhandItem());
        if (replacement.isEmpty()) return InteractionResult.PASS;

        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        BlockItem replacementItem = replacement.get();
        BlockPos[] positions = collectTargets(level, clickedPos);

        List<ItemStack> missing = Materials.missing(player, List.of(SizedIngredient.of(replacementItem, positions.length)), KEPT_IN_OFFHAND);
        if (!missing.isEmpty()) {
            notifyMissing(player, missing);
            return InteractionResult.FAIL;
        }

        scheduleReplacement(serverLevel, player, replacementItem, targetState.getBlock(), positions);

        return InteractionResult.CONSUME;
    }

    protected BlockPos[] collectTargets(Level level, BlockPos origin) {
        BlockPos[] positions = CommonUtil.getConnectedBlocks(level, origin, MAX_CONNECTED_BLOCKS);
        Arrays.sort(positions, Comparator.comparingDouble(pos -> pos.distSqr(origin)));

        return positions;
    }

    protected void notifyMissing(Player player, List<ItemStack> missingItems) {
        if (player instanceof ServerPlayer serverPlayer) {
            NotificationUtil.sendMissingItems(serverPlayer, missingItems, "milf.mi_replacer.missing_item");
        }
    }

    protected void scheduleReplacement(ServerLevel level, Player player, BlockItem replacement, Block target, BlockPos[] positions) {
        BooleanSupplier[] steps = new BooleanSupplier[positions.length];

        for (int i = 0; i < positions.length; i++) {
            BlockPos pos = positions[i];
            int step = i + 1;

            steps[i] = () -> replaceBlock(level, player, replacement, target, pos, step);
        }

        ServerScheduler.scheduleTaskBundleWithExitPredicate(0, steps);
    }

    protected boolean replaceBlock(ServerLevel level, Player player, BlockItem replacement, Block target, BlockPos pos, int step) {
        if (!player.isAlive()) return false;

        BlockState oldState = level.getBlockState(pos);

        if (!oldState.is(target)) return true;

        if (!consumeReplacement(player, replacement)) return false;

        giveOrDrop(player, new ItemStack(oldState.getBlock()));
        level.setBlockAndUpdate(pos, replacement.getBlock().defaultBlockState());
        playReplaceEffects(level, pos, step);

        return true;
    }

    protected boolean consumeReplacement(Player player, BlockItem replacement) {
        return Materials.withdraw(player, List.of(SizedIngredient.of(replacement, 1)), KEPT_IN_OFFHAND).isComplete();
    }

    protected void giveOrDrop(Player player, ItemStack stack) {
        player.getInventory().add(stack);

        if (!stack.isEmpty()) {
            player.spawnAtLocation(stack);
        }
    }

    protected void playReplaceEffects(ServerLevel level, BlockPos pos, int step) {
        CommonUtil.particleFrame(ParticleTypes.INSTANT_EFFECT, new Vec3(pos.getX(), pos.getY(), pos.getZ()), new Vec3(1, 1, 1), level);
        level.playSound(
                null,
                pos,
                MILFSounds.MI_REPLACER,
                SoundSource.BLOCKS,
                Mth.clamp(0.8f + step * 0.005f, 0.8f, 1.2f),
                Mth.clamp(0.4f + step * 0.01f, 0.4f, 1.7f)
        );
    }
}
