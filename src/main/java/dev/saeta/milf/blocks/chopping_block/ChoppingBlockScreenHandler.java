package dev.saeta.milf.blocks.chopping_block;

import dev.saeta.milf.blocks.AbstractWorldInteractionScreenHandler;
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

public class ChoppingBlockScreenHandler extends AbstractWorldInteractionScreenHandler<ChoppingBlockBlockEntity> {

    public ChoppingBlockScreenHandler(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(MILFMenuTypes.CHOPPING_BLOCK, containerId, playerInventory, buf, ChoppingBlockBlockEntity.class);
    }

    public ChoppingBlockScreenHandler(int containerId, Inventory playerInventory, ChoppingBlockBlockEntity blockEntity) {
        super(MILFMenuTypes.CHOPPING_BLOCK, containerId, playerInventory, blockEntity);
    }

}
