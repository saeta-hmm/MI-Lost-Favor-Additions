package dev.saeta.milf.items;

import aztech.modern_industrialization.machines.MachineBlockEntity;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipeInput;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.CommonUtil;
import dev.saeta.milf.util.NotificationUtil;
import dev.saeta.milf.util.RecipeUtil;
import dev.saeta.milf.util.ServerScheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.function.BooleanSupplier;

public class MIReplacerItem extends Item {
    public MIReplacerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);
        Direction direction = context.getClickedFace();

        if(!blockState.is(MILFBlockTags.MI_REPLACER_BLOCKS)) return InteractionResult.PASS;

        Player player = context.getPlayer();

        var outputBlockItemsStack = player.getOffhandItem();


        if (!(outputBlockItemsStack.getItem() instanceof BlockItem blockItem)) {
            return InteractionResult.PASS;
        }

        if(!blockItem.getBlock().defaultBlockState().is(MILFBlockTags.MI_REPLACER_BLOCKS)){
            return InteractionResult.PASS;
        }


        var posArray = CommonUtil.getConnectedBlocks(level, blockPos, 109*5);

        Arrays.sort(posArray, Comparator.comparingDouble(pos -> pos.distSqr(blockPos)));

        var checkResult = CommonUtil.checkAndRemoveItems(
                player,
                new ArrayList<>(List.of(new ItemStack[]{outputBlockItemsStack.copyWithCount(posArray.length)})),
                true
        );

        if(checkResult.isEnough()){
            var newBlockState = blockItem.getBlock().defaultBlockState();

            if(level instanceof ServerLevel serverLevel){

                int delayTicks = 1;

                ArrayDeque<BooleanSupplier> runnables = new ArrayDeque<>();

                for(BlockPos pos: posArray){
                    int finalDelayTicks = delayTicks;
                    runnables.addLast(() -> {

                        if(!player.isCreative() && player.getInventory().clearOrCountMatchingItems(
                                itemStack -> itemStack.is(blockItem),
                                1,
                                player.inventoryMenu.getCraftSlots()
                        ) == 0) {
                            return false;
                        }


                        BlockState oldState = level.getBlockState(pos);

                        Block.popResourceFromFace(level, blockPos, direction, new ItemStack(oldState.getBlock()));

                        serverLevel.setBlockAndUpdate(pos, newBlockState);
                        CommonUtil.particleFrame(ParticleTypes.INSTANT_EFFECT, new Vec3(pos.getX(), pos.getY(), pos.getZ()), new Vec3(1,1,1), serverLevel);
                        serverLevel.playSound(null, pos, MILFSounds.MI_UPGRADER, SoundSource.BLOCKS, Mth.clamp(0.8f+ finalDelayTicks *0.005f, 0.8f, 1.2f), Mth.clamp(0.4f+ finalDelayTicks *0.01f, 0.4f, 1.7f));

                        return true;
                    });

                    delayTicks++;
                }

                ServerScheduler.scheduleTaskBundleWithExitPredicate(0, runnables.toArray(new BooleanSupplier[0]));

            }


            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {

            if(context.getPlayer() instanceof ServerPlayer serverPlayer){
                int delay = 0;
                for(ItemStack missingItem : checkResult.missingItems()){

                    ServerScheduler.scheduleTask(delay, () -> {
                        NotificationUtil.sendNotification(serverPlayer, Component.translatable("milf.mi_upgrader.missing_item", missingItem.getItem().getDescription(), missingItem.getCount()), 60);
                    });

                    delay+=5;

                }
            }

            return InteractionResult.FAIL;
        }


    }
}
