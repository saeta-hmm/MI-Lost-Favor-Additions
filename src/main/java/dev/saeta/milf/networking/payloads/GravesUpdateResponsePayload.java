package dev.saeta.milf.networking.payloads;

import com.b1n_ry.yigd.networking.LightGraveData;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.items.grecall_concoction.GrecallConcoction;
import dev.saeta.milf.entities.potsherd.PotsherdProjectileEntity;
import dev.saeta.milf.items.PotsherdItem;
import dev.saeta.milf.networking.data.Grave;
import dev.saeta.milf.networking.data.GrecallConcoctionTier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.List;

public record GravesUpdateResponsePayload(List<Grave> graves) implements CustomPacketPayload {

    public final static Type<GravesUpdateResponsePayload> TYPE = new Type<>(MILostFavor.locate("graves_update_response"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GravesUpdateResponsePayload> CODEC = StreamCodec.composite(
            Grave.LIST_STREAM_CODEC, GravesUpdateResponsePayload::graves,
            GravesUpdateResponsePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<GravesUpdateResponsePayload> getPayloadHandler() {
        return (payload, context) -> {

            GrecallConcoction.updateGraves(payload.graves());

        };
    }


}
