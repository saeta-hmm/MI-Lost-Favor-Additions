package dev.saeta.milf.blocks.chopping_block;

import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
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

public class ChoppingBlockScreenHandler extends AbstractContainerMenu {
    private ChoppingBlockBlockEntity blockEntity;

    public ChoppingBlockScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, buf));
    }

    public ChoppingBlockScreenHandler(int containerId, Inventory playerInventory, ChoppingBlockBlockEntity blockEntity) {
        super(MILFMenuTypes.CHOPPING_BLOCK, containerId);

        this.blockEntity = blockEntity;

    }


    public static ChoppingBlockBlockEntity getBlockEntity(Inventory playerInventory, RegistryFriendlyByteBuf buf){
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(buf.readBlockPos());
        if(blockEntity instanceof ChoppingBlockBlockEntity choppingBlockBlockEntity) {
            return choppingBlockBlockEntity;
        }
        return null;
    }

    public ChoppingBlockBlockEntity getBlockEntity(){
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
