package dev.saeta.milf.networking;

import dev.saeta.milf.MILostFavor;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class ClientRequestsManager {

    private static final Map<UUID, PendingRequest> pendingRequests = new ConcurrentHashMap<>();

    private final static int MAX_EXPIRE_TICKS = 20 * 60;

    private static class PendingRequest{

        private int expireTicks;
        private int requestCount;

        public PendingRequest() {
            this.expireTicks = MAX_EXPIRE_TICKS;
            requestCount = 1;
        }

        public boolean tick(){
            if(this.expireTicks > 0) {
                this.expireTicks--;
                return false;
            } else {
                return true;
            }
        }

        public PendingRequest newRequest(){
            this.requestCount++;
            this.expireTicks = MAX_EXPIRE_TICKS;
            return this;
        }

        public boolean verify(){
            this.requestCount--;
            if(requestCount == 0){
                return true;
            }
            return false;
        }



    }

    public static void createRequest(ServerPlayer player){
        pendingRequests.compute(player.getUUID(), (key, request) -> request == null ? new PendingRequest() : request.newRequest());
    }

    public static boolean verifyRequest(ServerPlayer player){

        AtomicBoolean verified = new AtomicBoolean(false);

        pendingRequests.computeIfPresent(player.getUUID(), (key, request) -> {
            verified.set(true);
            return request.verify() ? null : request;
        });

        return verified.get();

    }

    public static <T extends CustomPacketPayload> void sendRequest(ServerPlayer player,T  payload){
        createRequest(player);
        PacketDistributor.sendToPlayer(player, payload);
    }
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event){
        if(pendingRequests.isEmpty()){
            return;
        }

        pendingRequests.values().removeIf(PendingRequest::tick);

    }

}
