package dev.saeta.milf.blocks.tanning_rack;

import dev.saeta.milf.blocks.AbstractWorldInteractionScreenHandler;
import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

public class TanningRackScreenHandler extends AbstractWorldInteractionScreenHandler<TanningRackBlockEntity> {
    public TanningRackScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(MILFMenuTypes.TANNING_RACK, containerId, playerInventory, buf, TanningRackBlockEntity.class);
    }

    public TanningRackScreenHandler(int containerId, Inventory playerInventory, TanningRackBlockEntity blockEntity) {
        super(MILFMenuTypes.TANNING_RACK, containerId, playerInventory, blockEntity);
    }
}
