package dev.saeta.milf.items.recall_concoction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;

public record RecallConcoctionAttachmentType(Vec3 returnPos, ResourceKey<Level> returnDim) {

    public static final String NAME = "recall_concoction";

    public static final Codec<RecallConcoctionAttachmentType> CODEC = RecordCodecBuilder.create(i -> i.group(
            Vec3.CODEC.fieldOf("return_pos").forGetter(RecallConcoctionAttachmentType::returnPos),
            ResourceKey.codec(Registries.DIMENSION).fieldOf("return_dim").forGetter(RecallConcoctionAttachmentType::returnDim)
    ).apply(i, RecallConcoctionAttachmentType::new));

    public static final StreamCodec<ByteBuf, Vec3> VEC3_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x,
            ByteBufCodecs.DOUBLE, Vec3::y,
            ByteBufCodecs.DOUBLE, Vec3::z,
            Vec3::new
    );

    public static final StreamCodec<FriendlyByteBuf, RecallConcoctionAttachmentType> STREAM_CODEC = StreamCodec.composite(
            VEC3_STREAM_CODEC, RecallConcoctionAttachmentType::returnPos,
            ResourceKey.streamCodec(Registries.DIMENSION), RecallConcoctionAttachmentType::returnDim,
            RecallConcoctionAttachmentType::new
    );
    
    public static final AttachmentType<RecallConcoctionAttachmentType> ATTACHMENT_TYPE = AttachmentType.builder(() -> (RecallConcoctionAttachmentType) null)
            .serialize(CODEC)
            .sync(STREAM_CODEC)
            .copyOnDeath()
            .build();


}
