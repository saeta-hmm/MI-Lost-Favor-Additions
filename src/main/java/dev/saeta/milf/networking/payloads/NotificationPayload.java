package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.notifications.Notification;
import dev.saeta.milf.client.notifications.NotificationManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record NotificationPayload(Component text, int lifespan) implements CustomPacketPayload{

    public final static CustomPacketPayload.Type<NotificationPayload> TYPE = new CustomPacketPayload.Type<>(MILostFavor.locate("notification"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NotificationPayload> CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, NotificationPayload::text,
            ByteBufCodecs.INT, NotificationPayload::lifespan,
            NotificationPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<NotificationPayload> getPayloadHandler() {
        return (payload, context) -> {

            NotificationManager.push(new Notification(payload.text, payload.lifespan));

        };
    }
    
}
