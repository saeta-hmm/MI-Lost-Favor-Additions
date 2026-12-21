package dev.saeta.milf.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public interface SingleSlotContainerBlock {

    default ItemInteractionResult handleUseItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult){
        var blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof WorldInteractionBlockEntity worldInteractionBlockEntity) {

            if(player.isShiftKeyDown() && stack.isEmpty() && worldInteractionBlockEntity.tryExtract()){
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if(worldInteractionBlockEntity.tryInsert(stack.copyWithCount(1))){
                if(!level.isClientSide){
                    stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if(worldInteractionBlockEntity.tryInsert(player.getOffhandItem().copyWithCount(1))){
                if(!level.isClientSide){
                    player.getOffhandItem().shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (!level.isClientSide()) {

                if(worldInteractionBlockEntity.canOpen(player)) {
                    player.openMenu(worldInteractionBlockEntity, pos);

                }
            }

            return ItemInteractionResult.CONSUME;
        }



        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    default void handleOnRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston){
        if(!state.is(newState.getBlock())) {

            if (level.getBlockEntity(pos) instanceof WorldInteractionBlockEntity worldInteractionBlockEntity) {
                Containers.dropContents(level, pos, worldInteractionBlockEntity);
            }

        }
    }
}
