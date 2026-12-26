package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import dev.saeta.milf.items.GrapplingGunItem;
import dev.saeta.milf.registries.MILFItems;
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

public record GrapplingGunUsePayload(BlockPos fromPos, BlockPos toPos) implements CustomPacketPayload {

    public final static Type<GrapplingGunUsePayload> TYPE = new Type<>(MILostFavor.locate("grappling_gun_use"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrapplingGunUsePayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GrapplingGunUsePayload::fromPos,
            BlockPos.STREAM_CODEC, GrapplingGunUsePayload::toPos,
            GrapplingGunUsePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<GrapplingGunUsePayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();

            if(!player.getMainHandItem().is(MILFItems.GRAPPLING_GUN)) return;

            GrapplingGunItem.handleZiplinePlacement(player, level, payload.fromPos, payload.toPos);
        };
    }
}
