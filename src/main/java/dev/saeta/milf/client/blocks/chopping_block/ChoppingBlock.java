package dev.saeta.milf.client.blocks.chopping_block;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockScreen;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformScreen;
import dev.saeta.milf.networking.payloads.ChoppingBlockHitPayload;
import dev.saeta.milf.networking.payloads.ChoppingBlockRefillPayload;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class ChoppingBlock {

    private final static HashSet<ResourceLocation> LAYERS = new HashSet<>(List.of(new ResourceLocation[]{
            VanillaGuiLayers.HOTBAR, VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.FOOD_LEVEL,
            VanillaGuiLayers.CROSSHAIR, VanillaGuiLayers.EXPERIENCE_BAR, VanillaGuiLayers.EXPERIENCE_LEVEL
    }));

    public final static int MAX_USE_TICKS = 10;
    private static int useTicks = 0;
    private static int prevUseTicks = 0;

    private static boolean isRenderingArms = false;

    private static float currentYawOffset = 0;
    private static float currentPitchOffset = 0;
    private static float zoomProgress  = 0;

    private static float prevPrepareAnimationProgress;
    private static float prepareAnimationProgress;

    private static float prevToolPrepareAnimationProgress;
    private static float toolPrepareAnimationProgress;

    private static float prevItemPrepareAnimationProgress;
    private static float itemPrepareAnimationProgress;

    private static boolean isPrimed;
    private static boolean shouldTryInsert;
    private static boolean shouldRenderOffhandItem;
    private static boolean shouldRenderLeftHand;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event){
        prevUseTicks = useTicks;
        prevPrepareAnimationProgress = prepareAnimationProgress;
        prevToolPrepareAnimationProgress = toolPrepareAnimationProgress;
        prevItemPrepareAnimationProgress = itemPrepareAnimationProgress;

        if(useTicks != 0){
            useTicks--;
            itemPrepareAnimationProgress = Mth.approach(itemPrepareAnimationProgress, 1, 0.18f);
        } else {
            itemPrepareAnimationProgress = Mth.approach(itemPrepareAnimationProgress, 0, -0.09f);
            if(itemPrepareAnimationProgress == 0){
                shouldRenderLeftHand = false;
            }
        }

        if(Minecraft.getInstance().screen instanceof ChoppingBlockScreen choppingBlockScreen){
            prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 1, 0.18f);
            if(shouldTryInsert && useTicks == 0){
                shouldRenderOffhandItem = false;
                shouldTryInsert = false;
                PacketDistributor.sendToServer(new ChoppingBlockRefillPayload(choppingBlockScreen.getMenu().getBlockEntity().getBlockPos()));
            }
        } else {
            prepareAnimationProgress = 0;
            isPrimed = false;
        }

        if(isPrimed){
            toolPrepareAnimationProgress = Mth.approach(toolPrepareAnimationProgress, 1, 0.13f);

        } else {
            toolPrepareAnimationProgress = Mth.approach(toolPrepareAnimationProgress, 0, -0.09f);

        }

    }

    @SubscribeEvent
    public static void onRenderHud(RenderGuiLayerEvent.Pre event) {
        if(Minecraft.getInstance().screen instanceof ChoppingBlockScreen) {
            event.setCanceled(true);

        }
    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {

        if(Minecraft.getInstance().screen instanceof ChoppingBlockScreen) {
            event.setCanceled(true);

        }

    }

    @SubscribeEvent
    public static void onComputeCameraAngle(ViewportEvent.ComputeCameraAngles event){
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if(player != null && minecraft.screen instanceof ChoppingBlockScreen choppingBlockScreen) {

            BlockPos blockPos = choppingBlockScreen.getMenu().getBlockEntity().getBlockPos();

            Vec3 targetPos = blockPos.getCenter().add(0,0.5,0);
            Vec3 cameraPos = event.getCamera().getPosition();

            Vec3 delta = targetPos.subtract(cameraPos);
            double horizontalDistance = Math.sqrt(delta.x * delta.x + delta.z * delta.z);

            float targetYaw = Mth.wrapDegrees( (float) (Math.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG - 90) - event.getYaw());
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
    public static void onComputePov(ViewportEvent.ComputeFov event){
        if (!event.usedConfiguredFov()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null) {
            return;
        }
        float deltaTicks = minecraft.getTimer().getRealtimeDeltaTicks();
        float target = (minecraft.screen instanceof ChoppingBlockScreen) ? 1 : 0;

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
    public static void handleClick(InputEvent.MouseButton.Pre event) {


        if (event.getButton() == InputConstants.MOUSE_BUTTON_LEFT && event.getAction() == InputConstants.PRESS) {

            Minecraft minecraft = Minecraft.getInstance();

            if(minecraft.screen instanceof ChoppingBlockScreen choppingBlockScreen) {

                if(useTicks == 0 && itemPrepareAnimationProgress < 0.5){
                    useTicks = MAX_USE_TICKS;
                    if(choppingBlockScreen.getMenu().getBlockEntity().getCurrentRecipeId().isEmpty()) {
                        return;
                    }
                    choppingBlockScreen.onToolHit();

                    float hitAccuracy = choppingBlockScreen.getHitAccuracy();



                    PacketDistributor.sendToServer(new ChoppingBlockHitPayload(choppingBlockScreen.getMenu().getBlockEntity().getBlockPos(), hitAccuracy));

                    if(minecraft.player != null && !minecraft.player.getOffhandItem().isEmpty()) {
                        choppingBlockScreen.renderRefillStack();
                        shouldTryInsert = true;
                        shouldRenderOffhandItem = true;
                    }

                    if(choppingBlockScreen.getMenu().getBlockEntity().canNextHitCraft(hitAccuracy)){
                        shouldRenderLeftHand = true;
                    } else {
                        shouldRenderLeftHand = false;
                    }

                }

            }


        }

    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {

        if(isRenderingArms) return;

        if(Minecraft.getInstance().screen instanceof ChoppingBlockScreen) {

            Minecraft minecraft = Minecraft.getInstance();
            double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
            double mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();

            PoseStack poseStack = event.getPoseStack();

            float interpolatedPrepareAnimationProgress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), prevPrepareAnimationProgress, prepareAnimationProgress);

            if(interpolatedPrepareAnimationProgress<1){
                poseStack.translate(0, -2 * RenderUtil.EasingFunctions.easeInOutExpo(interpolatedPrepareAnimationProgress), 0);
                isPrimed = false;
            } else  {

                event.setCanceled(true);

                isPrimed = true;

                if (event.getHand() == InteractionHand.MAIN_HAND) {
                    isRenderingArms = true;

                    try {
                        renderHands(
                                event.getPoseStack(),
                                event.getMultiBufferSource(),
                                event.getPackedLight(),
                                mouseX,
                                mouseY
                        );
                    } finally {
                        isRenderingArms = false;
                    }
                }
            }




        }

    }

    private static void renderHands(
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            double mouseX,
            double mouseY
    ){

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if(player == null) return;

        if(!(minecraft.screen instanceof ChoppingBlockScreen choppingBlockScreen)) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if(!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();


        float screenWidth = minecraft.getWindow().getGuiScaledWidth();
        float screenHeight = minecraft.getWindow().getGuiScaledHeight();
        float normX = (float) ((mouseX / screenWidth) - 0.5) * 2f;
        float normY = (float) ((mouseY / screenHeight) - 0.5) * 2f;

        poseStack.pushPose();

        float useProgress = (float) useTicks / MAX_USE_TICKS;
        float prevUseProgress = (float) prevUseTicks / MAX_USE_TICKS;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevToolPrepareAnimationProgress, toolPrepareAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);

        poseStack.translate(0.29 - 0.2 * easedPrepareAnimationProgress, -1.21 + 0.3 * easedPrepareAnimationProgress, -0.28);

        poseStack.translate(0.12 * normX, 0, 0.09 * normY);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-180));

        poseStack.mulPose(Axis.XP.rotationDegrees(-130 * easedPrepareAnimationProgress));


        poseStack.pushPose();

        if(easedUseProgress < 0.5){

        } else {
            poseStack.translate(0, (easedUseProgress-0.5)*2 * 0.13, (easedUseProgress-0.5)*2 * 0.09);
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (15 * (easedUseProgress-0.5)*2)));
        }

        poseStack.pushPose();


        poseStack.mulPose(Axis.ZP.rotationDegrees(-8 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.ZP.rotationDegrees(9 * normX));
        poseStack.mulPose(Axis.YP.rotationDegrees(3 * normX));

        poseStack.mulPose(Axis.XP.rotationDegrees(5 * normY));


        if(easedUseProgress > 0.6){
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress-0.5)*2)));
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(-12 * easedUseProgress));

        poseStack.translate(-normX * easedUseProgress * 0.7,-normY * normY * normY * easedUseProgress / 2,0);

        PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();

        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.rightArm,
                model.rightSleeve
        );

        poseStack.translate(-0.3, 0.6, -0.20);


        poseStack.scale(1f, 1f, 1f);

        poseStack.mulPose(Axis.XP.rotationDegrees(-35));
        poseStack.mulPose(Axis.YP.rotationDegrees(90));


        itemRenderer.renderStatic(
                minecraft.player.getMainHandItem(),
                ItemDisplayContext.GROUND,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                multiBufferSource,
                player.level(),
                0
        );



        poseStack.popPose();


        poseStack.popPose();

        ItemStack offhandItem = minecraft.player.getOffhandItem();

        if(offhandItem.isEmpty() || !shouldRenderLeftHand){return;}
        poseStack.pushPose();

        float itemAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevItemPrepareAnimationProgress, itemPrepareAnimationProgress);
        float easedItemAnimationProgress = RenderUtil.EasingFunctions.easeInOutExpo(itemAnimationProgress);

        poseStack.translate(-0.12 + 0.27 * easedItemAnimationProgress, -0.9 + 0.97 * easedItemAnimationProgress, 0.30 + -0.19*easedItemAnimationProgress);

        poseStack.mulPose(Axis.ZP.rotationDegrees(8 * easedItemAnimationProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(33 * easedItemAnimationProgress));

        poseStack.mulPose(Axis.XP.rotationDegrees(11 * easedUseProgress));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-13 * easedUseProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(7 * easedUseProgress));


        poseStack.translate(-0.12 * easedUseProgress, -0.1 *  easedUseProgress, 0.12 * easedUseProgress);


        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.leftArm,
                model.leftSleeve
        );

        poseStack.translate(0.27, 0.64, -0.15);

        poseStack.mulPose(Axis.XP.rotationDegrees(0));

        poseStack.mulPose(Axis.YP.rotationDegrees(90));

        poseStack.scale(0.8f, 0.8f, 0.8f);

        if(shouldRenderOffhandItem){
            itemRenderer.renderStatic(
                    offhandItem,
                    ItemDisplayContext.GROUND,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    multiBufferSource,
                    player.level(),
                    0
            );
        }




        poseStack.popPose();

    }
}
