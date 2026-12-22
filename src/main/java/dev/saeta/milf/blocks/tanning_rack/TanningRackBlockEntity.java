package dev.saeta.milf.blocks.tanning_rack;

import dev.saeta.milf.blocks.WorldInteractionBlockEntity;
import dev.saeta.milf.recipes.SingleRecipeInput;
import dev.saeta.milf.recipes.tanning_rack.TanningRackRecipe;
import dev.saeta.milf.registries.MILFBlockEntities;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.util.RecipeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class TanningRackBlockEntity extends WorldInteractionBlockEntity {

    private int segmentsMask = 0;

    private final static int VALUE_MASK = (1 << 3) - 1;

    public TanningRackBlockEntity(BlockPos pos, BlockState blockState) {
        super(MILFBlockEntities.TANNING_RACK.get(), pos, blockState);
    }

    public int getSegmentProgress(int index){
        return (segmentsMask >>> (index*3)) & VALUE_MASK;
    }

    public void setSegmentProgress(int index, int value){
        segmentsMask = (segmentsMask & ~(VALUE_MASK << index*3)) | ((value & VALUE_MASK) << index*3);
    }

    public void handleSegment(Player player, int index, int hitValue){

        if(index < 0 || index > 8) return;

        if(getSegmentProgress(index) != 7){
            setSegmentProgress(index, Mth.clamp(getSegmentProgress(index) + hitValue, 0, 7));
            int progress = getSegmentProgress(index);

            if((progress ==2 || progress == 7) && !level.isClientSide){
                level.playSound(
                        null,
                        worldPosition,
                        SoundEvents.BEEHIVE_SHEAR,
                        SoundSource.BLOCKS,
                        0.42f + getProgressSum() / 63f / 6f,
                        0.5f + 0.15f*progress + level.getRandom().nextFloat() / 4 + getProgressSum() / 63f / 8f
                );

                player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                player.inventoryMenu.broadcastChanges();
            }


            if(areAllSegmentsHandled()){
                craft();
                segmentsMask = 0;
            }

            setChanged();
        }
    }

    public boolean areAllSegmentsHandled(){
        return (segmentsMask & (1 << (9 * 3)) - 1) == (1 << (9 * 3)) - 1;
    }

    private int getProgressSum(){
        int sum = 0;
        for(int i = 0; i < 9; i++){
            sum += getSegmentProgress(i);
        }
        return sum;
    }

    public void craft(){
        if(currentRecipeId==null){return;}

        var currentRecipe = level.getRecipeManager().byKey(currentRecipeId);
        if(currentRecipe.isEmpty())return;

        var recipe = currentRecipe.get().value();

        if(!(recipe instanceof TanningRackRecipe tanningRackRecipe)){ return;}

        ItemStack output = tanningRackRecipe.output().copy();

        for(int i = 0; i < output.getCount(); ++i){
            Block.popResourceFromFace(level, worldPosition, getBlockState().getValue(TanningRackBlock.FACING), output.copyWithCount(1));
        }


        setItem(0, ItemStack.EMPTY);

    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new TanningRackScreenHandler(containerId, inventory, this);
    }

    @Override
    protected void onInsert(ItemStack toInsert) {
        level.playSound(
                null,
                worldPosition,
                SoundEvents.BUNDLE_INSERT,
                SoundSource.BLOCKS,
                1.2f,
                0.8f
        );
    }

    @Override
    protected void onExtract(ItemStack toExtract) {
        level.playSound(
                null,
                worldPosition,
                SoundEvents.BUNDLE_REMOVE_ONE,
                SoundSource.BLOCKS,
                1.2f,
                0.8f
        );
    }

    @Override
    protected void updateCurrentRecipeId() {
        var holder = RecipeUtil.getValidRecipe(level, MILFRecipeTypes.TANNING_RACK, new SingleRecipeInput(getItem(0)));
        currentRecipeId = holder.map(RecipeHolder::id).orElse(null);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if(!getItem(slot).isEmpty()){ return false; }
        var holder = RecipeUtil.getValidRecipe(level, MILFRecipeTypes.TANNING_RACK, new SingleRecipeInput(stack));
        return holder.isPresent();
    }


    @Override
    public boolean canOpen(Player player) {
        if(currentRecipeId==null){return false;}

        if(getBlockState().getValue(TanningRackBlock.FACING).getOpposite() != player.getDirection()) return false;

        var currentRecipe = level.getRecipeManager().byKey(currentRecipeId);
        if(currentRecipe.isEmpty())return false;

        var recipe = currentRecipe.get().value();

        if(!(recipe instanceof TanningRackRecipe tanningRackRecipe)){ return false;}

        ItemStack tool = player.getMainHandItem();

        return worldPosition.distToCenterSqr(player.position()) < 2 && tanningRackRecipe.tool().test(tool);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putInt("segmentsMask", segmentsMask);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if(tag.contains("segmentsMask")){
            segmentsMask = tag.getInt("segmentsMask");
        }

    }

}
