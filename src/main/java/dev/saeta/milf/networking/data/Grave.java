package dev.saeta.milf.networking.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;

public record Grave(BlockPos pos, ResourceKey<Level> dimension, long creationTime) {
    public static final StreamCodec<ByteBuf, Grave> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Grave::pos,
            ResourceKey.streamCodec(Registries.DIMENSION), Grave::dimension,
            ByteBufCodecs.VAR_LONG, Grave::creationTime,
            Grave::new
    );

    public static final StreamCodec<ByteBuf, List<Grave>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());
}

