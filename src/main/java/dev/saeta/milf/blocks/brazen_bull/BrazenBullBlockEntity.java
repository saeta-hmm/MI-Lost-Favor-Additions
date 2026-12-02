package dev.saeta.milf.blocks.brazen_bull;

import dev.saeta.milf.blocks.AbstractBEItemHandler;
import dev.saeta.milf.blocks.ItemHandlerBlockEntity;
import dev.saeta.milf.blocks.clay_crucible.ClayCrucibleBlockEntity;
import dev.saeta.milf.blocks.fire_pit.FirePitBlock;
import dev.saeta.milf.blocks.fire_pit.FirePitBlockEntity;
import dev.saeta.milf.registries.MILFBlockEntities;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.util.RecipeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class BrazenBullBlockEntity extends ItemHandlerBlockEntity {

    private boolean imDead = false;
    private int ticks = 0;

    private final AbstractBEItemHandler itemHandler = new AbstractBEItemHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            if(level == null) return;

            if (!level.isClientSide()) {
                BlockState state = getBlockState();

                if(state.is(MILFBlocks.BRAZEN_BULL) && !imDead) {
                    if(itemHandler.getStackInSlot(slot).isEmpty()) {
                        level.setBlock(worldPosition, getBlockState().setValue(BrazenBullBlock.KISU_INSIDE, false), BrazenBullBlock.UPDATE_ALL);
                    } else {
                        level.setBlock(worldPosition, getBlockState().setValue(BrazenBullBlock.KISU_INSIDE, true), BrazenBullBlock.UPDATE_ALL);
                    }
                }

            }


            setChanged();
        }

        @Override
        protected boolean testInput(ItemStack stack) {
            return !stack.isEmpty();
        }


        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if(level == null || stack.isEmpty()) return false;


            return stack.is(MILFBlocks.KISUNY_PLUSH.asItem());

        }
    };

    public BrazenBullBlockEntity(BlockPos pos, BlockState blockState) {
        super(MILFBlockEntities.BRAZEN_BULL.get(), pos, blockState);
    }

    @Override
    public void dropContent(BlockPos pos, Level level) {
        imDead = true;
        super.dropContent(pos, level);
    }

    @Override
    public AbstractBEItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public boolean shouldDropContent() {
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BrazenBullBlockEntity brazenBullBlockEntity){
        brazenBullBlockEntity.tick();
    }

    private void tick(){
        if(level == null) return;
        if(itemHandler.getStackInSlot(0).isEmpty()) return;
        if(!(level.getBlockEntity(worldPosition.below()) instanceof FirePitBlockEntity firePitBlockEntity)) return;
        if(!firePitBlockEntity.isLit()) return;

        ticks++;

        if(ticks % 100 == 0){
            ticks = 0;
            level.playSound(null, worldPosition,
                    SoundEvents.GOAT_SCREAMING_AMBIENT, SoundSource.BLOCKS, 1f, 0.2f + level.getRandom().nextFloat() / 3);
        }


    }

    @Override
    public @NotNull BlockPos getOutputPos() {
        return worldPosition;
    }

    @Override
    public Direction getOutputDirection() {
        return Direction.UP;
    }
}
