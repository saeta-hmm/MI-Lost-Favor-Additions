package dev.saeta.milf.blocks.tanning_rack;

import dev.saeta.milf.blocks.AbstractWorldInteractionScreenHandler;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class TanningRackScreenHandler extends AbstractWorldInteractionScreenHandler<TanningRackBlockEntity> {
    public TanningRackScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(MILFMenuTypes.TANNING_RACK, containerId, playerInventory, buf, TanningRackBlockEntity.class);
    }

    public TanningRackScreenHandler(int containerId, Inventory playerInventory, TanningRackBlockEntity blockEntity) {
        super(MILFMenuTypes.TANNING_RACK, containerId, playerInventory, blockEntity);
    }
}
