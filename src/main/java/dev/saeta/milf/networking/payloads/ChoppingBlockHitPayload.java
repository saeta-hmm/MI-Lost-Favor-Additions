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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record ChoppingBlockHitPayload(BlockPos pos, float hitAccuracy) implements CustomPacketPayload {

    public final static Type<ChoppingBlockHitPayload> TYPE = new Type<>(MILostFavor.locate("chopping_block_hit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChoppingBlockHitPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ChoppingBlockHitPayload::pos,
            ByteBufCodecs.FLOAT, ChoppingBlockHitPayload::hitAccuracy,
            ChoppingBlockHitPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<ChoppingBlockHitPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();
            BlockEntity blockEntity = level.getBlockEntity(payload.pos);

            if (!(blockEntity instanceof ChoppingBlockBlockEntity choppingBlockBlockEntity)) return;

            if (choppingBlockBlockEntity.getCurrentRecipeId().isEmpty()) {
                return;
            }


            player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            player.inventoryMenu.broadcastChanges();

            choppingBlockBlockEntity.handleHit(payload.hitAccuracy);

        };
    }
}
