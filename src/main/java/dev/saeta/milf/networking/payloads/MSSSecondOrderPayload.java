package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.shapeable_blocks.AbstractShapeableBlockEntity;
import dev.saeta.milf.blocks.shapeable_blocks.chisel.ChiseledBlockEntity;
import dev.saeta.milf.blocks.shapeable_blocks.clay.MoldedBlockEntity;
import dev.saeta.milf.networking.CommonCodecs;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record MSSSecondOrderPayload(Vec3 pos) implements CustomPacketPayload {

    public final static Type<MSSSecondOrderPayload> TYPE = new Type<>(MILostFavor.locate("ms_second_order"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MSSSecondOrderPayload> CODEC = StreamCodec.composite(
            CommonCodecs.VEC3_STREAM_CODEC, MSSSecondOrderPayload::pos,
            MSSSecondOrderPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<MSSSecondOrderPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();

            ServerLevel level = (ServerLevel) player.level();


            if(!player.getMainHandItem().is(MILFItems.MSSSecondOrder)) return;

            ItemStack itemStack = player.getMainHandItem();

            if(player.getCooldowns().isOnCooldown(itemStack.getItem())) return;

            Vec3 tpPos = payload.pos();

            if(player.position().distanceTo(tpPos) >= 40) return;

            player.teleportTo(level, tpPos.x, tpPos.y, tpPos.z, player.getYRot(), player.getXRot());

            player.getCooldowns().addCooldown(itemStack.getItem(), 30);

            level.playSound(null, BlockPos.containing(tpPos), MILFSounds.STATIC, SoundSource.MASTER);

        };
    }
    
}
