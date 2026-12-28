package dev.saeta.milf.items;

import aztech.modern_industrialization.machines.MachineBlockEntity;
import dev.saeta.handbaglib.util.CommonUtil;
import dev.saeta.handbaglib.util.Materials;
import dev.saeta.handbaglib.util.RecipeUtil;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipe;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipeInput;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.NotificationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.Optional;

public class MIUpgraderItem extends Item {
    public MIUpgraderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        Player player = context.getPlayer();

        Optional<RecipeHolder<MIUpgraderRecipe>> recipeHolder = findRecipe(level, level.getBlockState(blockPos));

        if (recipeHolder.isEmpty() || player == null) return InteractionResult.PASS;

        MIUpgraderRecipe recipe = recipeHolder.get().value();

        if (!(recipe.outputBlock().getItem() instanceof BlockItem outputItem)) {
            return InteractionResult.PASS;
        }

        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        var withdrawal = Materials.withdraw(player, getRequiredMaterials(recipe), 0);

        if (!withdrawal.isComplete()) {
            notifyMissing(player, withdrawal.missing());
            return InteractionResult.FAIL;
        }

        if (!upgradeBlock(serverLevel, blockPos, outputItem.getBlock().defaultBlockState())) {
            withdrawal.refund();
            return InteractionResult.FAIL;
        }

        playUpgradeEffects(serverLevel, blockPos);

        return InteractionResult.CONSUME;
    }

    protected Optional<RecipeHolder<MIUpgraderRecipe>> findRecipe(Level level, BlockState state) {
        return RecipeUtil.getValidRecipe(level, MILFRecipeTypes.MI_UPGRADER, new MIUpgraderRecipeInput(new ItemStack(state.getBlock())));
    }

    protected List<SizedIngredient> getRequiredMaterials(MIUpgraderRecipe recipe) {
        return recipe.upgradeMaterials();
    }

    protected void notifyMissing(Player player, List<ItemStack> missingItems) {
        if (player instanceof ServerPlayer serverPlayer) {
            NotificationUtil.sendMissingItems(serverPlayer, missingItems, "milf.mi_upgrader.missing_item");
        }
    }

    protected boolean upgradeBlock(Level level, BlockPos pos, BlockState newState) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity == null) {
            level.setBlockAndUpdate(pos, newState);
            return true;
        }

        return replaceKeepingBlockEntityData(blockEntity, level, pos, newState);
    }

    protected boolean replaceKeepingBlockEntityData(BlockEntity blockEntity, Level level, BlockPos pos, BlockState newState) {
        if (!canTakeData(blockEntity, pos, newState)) return false;

        CompoundTag data = blockEntity.saveWithoutMetadata(level.registryAccess());

        level.removeBlockEntity(pos);
        level.setBlockAndUpdate(pos, newState);

        BlockEntity newBlockEntity = level.getBlockEntity(pos);

        if (newBlockEntity instanceof MachineBlockEntity newMachine && blockEntity instanceof MachineBlockEntity) {
            newMachine.load(data, level.registryAccess(), true);
        } else {
            newBlockEntity.loadWithComponents(data, level.registryAccess());
            newBlockEntity.setChanged();
        }

        return true;
    }

    protected boolean canTakeData(BlockEntity blockEntity, BlockPos pos, BlockState newState) {
        if (!(newState.getBlock() instanceof EntityBlock entityBlock)) return false;

        BlockEntity candidate = entityBlock.newBlockEntity(pos, newState);

        return candidate != null && (!(blockEntity instanceof MachineBlockEntity) || candidate instanceof MachineBlockEntity);
    }

    protected void playUpgradeEffects(ServerLevel level, BlockPos pos) {
        CommonUtil.particleFrame(ParticleTypes.INSTANT_EFFECT, new Vec3(pos.getX(), pos.getY(), pos.getZ()), new Vec3(1, 1, 1), level);
        level.playSound(null, pos.above(), MILFSounds.MI_UPGRADER, SoundSource.BLOCKS, 1f, 1f);
    }
}
