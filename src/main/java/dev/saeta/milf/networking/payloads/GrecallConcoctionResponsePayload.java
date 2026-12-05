package dev.saeta.milf.networking.payloads;

import com.b1n_ry.yigd.components.GraveComponent;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.items.grecall_concoction.GrecallConcoction;
import dev.saeta.milf.networking.ClientRequestsManager;
import dev.saeta.milf.networking.data.GrecallConcoctionTier;
import dev.saeta.milf.networking.data.ShapingType;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.util.GraveUtil;
import dev.saeta.milf.util.NotificationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.Optional;

public record GrecallConcoctionResponsePayload(Optional<BlockPos> pos, GrecallConcoctionTier tier) implements CustomPacketPayload {

    public final static Type<GrecallConcoctionResponsePayload> TYPE = new Type<>(MILostFavor.locate("grecall_concoction_response"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrecallConcoctionResponsePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), GrecallConcoctionResponsePayload::pos,
            ByteBufCodecs.idMapper(GrecallConcoctionTier.BY_ID, GrecallConcoctionTier::getId), GrecallConcoctionResponsePayload::tier,
            GrecallConcoctionResponsePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }


    public static IPayloadHandler<GrecallConcoctionResponsePayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer serverPlayer = (ServerPlayer) context.player();
            ServerLevel serverLevel = serverPlayer.serverLevel();

            if(ClientRequestsManager.verifyRequest(serverPlayer)){
                GraveComponent grave;

                if(payload.pos.isPresent()){
                    grave = GraveUtil.getGraveFromPos(serverPlayer, payload.pos().get());

                } else {
                    grave = GraveUtil.getLastGrave(serverPlayer);

                }

                if(payload.tier() == GrecallConcoctionTier.T1){


                    if(grave != null && GraveUtil.isGraveInSameDimension(grave, serverLevel) && GraveUtil.isGraveInRange(grave, serverPlayer, 1000)) {
                        GraveUtil.retrieveGrave(grave, serverPlayer, serverLevel);
                    }


                } else if (payload.tier() == GrecallConcoctionTier.T2){

                    if(grave != null){
                        GraveUtil.retrieveGrave(grave, serverPlayer, serverLevel);
                    }
                }

                PacketDistributor.sendToPlayer(serverPlayer, new GravesUpdateResponsePayload(GraveUtil.getGravesFromServer(serverPlayer)));
            }


        };
    }
}
