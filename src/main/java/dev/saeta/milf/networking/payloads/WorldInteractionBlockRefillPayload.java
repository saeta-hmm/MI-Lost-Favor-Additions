package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.SingleSlotContainerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record WorldInteractionBlockRefillPayload(BlockPos pos) implements CustomPacketPayload {

    public final static Type<WorldInteractionBlockRefillPayload> TYPE = new Type<>(MILostFavor.locate("world_interaction_block_refill"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WorldInteractionBlockRefillPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, WorldInteractionBlockRefillPayload::pos,
            WorldInteractionBlockRefillPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<WorldInteractionBlockRefillPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();
            BlockEntity blockEntity = level.getBlockEntity(payload.pos);

            if(!(blockEntity instanceof SingleSlotContainerBlockEntity singleSlotContainerBlockEntity)) return;

            if(singleSlotContainerBlockEntity.tryInsert(player.getOffhandItem().copyWithCount(1))){
                player.getOffhandItem().shrink(1);
                player.inventoryMenu.broadcastChanges();

            }

        };
    }
}
