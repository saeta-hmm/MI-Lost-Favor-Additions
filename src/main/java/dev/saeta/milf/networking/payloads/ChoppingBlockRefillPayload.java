package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record ChoppingBlockRefillPayload(BlockPos pos) implements CustomPacketPayload {

    public final static Type<ChoppingBlockRefillPayload> TYPE = new Type<>(MILostFavor.locate("chopping_block_refill"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChoppingBlockRefillPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ChoppingBlockRefillPayload::pos,
            ChoppingBlockRefillPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<ChoppingBlockRefillPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();
            BlockEntity blockEntity = level.getBlockEntity(payload.pos);

            if(!(blockEntity instanceof ChoppingBlockBlockEntity choppingBlockBlockEntity)) return;

            if(choppingBlockBlockEntity.tryInsert(player.getOffhandItem().copyWithCount(1))){
                player.getOffhandItem().shrink(1);
                player.inventoryMenu.broadcastChanges();

            }

        };
    }
}
