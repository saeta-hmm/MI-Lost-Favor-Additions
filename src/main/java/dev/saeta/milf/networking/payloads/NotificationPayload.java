package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.shapeable_blocks.AbstractShapeableBlockEntity;
import dev.saeta.milf.blocks.shapeable_blocks.chisel.ChiseledBlockEntity;
import dev.saeta.milf.blocks.shapeable_blocks.clay.MoldedBlockEntity;
import dev.saeta.milf.client.notifications.Notification;
import dev.saeta.milf.client.notifications.NotificationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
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
