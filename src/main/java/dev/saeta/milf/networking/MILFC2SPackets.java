package dev.saeta.milf.networking;

import dev.saeta.milf.networking.payloads.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class MILFC2SPackets {

    public static void register(RegisterPayloadHandlersEvent event){
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(AnvilHitPayload.TYPE, AnvilHitPayload.CODEC, AnvilHitPayload.getPayloadHandler());

        registrar.playToServer(ShapeableHitPayload.TYPE, ShapeableHitPayload.CODEC, ShapeableHitPayload.getPayloadHandler());

        registrar.playToServer(ShapingStartPayload.TYPE, ShapingStartPayload.CODEC, ShapingStartPayload.getPayloadHandler());

        registrar.playToServer(BasinStirPayload.TYPE, BasinStirPayload.CODEC, BasinStirPayload.getPayloadHandler());

        registrar.playToServer(BasinStirSyncPayload.TYPE, BasinStirSyncPayload.CODEC, BasinStirSyncPayload.getPayloadHandler());

        registrar.playToServer(ThrowPayload.TYPE, ThrowPayload.CODEC, ThrowPayload.getPayloadHandler());

        registrar.playToServer(ClunkyDrillModePayload.TYPE, ClunkyDrillModePayload.CODEC, ClunkyDrillModePayload.getPayloadHandler());

        registrar.playToServer(FireStrikerUsePayload.TYPE, FireStrikerUsePayload.CODEC, FireStrikerUsePayload.getPayloadHandler());

        registrar.playToServer(GrecallConcoctionResponsePayload.TYPE, GrecallConcoctionResponsePayload.CODEC, GrecallConcoctionResponsePayload.getPayloadHandler());

        registrar.playToServer(GravesUpdateRequestPayload.TYPE, GravesUpdateRequestPayload.CODEC, GravesUpdateRequestPayload.getPayloadHandler());

        registrar.playToServer(MSSSecondOrderPayload.TYPE, MSSSecondOrderPayload.CODEC, MSSSecondOrderPayload.getPayloadHandler());

        registrar.playToServer(StoneNoseUsePayload.TYPE, StoneNoseUsePayload.CODEC, StoneNoseUsePayload.getPayloadHandler());

        registrar.playToServer(ImprovedWorkbenchCraftPayload.TYPE, ImprovedWorkbenchCraftPayload.CODEC, ImprovedWorkbenchCraftPayload.getPayloadHandler());

        registrar.playToServer(SetCraftingPlatformItemPayload.TYPE, SetCraftingPlatformItemPayload.CODEC, SetCraftingPlatformItemPayload.getPayloadHandler());

        registrar.playToServer(FillCraftingPlatformPayload.TYPE, FillCraftingPlatformPayload.CODEC, FillCraftingPlatformPayload.getPayloadHandler());

        registrar.playToServer(ChoppingBlockHitPayload.TYPE, ChoppingBlockHitPayload.CODEC, ChoppingBlockHitPayload.getPayloadHandler());

        registrar.playToServer(WorldInteractionBlockRefillPayload.TYPE, WorldInteractionBlockRefillPayload.CODEC, WorldInteractionBlockRefillPayload.getPayloadHandler());

        registrar.playToServer(TanningRackHandleSegmentPayload.TYPE, TanningRackHandleSegmentPayload.CODEC, TanningRackHandleSegmentPayload.getPayloadHandler());

        registrar.playToServer(GrapplingGunUsePayload.TYPE, GrapplingGunUsePayload.CODEC, GrapplingGunUsePayload.getPayloadHandler());

    }

}
