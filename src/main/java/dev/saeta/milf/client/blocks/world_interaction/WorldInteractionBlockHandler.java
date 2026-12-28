package dev.saeta.milf.client.blocks.world_interaction;

import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.AbstractWorldInteractionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class WorldInteractionBlockHandler {

    private static float currentYawOffset = 0;
    private static float currentPitchOffset = 0;
    private static float zoomProgress = 0;

    @SubscribeEvent
    public static void onRenderHud(RenderGuiLayerEvent.Pre event) {
        if (Minecraft.getInstance().screen instanceof AbstractWorldInteractionScreen<?>) {
            if (event.getName() != VanillaGuiLayers.CAMERA_OVERLAYS) event.setCanceled(true);

        }
    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {
        if (Minecraft.getInstance().screen instanceof AbstractWorldInteractionScreen<?>) {
            event.setCanceled(true);

        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngle(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player != null && minecraft.screen instanceof AbstractWorldInteractionScreen<?> worldInteractionScreen) {

            Vec3 targetPos = worldInteractionScreen.getCameraTargetPos();
            Vec3 cameraPos = event.getCamera().getPosition();

            Vec3 delta = targetPos.subtract(cameraPos);
            double horizontalDistance = Math.sqrt(delta.x * delta.x + delta.z * delta.z);

            float targetYaw = Mth.wrapDegrees((float) (Math.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG - 90) - event.getYaw());
            float targetPitch = (float) (-Math.atan2(delta.y, horizontalDistance) * Mth.RAD_TO_DEG) - event.getPitch();


            float yawFactor = Mth.clamp(Math.abs(targetYaw - currentYawOffset) * 0.001f + 0.012f, 0.01f, 0.5f);
            currentYawOffset = Mth.lerp(yawFactor, currentYawOffset, targetYaw);

            float pitchFactor = Mth.clamp(Math.abs(targetPitch - currentPitchOffset) * 0.00009f + 0.0008f, 0.01f, 0.1f);
            currentPitchOffset = Mth.lerp(pitchFactor, currentPitchOffset, targetPitch);

        } else {
            currentYawOffset = Mth.lerp(0.01f, currentYawOffset, 0);
            currentPitchOffset = Mth.lerp(0.01f, currentPitchOffset, 0);
        }

        event.setYaw(event.getYaw() + currentYawOffset);
        event.setPitch(event.getPitch() + currentPitchOffset);

    }

    @SubscribeEvent
    public static void onComputePov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null) {
            return;
        }
        float deltaTicks = minecraft.getTimer().getRealtimeDeltaTicks();
        float target = (minecraft.screen instanceof AbstractWorldInteractionScreen<?>) ? 1 : 0;

        if (zoomProgress < target) {
            zoomProgress = Math.min(target, zoomProgress + deltaTicks * 0.02f);
        } else if (zoomProgress > target) {
            zoomProgress = Math.max(target, zoomProgress - deltaTicks * 0.2f);
        }

        if (zoomProgress > 0) {

            float eased = RenderUtil.EasingFunctions.easeInOutQuad(zoomProgress);
            double newFov = Math.max(10, event.getFOV() - (5 * eased));
            event.setFOV(newFov);
        }

    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        if (Minecraft.getInstance().screen instanceof AbstractWorldInteractionScreen<?> abstractWorldInteractionScreen) {
            abstractWorldInteractionScreen.getWorldInteractionScreenController().onClientTick();
        }
    }

    @SubscribeEvent
    public static void handleClick(InputEvent.MouseButton.Pre event) {
        if (Minecraft.getInstance().screen instanceof AbstractWorldInteractionScreen<?> abstractWorldInteractionScreen) {
            abstractWorldInteractionScreen.getWorldInteractionScreenController().handleClick(event);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (Minecraft.getInstance().screen instanceof AbstractWorldInteractionScreen<?> abstractWorldInteractionScreen) {
            abstractWorldInteractionScreen.getWorldInteractionScreenController().onRenderHand(event);
        }
    }

}
