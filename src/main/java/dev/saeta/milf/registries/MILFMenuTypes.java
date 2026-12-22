package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.anvils.MILFAnvilScreen;
import dev.saeta.milf.blocks.anvils.MILFAnvilScreenHandler;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockScreen;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockScreenHandler;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformScreen;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformScreenHandler;
import dev.saeta.milf.blocks.tanning_rack.TanningRackScreen;
import dev.saeta.milf.blocks.tanning_rack.TanningRackScreenHandler;
import dev.saeta.milf.blocks.workbench.ImprovedWorkbenchScreen;
import dev.saeta.milf.blocks.workbench.ImprovedWorkbenchScreenHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFMenuTypes {

    private static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, MILostFavor.MOD_ID);

    public static MenuType<ImprovedWorkbenchScreenHandler> IMPROVED_WORKBENCH = registerExtended(MILostFavor.locate("improved_workbench"), ImprovedWorkbenchScreenHandler::new);
    public static MenuType<CraftingPlatformScreenHandler> CRAFTING_PLATFORM = registerExtended(MILostFavor.locate("crafting_platform"), CraftingPlatformScreenHandler::new);
    public static MenuType<ChoppingBlockScreenHandler> CHOPPING_BLOCK = registerExtended(MILostFavor.locate("chopping_block"), ChoppingBlockScreenHandler::new);
    public static MenuType<TanningRackScreenHandler> TANNING_RACK = registerExtended(MILostFavor.locate("tanning_rack"), TanningRackScreenHandler::new);
    public static MenuType<MILFAnvilScreenHandler> ANVIL = registerExtended(MILostFavor.locate("anvil"), MILFAnvilScreenHandler::new);

    private static <T extends AbstractContainerMenu> MenuType<T> register(ResourceLocation id, MenuType.MenuSupplier<T> factory) {
        MenuType<T> type = new MenuType<>(factory, FeatureFlags.VANILLA_SET);
        MENU_TYPES.register(id.getPath(), () -> type);
        return type;
    }

    public static <T extends AbstractContainerMenu> MenuType<T> registerExtended(ResourceLocation id, IContainerFactory<T> factory) {
        MenuType<T> type = IMenuTypeExtension.create(factory);
        MENU_TYPES.register(id.getPath(), () -> type);
        return type;
    }

    public static void register(IEventBus eventBus){
        MENU_TYPES.register(eventBus);
    }

    public static void registerClient(RegisterMenuScreensEvent event){
        event.register(MILFMenuTypes.IMPROVED_WORKBENCH, ImprovedWorkbenchScreen::new);
        event.register(MILFMenuTypes.CRAFTING_PLATFORM, CraftingPlatformScreen::new);
        event.register(MILFMenuTypes.CHOPPING_BLOCK, ChoppingBlockScreen::new);
        event.register(MILFMenuTypes.TANNING_RACK, TanningRackScreen::new);
        event.register(MILFMenuTypes.ANVIL, MILFAnvilScreen::new);

    }


}
