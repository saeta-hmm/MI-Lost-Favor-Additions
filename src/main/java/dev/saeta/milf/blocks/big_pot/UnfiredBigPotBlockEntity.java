package dev.saeta.milf.blocks.big_pot;

import dev.saeta.milf.blocks.UnfiredBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class UnfiredBigPotBlockEntity extends UnfiredBlockEntity {

    public UnfiredBigPotBlockEntity(BlockPos pos, BlockState blockState) {
        super(pos, blockState);
    }

    @Override
    protected void handleRecipeOutput(BlockItem blockItem) {
        level.setBlock(worldPosition, blockItem.getBlock().defaultBlockState(), Block.UPDATE_ALL);

    }
}
