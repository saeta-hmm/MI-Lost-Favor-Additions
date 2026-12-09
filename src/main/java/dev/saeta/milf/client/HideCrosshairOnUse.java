package dev.saeta.milf.client;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class HideCrosshairOnUse {

    @SubscribeEvent
    public static void onRenderCrosshair(RenderGuiLayerEvent.Pre event) {

        if(event.getName() == VanillaGuiLayers.CROSSHAIR &&
                Minecraft.getInstance().player != null &&
                Minecraft.getInstance().player.isUsingItem() &&
                Minecraft.getInstance().player.getUseItem().is(MILFItemTags.HIDE_CROSSHAIR_ON_USE)
        ) {
            event.setCanceled(true);
        }

    }

}
