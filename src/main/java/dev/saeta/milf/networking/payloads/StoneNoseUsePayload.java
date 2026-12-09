package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.entities.potsherd.PotsherdProjectileEntity;
import dev.saeta.milf.items.PotsherdItem;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record StoneNoseUsePayload() implements CustomPacketPayload {

    public final static StoneNoseUsePayload INSTANCE = new StoneNoseUsePayload();

    public final static Type<StoneNoseUsePayload> TYPE = new Type<>(MILostFavor.locate("stone_nose_use"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoneNoseUsePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<StoneNoseUsePayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();

            ItemStack itemStack = player.getUseItem();

            if(player.isUsingItem() && itemStack.is(MILFItemTags.STONE_NOSES)) {

                ItemStack resultStack = itemStack.finishUsingItem(level, player);

                if(resultStack != itemStack) {
                    player.setItemInHand(player.getUsedItemHand(), resultStack);
                }

                player.releaseUsingItem();

            }
        };
    }


}
