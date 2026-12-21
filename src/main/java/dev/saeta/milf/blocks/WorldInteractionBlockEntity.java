package dev.saeta.milf.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class WorldInteractionBlockEntity extends BaseContainerBlockEntity {
    protected NonNullList<ItemStack> item = NonNullList.withSize(1, ItemStack.EMPTY);

    protected WorldInteractionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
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

    protected abstract void onInsert(ItemStack toInsert);

    protected abstract void onExtract(ItemStack toExtract);

    protected void extract(ItemStack toExtract){
        Block.popResourceFromFace(level, worldPosition, Direction.UP, toExtract);
    }

    public boolean tryInsert(ItemStack toInsert){
        if(item.getFirst().isEmpty() && !toInsert.isEmpty() && canPlaceItem(0, toInsert)) {
            if(!level.isClientSide){
                setItem(0, toInsert);
                onInsert(toInsert);
            }

            return true;
        }
        return false;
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
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, item, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        item = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, item, registries);
    }
}
