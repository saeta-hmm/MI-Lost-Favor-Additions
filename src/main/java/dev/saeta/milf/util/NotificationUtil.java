package dev.saeta.milf.util;

import dev.saeta.handbaglib.util.ServerScheduler;
import dev.saeta.milf.networking.payloads.NotificationPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class NotificationUtil {

    public static void sendNotification(ServerPlayer serverPlayer, Component text, int lifespan) {
        PacketDistributor.sendToPlayer(serverPlayer, new NotificationPayload(text, lifespan));

    }

    public static void sendMissingItems(ServerPlayer serverPlayer, List<ItemStack> missingItems, String translationKey) {
        int delay = 0;

        for (ItemStack missingItem : missingItems) {
            ServerScheduler.scheduleTask(delay, () -> sendNotification(
                    serverPlayer,
                    Component.translatable(translationKey, missingItem.getItem().getDescription(), missingItem.getCount()),
                    60
            ));

            delay += 5;
        }
    }

}
