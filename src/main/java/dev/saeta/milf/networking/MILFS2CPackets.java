package dev.saeta.milf.networking;

import dev.saeta.milf.networking.payloads.DepositsScanPayload;
import dev.saeta.milf.networking.payloads.GravesUpdateResponsePayload;
import dev.saeta.milf.networking.payloads.GrecallConcoctionRequestPayload;
import dev.saeta.milf.networking.payloads.NotificationPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class MILFS2CPackets {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(NotificationPayload.TYPE, NotificationPayload.CODEC, NotificationPayload.getPayloadHandler());

        registrar.playToClient(GrecallConcoctionRequestPayload.TYPE, GrecallConcoctionRequestPayload.CODEC, GrecallConcoctionRequestPayload.getPayloadHandler());

        registrar.playToClient(GravesUpdateResponsePayload.TYPE, GravesUpdateResponsePayload.CODEC, GravesUpdateResponsePayload.getPayloadHandler());

        registrar.playToClient(DepositsScanPayload.TYPE, DepositsScanPayload.CODEC, DepositsScanPayload.getPayloadHandler());

    }


}
