package dev.saeta.milf;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.saeta.milf.client.blocks.anvil.AnvilMinigame;
import dev.saeta.milf.client.deposits.DepositsRenderer;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.client.items.bound_spirit.BoundSpirit;
import dev.saeta.milf.client.items.drill.SteamDrillTooltipComponent;
import dev.saeta.milf.client.items.grecall_concoction.GrecallConcoction;
import dev.saeta.milf.client.items.mi_replacer.MIReplacer;
import dev.saeta.milf.client.items.mi_upgrader.MIUpgrader;
import dev.saeta.milf.client.items.ms_s_second_order.StaticEffectMultiBufferSource;
import dev.saeta.milf.client.items.stone_nose.StoneNoseItemDecorator;
import dev.saeta.milf.client.notifications.NotificationManager;
import dev.saeta.milf.client.shaping.Chiseling;
import dev.saeta.milf.client.shaping.Pottery;
import dev.saeta.milf.items.mi.MILFSteamDrillTooltipData;
import dev.saeta.milf.registries.MILFFluids;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFMenuTypes;
import dev.saeta.milf.registries.client.MILFEntityRenderers;
import dev.saeta.milf.registries.client.MILFModelLayerLocations;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;

@Mod(value = MILostFavor.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class MILostFavorClient {
    public MILostFavorClient(IEventBus modBus, ModContainer container) {

        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modBus.addListener(MILFFluids::registerClient);

        NeoForge.EVENT_BUS.addListener(Chiseling::onRenderHand);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {

    }

    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event){
        MILFEntityRenderers.register(event);
    }

    @SubscribeEvent
    public static void registerModelLayerLocations(EntityRenderersEvent.RegisterLayerDefinitions event){
        MILFModelLayerLocations.register(event);
    }

    @SubscribeEvent
    private static void registerClientTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(MILFSteamDrillTooltipData.class, SteamDrillTooltipComponent::new);
    }

    @SubscribeEvent
    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(AnvilMinigame.ID, AnvilMinigame::render);
        event.registerAboveAll(Chiseling.ID, Chiseling::render);
        event.registerAboveAll(Pottery.ID, Pottery::render);
        event.registerAboveAll(NotificationManager.ID, NotificationManager::render);
        event.registerAboveAll(MIUpgrader.ID, MIUpgrader::render);
        event.registerAboveAll(MIReplacer.ID, MIReplacer::render);
        event.registerAboveAll(BoundSpirit.ID, BoundSpirit::render);

        event.registerBelow(VanillaGuiLayers.CROSSHAIR, GrecallConcoction.ID, GrecallConcoction::render);
        event.registerBelow(VanillaGuiLayers.CROSSHAIR, DepositsRenderer.ID, DepositsRenderer::render);

    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        MILFMenuTypes.registerClient(event);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(
                event.getResourceProvider(),
                MILostFavor.locate("highlight_rendertype"),
                DefaultVertexFormat.POSITION_TEX_COLOR),
                shaderInstance -> HighlightRenderer.highlightShader = shaderInstance
        );

        event.registerShader(new ShaderInstance(
                        event.getResourceProvider(),
                        MILostFavor.locate("static_rendertype"),
                        DefaultVertexFormat.POSITION_COLOR),
                shaderInstance -> StaticEffectMultiBufferSource.staticShader = shaderInstance
        );
    }

    @SubscribeEvent
    private static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        event.register(MILFItems.STONE_NOSE, new StoneNoseItemDecorator());
    }

    @SubscribeEvent
    private static void onReloadClientResources(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener( (ResourceManagerReloadListener) resourceManager -> {
            HighlightRenderer.onReload();
        });
    }

}
