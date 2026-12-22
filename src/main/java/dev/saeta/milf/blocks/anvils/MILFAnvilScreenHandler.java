package dev.saeta.milf.blocks.anvils;

import dev.saeta.milf.blocks.AbstractWorldInteractionScreen;
import dev.saeta.milf.blocks.AbstractWorldInteractionScreenHandler;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockScreenHandler;
import dev.saeta.milf.client.blocks.world_interaction.AbstractWorldInteractionScreenController;
import dev.saeta.milf.registries.MILFMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec3;

public class MILFAnvilScreenHandler extends AbstractWorldInteractionScreenHandler<AbstractAnvilBlockEntity> {

    public MILFAnvilScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(MILFMenuTypes.ANVIL, containerId, playerInventory, buf, AbstractAnvilBlockEntity.class);
    }

    public MILFAnvilScreenHandler(int containerId, Inventory playerInventory, AbstractAnvilBlockEntity blockEntity) {
        super(MILFMenuTypes.ANVIL, containerId, playerInventory, blockEntity);
    }

}

