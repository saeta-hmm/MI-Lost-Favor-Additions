package dev.saeta.milf.blocks.workbench;

import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

public class ImprovedWorkbenchScreenHandler extends AbstractContainerMenu {


    private ImprovedWorkbenchBlockEntity blockEntity;
    private Runnable slotUpdateListener = ()->{};

    public ImprovedWorkbenchScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, buf));
    }

    public static ImprovedWorkbenchBlockEntity getBlockEntity(Inventory playerInventory, RegistryFriendlyByteBuf buf){
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(buf.readBlockPos());
        if(blockEntity instanceof ImprovedWorkbenchBlockEntity improvedWorkbenchBlockEntity) {
            return improvedWorkbenchBlockEntity;
        }
        return null;
    }

    public void setListener(Runnable listener){
        this.slotUpdateListener = listener;
    }


    public ImprovedWorkbenchScreenHandler(int containerId, Inventory playerInventory, ImprovedWorkbenchBlockEntity blockEntity) {
        super(MILFMenuTypes.IMPROVED_WORKBENCH, containerId);

        this.blockEntity = blockEntity;

        int index = 0;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                addSlot(new Slot(blockEntity, index++, 116 + j * 18, 8 + i * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return blockEntity.canInsert(stack);
                    }

                    @Override
                    public void setChanged() {
                        super.setChanged();
                        slotUpdateListener.run();
                    }
                });
            }
        }

        index = 0;

        for (int j = 0; j < 9; j++) {
            addSlot(new Slot(playerInventory, index++, 8 + j * 18, 145));
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlot(new Slot(playerInventory, index++, 8 + j * 18, 87 + i * 18));
            }
        }




    }


    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot clickedSlot = slots.get(index);
        if (!clickedSlot.hasItem()) return ItemStack.EMPTY;

        ItemStack clickedStack = clickedSlot.getItem();

        if (index < 9) {
            if (!this.moveItemStackTo(clickedStack, 9, 45, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(clickedStack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (clickedStack.isEmpty()) {
            clickedSlot.setByPlayer(ItemStack.EMPTY);
        } else {
            clickedSlot.setChanged();
        }

        clickedSlot.onTake(player, clickedStack);
        return clickedStack.copy();

    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity.stillValid(player);
    }

    @Override
    public void setItem(int slotId, int stateId, ItemStack stack) {
        super.setItem(slotId, stateId, stack);
        slotUpdateListener.run();
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        super.clicked(slotId, button, clickType, player);
        slotUpdateListener.run();
    }

    @Override
    public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
        super.initializeContents(stateId, items, carried);
        slotUpdateListener.run();
    }
}
