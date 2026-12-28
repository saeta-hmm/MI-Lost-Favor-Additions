package dev.saeta.milf.registries.client;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntityRenderer;
import dev.saeta.milf.blocks.pot_bellows.PotBellowsBlockEntityRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class MILFModelLayerLocations {

    public static final ModelLayerLocation POT_BELLOWS = new ModelLayerLocation(MILostFavor.locate("pot_bellows"), "pot_bellows");
    public static final ModelLayerLocation CRAFTING_PLATFORM = new ModelLayerLocation(MILostFavor.locate("crafting_platform"), "crafting_platform");


    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {

        event.registerLayerDefinition(MILFModelLayerLocations.POT_BELLOWS, PotBellowsBlockEntityRenderer::createLayer);
        event.registerLayerDefinition(MILFModelLayerLocations.CRAFTING_PLATFORM, CraftingPlatformBlockEntityRenderer::createLayer);

    }
}
