package dev.saeta.milf.blocks.anvils;

import dev.saeta.milf.blocks.AbstractWorldInteractionScreenHandler;
import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

public class MILFAnvilScreenHandler extends AbstractWorldInteractionScreenHandler<AbstractAnvilBlockEntity> {

    public MILFAnvilScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(MILFMenuTypes.ANVIL, containerId, playerInventory, buf, AbstractAnvilBlockEntity.class);
    }

    public MILFAnvilScreenHandler(int containerId, Inventory playerInventory, AbstractAnvilBlockEntity blockEntity) {
        super(MILFMenuTypes.ANVIL, containerId, playerInventory, blockEntity);
    }

}

