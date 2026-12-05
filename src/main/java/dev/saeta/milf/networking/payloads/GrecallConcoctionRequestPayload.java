package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.items.grecall_concoction.GrecallConcoction;
import dev.saeta.milf.networking.data.GrecallConcoctionTier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.Optional;

public record GrecallConcoctionRequestPayload(GrecallConcoctionTier tier) implements CustomPacketPayload {


    public final static Type<GrecallConcoctionRequestPayload> TYPE = new Type<>(MILostFavor.locate("grecall_concoction_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrecallConcoctionRequestPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(GrecallConcoctionTier.BY_ID, GrecallConcoctionTier::getId), GrecallConcoctionRequestPayload::tier,
            GrecallConcoctionRequestPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<GrecallConcoctionRequestPayload> getPayloadHandler() {
        return (payload, context) -> {

            GrecallConcoction.updateGravesToRender();
            PacketDistributor.sendToServer(new GrecallConcoctionResponsePayload(Optional.ofNullable(GrecallConcoction.getTargetGravePos()), payload.tier()));

        };
    }


}
