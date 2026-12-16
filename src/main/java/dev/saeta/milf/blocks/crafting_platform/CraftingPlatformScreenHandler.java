package dev.saeta.milf.blocks.crafting_platform;

import dev.saeta.milf.blocks.workbench.ImprovedWorkbenchBlockEntity;
import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public class CraftingPlatformScreenHandler extends AbstractContainerMenu {

    private CraftingPlatformBlockEntity blockEntity;

    public CraftingPlatformScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, buf));
    }

    public CraftingPlatformScreenHandler(int containerId, Inventory playerInventory, CraftingPlatformBlockEntity blockEntity) {
        super(MILFMenuTypes.CRAFTING_PLATFORM, containerId);

        this.blockEntity = blockEntity;

        int index = 0;

        for (int j = 0; j < 9; j++) {
            addSlot(new Slot(playerInventory, index++, 3 + j * 20, 3));
        }
    }


    public static CraftingPlatformBlockEntity getBlockEntity(Inventory playerInventory, RegistryFriendlyByteBuf buf){
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(buf.readBlockPos());
        if(blockEntity instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity) {
            return craftingPlatformBlockEntity;
        }
        return null;
    }

    public CraftingPlatformBlockEntity getBlockEntity(){
        return blockEntity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity.stillValid(player);
    }
}
