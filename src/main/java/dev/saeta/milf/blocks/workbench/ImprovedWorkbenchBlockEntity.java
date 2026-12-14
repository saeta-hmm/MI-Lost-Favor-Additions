package dev.saeta.milf.blocks.workbench;

import blusunrize.immersiveengineering.common.register.IEItems;
import dev.saeta.milf.registries.MILFBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ImprovedWorkbenchBlockEntity extends BaseContainerBlockEntity{

    private NonNullList<ItemStack> blueprints = NonNullList.withSize(9, ItemStack.EMPTY);

    public ImprovedWorkbenchBlockEntity(BlockPos pos, BlockState blockState) {
        super(MILFBlockEntities.IMPROVED_WORKBENCH.get(), pos, blockState);
    }

    public boolean canInsert(ItemStack stack) {
        return stack.is(IEItems.Misc.BLUEPRINT.get());
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.milf.improved_workbench");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return blueprints;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.blueprints = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ImprovedWorkbenchScreenHandler(containerId, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return blueprints.size();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, blueprints, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        blueprints = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, blueprints, registries);
    }
}
