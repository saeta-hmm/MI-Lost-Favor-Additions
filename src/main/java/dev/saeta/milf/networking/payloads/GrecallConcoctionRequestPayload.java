package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.items.grecall_concoction.GrecallConcoction;
import dev.saeta.milf.items.mi.ClunkyDrillItem;
import dev.saeta.milf.networking.data.GrecallConcoctionTier;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.util.GraveUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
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

            GrecallConcoction.updateGraves();
            PacketDistributor.sendToServer(new GrecallConcoctionResponsePayload(Optional.ofNullable(GrecallConcoction.getTargetGravePos()), payload.tier()));

        };
    }


}
