package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.util.GraveUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record GravesUpdateRequestPayload() implements CustomPacketPayload {

    public final static GravesUpdateRequestPayload INSTANCE = new GravesUpdateRequestPayload();

    public final static Type<GravesUpdateRequestPayload> TYPE = new Type<>(MILostFavor.locate("graves_update_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GravesUpdateRequestPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<GravesUpdateRequestPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();

            PacketDistributor.sendToPlayer(player, new GravesUpdateResponsePayload(GraveUtil.getGravesFromServer(player)));
        };
    }


}
