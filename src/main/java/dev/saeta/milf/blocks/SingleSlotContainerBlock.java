package dev.saeta.milf.blocks;

import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public abstract class SingleSlotContainerBlock extends BaseEntityBlock {
    public SingleSlotContainerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        var blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof SingleSlotContainerBlockEntity singleSlotContainerBlockEntity) {

            if(player.isShiftKeyDown() && stack.isEmpty() && singleSlotContainerBlockEntity.tryExtract()){
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if(singleSlotContainerBlockEntity.tryInsert(stack.copyWithCount(1))){
                if(!level.isClientSide){
                    stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if(singleSlotContainerBlockEntity.tryInsert(player.getOffhandItem().copyWithCount(1))){
                if(!level.isClientSide){
                    player.getOffhandItem().shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (!level.isClientSide()) {

                if(singleSlotContainerBlockEntity.canOpen(player)) {
                    player.openMenu(singleSlotContainerBlockEntity, pos);

                }
            }

            return ItemInteractionResult.CONSUME;
        }



        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if(!state.is(newState.getBlock())) {

            if (level.getBlockEntity(pos) instanceof SingleSlotContainerBlockEntity singleSlotContainerBlockEntity) {
                Containers.dropContents(level, pos, singleSlotContainerBlockEntity);
            }

        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
