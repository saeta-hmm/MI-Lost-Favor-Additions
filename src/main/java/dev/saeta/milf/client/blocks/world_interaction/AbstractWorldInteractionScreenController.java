package dev.saeta.milf.client.blocks.world_interaction;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.blocks.AbstractWorldInteractionScreen;
import dev.saeta.milf.networking.payloads.WorldInteractionBlockRefillPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public abstract class AbstractWorldInteractionScreenController<S extends AbstractWorldInteractionScreen<?>> {

    public final S screen;

    public int maxUseTicks = 10;
    public int useTicks = 0;
    public int prevUseTicks = 0;

    public boolean isRenderingArms = false;

    public float prevPrepareAnimationProgress;
    public float prepareAnimationProgress;

    public float prevToolPrepareAnimationProgress;
    public float toolPrepareAnimationProgress;

    public float prevItemPrepareAnimationProgress;
    public float itemPrepareAnimationProgress;

    public boolean isPrimed;
    public boolean shouldTryRefill;
    public boolean shouldRenderOffhandItem;
    public boolean shouldRenderLeftHand;

    protected AbstractWorldInteractionScreenController(S screen) {
        this.screen = screen;
    }

    public void onClientTick() {
        prevUseTicks = useTicks;
        prevPrepareAnimationProgress = prepareAnimationProgress;
        prevToolPrepareAnimationProgress = toolPrepareAnimationProgress;
        prevItemPrepareAnimationProgress = itemPrepareAnimationProgress;

        if (shouldIncreasePrepareAnimProgress()) {
            itemPrepareAnimationProgress = Mth.approach(itemPrepareAnimationProgress, 1, getItemPrepareAnimationIncreaseSpeed());
        }

        if (shouldDecreasePrepareAnimProgress()) {
            itemPrepareAnimationProgress = Mth.approach(itemPrepareAnimationProgress, 0, getItemPrepareAnimationDecreaseSpeed());
            if (itemPrepareAnimationProgress == 0) {
                shouldRenderLeftHand = false;
                onOffhandAnimationEnd();
            }
        }

        if (useTicks != 0) {
            useTicks--;

        }

        if (Minecraft.getInstance().screen == screen) {
            prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 1, 0.18f);
            if (shouldTryRefill && canRefill()) {
                shouldRenderOffhandItem = false;
                shouldTryRefill = false;
                PacketDistributor.sendToServer(new WorldInteractionBlockRefillPayload(screen.getMenu().getBlockEntity().getBlockPos()));
                onRefill();
            }
        } else {
            prepareAnimationProgress = 0;
            isPrimed = false;
        }

        if (isPrimed) {
            toolPrepareAnimationProgress = Mth.approach(toolPrepareAnimationProgress, 1, 0.13f);

        } else {
            toolPrepareAnimationProgress = Mth.approach(toolPrepareAnimationProgress, 0, -0.09f);

        }

    }

    public void handleClick(InputEvent.MouseButton.Pre event) {

        if (event.getButton() == InputConstants.MOUSE_BUTTON_LEFT && event.getAction() == InputConstants.PRESS) {

            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.screen == screen) {

                if (useTicks == 0 && canUse()) {
                    onUse();
                }

            }

        }

    }

    public boolean canRefill() {
        return useTicks == 0;
    }

    public void onRefill() {

    }

    public void onOffhandAnimationEnd() {

    }

    public boolean shouldIncreasePrepareAnimProgress() {
        return useTicks != 0;
    }

    public boolean shouldDecreasePrepareAnimProgress() {
        return useTicks == 0;
    }

    public float getItemPrepareAnimationIncreaseSpeed() {
        return 0.18f;
    }

    public float getItemPrepareAnimationDecreaseSpeed() {
        return -0.09f;
    }

    public void onRenderHand(RenderHandEvent event) {

        if (isRenderingArms) return;

        if (Minecraft.getInstance().screen == screen) {

            Minecraft minecraft = Minecraft.getInstance();
            double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
            double mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();

            PoseStack poseStack = event.getPoseStack();

            float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevPrepareAnimationProgress, prepareAnimationProgress);

            if (interpolatedPrepareAnimationProgress < 1) {
                poseStack.translate(0, -2 * RenderUtil.EasingFunctions.easeInOutExpo(interpolatedPrepareAnimationProgress), 0);
                isPrimed = false;
            } else {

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

    protected void applyBaseTransforms(
            PoseStack poseStack,
            float easedPrepareAnimationProgress,
            float normX,
            float normY
    ) {
        poseStack.translate(0.29 - 0.2 * easedPrepareAnimationProgress, -1.21 + 0.3 * easedPrepareAnimationProgress, -0.28);
        poseStack.translate(0.12 * normX, 0, 0.09 * normY);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-180));
        poseStack.mulPose(Axis.XP.rotationDegrees(-130 * easedPrepareAnimationProgress));
    }

    protected void applyRightHandTransforms(
            PoseStack poseStack,
            float easedPrepareAnimationProgress,
            float easedUseProgress,
            float normX,
            float normY
    ) {
        if (easedUseProgress >= 0.5) {
            poseStack.translate(0, (easedUseProgress - 0.5) * 2 * 0.13, (easedUseProgress - 0.5) * 2 * 0.09);
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (15 * (easedUseProgress - 0.5) * 2)));
        }

        poseStack.mulPose(Axis.ZP.rotationDegrees(-8 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.ZP.rotationDegrees(9 * normX));
        poseStack.mulPose(Axis.YP.rotationDegrees(3 * normX));

        poseStack.mulPose(Axis.XP.rotationDegrees(5 * normY));


        if (easedUseProgress > 0.6) {
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress - 0.5) * 2)));
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(-12 * easedUseProgress));

        poseStack.translate(-normX * easedUseProgress * 0.7, -normY * normY * normY * easedUseProgress / 2, 0);
    }

    protected void applyToolTransforms(
            PoseStack poseStack,
            float easedPrepareAnimationProgress,
            float easedUseProgress,
            float normX,
            float normY
    ) {
        poseStack.translate(-0.3, 0.6, -0.20);
        poseStack.scale(1f, 1f, 1f);

        poseStack.mulPose(Axis.XP.rotationDegrees(-35));
        poseStack.mulPose(Axis.YP.rotationDegrees(90));
    }

    protected void applyLeftHandTransforms(
            PoseStack poseStack,
            float easedItemAnimationProgress,
            float easedUseProgress,
            float normX,
            float normY
    ) {
        poseStack.translate(-0.12 + 0.27 * easedItemAnimationProgress, -0.9 + 0.97 * easedItemAnimationProgress, 0.30 + -0.19 * easedItemAnimationProgress);

        poseStack.mulPose(Axis.ZP.rotationDegrees(8 * easedItemAnimationProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(33 * easedItemAnimationProgress));

        poseStack.mulPose(Axis.XP.rotationDegrees(11 * easedUseProgress));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-13 * easedUseProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(7 * easedUseProgress));


        poseStack.translate(-0.12 * easedUseProgress, -0.1 * easedUseProgress, 0.12 * easedUseProgress);
    }

    protected void applyOffhandItemTransforms(
            PoseStack poseStack,
            float easedItemAnimationProgress,
            float easedUseProgress,
            float normX,
            float normY
    ) {
        poseStack.translate(0.27, 0.64, -0.13);

        poseStack.mulPose(Axis.XP.rotationDegrees(0));

        poseStack.mulPose(Axis.YP.rotationDegrees(90));

        poseStack.scale(0.8f, 0.8f, 0.8f);
    }


    protected void renderHands(
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            double mouseX,
            double mouseY
    ) {

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) return;
        if (minecraft.screen != screen) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        float screenWidth = minecraft.getWindow().getGuiScaledWidth();
        float screenHeight = minecraft.getWindow().getGuiScaledHeight();
        float normX = (float) ((mouseX / screenWidth) - 0.5) * 2f;
        float normY = (float) ((mouseY / screenHeight) - 0.5) * 2f;

        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevToolPrepareAnimationProgress, toolPrepareAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);

        poseStack.pushPose();

        applyBaseTransforms(poseStack, easedPrepareAnimationProgress, normX, normY);

        poseStack.pushPose();

        applyRightHandTransforms(poseStack, easedPrepareAnimationProgress, easedUseProgress, normX, normY);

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

        applyToolTransforms(poseStack, easedPrepareAnimationProgress, easedUseProgress, normX, normY);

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

        ItemStack offhandItem = minecraft.player.getOffhandItem();

        if (offhandItem.isEmpty() || !shouldRenderLeftHand) {
            return;
        }

        poseStack.pushPose();

        float itemAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevItemPrepareAnimationProgress, itemPrepareAnimationProgress);
        float easedItemAnimationProgress = RenderUtil.EasingFunctions.easeInOutExpo(itemAnimationProgress);

        applyLeftHandTransforms(poseStack, easedItemAnimationProgress, easedUseProgress, normX, normY);

        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.leftArm,
                model.leftSleeve
        );

        if (shouldRenderOffhandItem) {

            applyOffhandItemTransforms(poseStack, easedItemAnimationProgress, easedUseProgress, normX, normY);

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

    protected abstract void onUse();

    protected abstract boolean canUse();

}
