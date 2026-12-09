package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.anvils.AbstractAnvilBlockEntity;
import dev.saeta.milf.client.deposits.DepositsRenderer;
import dev.saeta.milf.data.Deposit;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public record DepositsScanPayload(HashMap<Deposit, ArrayList<BlockPos>> foundDeposits) implements CustomPacketPayload {

    public final static Type<DepositsScanPayload> TYPE = new Type<>(MILostFavor.locate("deposits_scan"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DepositsScanPayload> CODEC = ByteBufCodecs.map(
            HashMap::new,
            Deposit.STREAM_CODEC,
            ByteBufCodecs.collection(ArrayList::new, BlockPos.STREAM_CODEC)
    ).map(DepositsScanPayload::new, DepositsScanPayload::foundDeposits);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<DepositsScanPayload> getPayloadHandler() {
        return (payload, context) -> {

            DepositsRenderer.addDepositBundle(payload.foundDeposits(), 600);

        };
    }


}
