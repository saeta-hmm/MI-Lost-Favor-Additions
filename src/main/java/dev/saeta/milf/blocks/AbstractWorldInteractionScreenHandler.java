package dev.saeta.milf.blocks;

import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class AbstractWorldInteractionScreenHandler<BE extends SingleSlotContainerBlockEntity> extends AbstractContainerMenu {
    private final BE blockEntity;

    protected AbstractWorldInteractionScreenHandler(MenuType<?> menuType, int containerId, Inventory inventory, BE blockEntity) {
        super(menuType, containerId);
        this.blockEntity = blockEntity;
    }

    protected AbstractWorldInteractionScreenHandler(MenuType<?> menuType, int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf, Class<BE> blockEntityClass) {
        this(menuType, containerId, playerInventory, readBlockEntity(playerInventory, buf, blockEntityClass));
    }

    private static <BE extends SingleSlotContainerBlockEntity> BE readBlockEntity(Inventory playerInventory, RegistryFriendlyByteBuf buf, Class<BE> blockEntityClass) {

        BlockPos blockPos = buf.readBlockPos();
        BlockEntity be = playerInventory.player.level().getBlockEntity(blockPos);

        return blockEntityClass.isInstance(be) ? blockEntityClass.cast(be) : null;
    }

    public BE getBlockEntity(){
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
