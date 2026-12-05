package dev.saeta.milf.items.grecall_concoction;

import com.b1n_ry.yigd.components.GraveComponent;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.networking.payloads.GravesUpdateResponsePayload;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.util.GraveUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class GrecallConcoction {
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if(event.isEndConquered()) return;
        if(event.getEntity().level().isClientSide()) return;

        if(!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;

        PacketDistributor.sendToPlayer(serverPlayer, new GravesUpdateResponsePayload(GraveUtil.getGravesFromServer(serverPlayer)));

    }
}
