package dev.saeta.milf.blocks;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class WorldInteractionBlockEntity extends BaseContainerBlockEntity {
    protected ResourceLocation currentRecipeId;
    protected NonNullList<ItemStack> item = NonNullList.withSize(1, ItemStack.EMPTY);

    protected WorldInteractionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    protected abstract void onInsert(ItemStack toInsert);

    protected abstract void onExtract(ItemStack toExtract);

    protected abstract void updateCurrentRecipeId();

    public abstract boolean canPlaceItem(int slot, ItemStack stack);

    protected void extract(ItemStack toExtract){
        Block.popResourceFromFace(level, worldPosition, Direction.UP, toExtract);
    }

    public boolean tryInsert(ItemStack toInsert){
        if(item.getFirst().isEmpty() && !toInsert.isEmpty() && canPlaceItem(0, toInsert)) {
            if(!level.isClientSide){
                ItemStack itemToSet = modifyInsertStack(toInsert);
                setItem(0, itemToSet);
                onInsert(itemToSet);
            }

            return true;
        }
        return false;
    }

    protected ItemStack modifyInsertStack(ItemStack toInsert){
        return toInsert;
    }

    public boolean tryExtract(){
        if(!item.getFirst().isEmpty()){
            if(!level.isClientSide){
                ItemStack toExtract = removeItem(0, 1);
                onExtract(toExtract);
                extract(toExtract);
            }

            return true;
        }
        return false;
    }

    public boolean isEmpty(){
        return getItem(0).isEmpty();
    }

    public Optional<ResourceLocation> getCurrentRecipeId() {
        return Optional.ofNullable(currentRecipeId);
    }

    public void dropContent(){
        for (int i = 0; i < getContainerSize(); i++) {
            if(getItem(i).isEmpty()) continue;
            ItemStack toExtract = removeItem(0, getItem(i).getCount());
            onExtract(toExtract);
            extract(toExtract);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.literal("The helly?");
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return item;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        item =  items;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean stillValid(Player player) {
        Level level = getLevel();
        if (level == null) {
            return false;
        } else {
            return level.getBlockEntity(worldPosition) == this
                    && player.canInteractWithBlock(worldPosition, -2)
                    && !player.getMainHandItem().isEmpty()
                    && (currentRecipeId==null || canOpen(player));
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if(level != null && !level.isClientSide() && level.isLoaded(worldPosition)){
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
        updateCurrentRecipeId();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, item, registries);
        if(currentRecipeId != null){
            tag.putString("currentRecipeId", currentRecipeId.toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        item = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, item, registries);
        if(tag.contains("currentRecipeId")){
            currentRecipeId = ResourceLocation.tryParse(tag.getString("currentRecipeId"));
        }
    }
}
