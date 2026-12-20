package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import dev.saeta.milf.blocks.tanning_rack.TanningRackBlockEntity;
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

public record TanningRackHandleSegmentPayload(BlockPos pos, int index) implements CustomPacketPayload {

    public final static Type<TanningRackHandleSegmentPayload> TYPE = new Type<>(MILostFavor.locate("tanning_rack_handle_segment"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TanningRackHandleSegmentPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TanningRackHandleSegmentPayload::pos,
            ByteBufCodecs.INT, TanningRackHandleSegmentPayload::index,
            TanningRackHandleSegmentPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<TanningRackHandleSegmentPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();
            BlockEntity blockEntity = level.getBlockEntity(payload.pos);

            if(!(blockEntity instanceof TanningRackBlockEntity tanningRackBlockEntity)) return;

            if(tanningRackBlockEntity.getCurrentRecipeId().isEmpty()) {
                return;
            }


            int hitValue = 7;

            if(player.getMainHandItem().is(MILFItems.LEAD_KNIFE)) hitValue = 3;

            if(player.getMainHandItem().is(MILFItems.FLINT_KNIFE)) hitValue = 1;

            tanningRackBlockEntity.handleSegment(player, payload.index, hitValue);

        };
    }
}
