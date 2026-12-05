package dev.saeta.milf.util;

import dev.saeta.milf.networking.payloads.NotificationPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public class NotificationUtil {

    public static void sendNotification(ServerPlayer serverPlayer, Component text, int lifespan){
        PacketDistributor.sendToPlayer(serverPlayer, new NotificationPayload(text, lifespan));

    }

}
