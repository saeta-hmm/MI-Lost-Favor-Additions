package dev.saeta.milf.client.items.potsherd;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.client.AbstractUsableItemHandler;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.networking.payloads.ThrowPayload;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public class PotsherdUseHandler extends AbstractUsableItemHandler {


    public PotsherdUseHandler() {
        super(12);
        this.prepareAnimationSpeed = 0.16f;
        this.preAnimationFraction = 0.3f;
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null && Minecraft.getInstance().player.getMainHandItem().is(MILFItems.POTSHERD);
    }

    @Override
    protected boolean canUse() {
        return isPrimed && useTicks == 0;
    }

    @Override
    public void onUse() {
        useTicks = maxUseTicks;
        PacketDistributor.sendToServer(new ThrowPayload());
    }

    @Override
    protected void onUseTick() {
        if (useTicks == maxUseTicks / 2) {
            prepareAnimationProgress = preAnimationFraction;
        }
    }

    @Override
    public void handleInteractions(InputEvent.MouseButton.InteractionKeyMappingTriggered event) {
        if (isPrimed && event.getHand() == InteractionHand.OFF_HAND) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @Override
    protected void renderHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            float equipProgress,
            float swingProgress,
            float prepareAnimationLocalProgress,
            InteractionHand interactionHand) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();

        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = -RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);

        poseStack.translate(0.3 - 0.16 * easedPrepareAnimationProgress, -0.9 + 0.35 * easedPrepareAnimationProgress, -0.18);
        poseStack.mulPose(Axis.ZP.rotationDegrees(235 * easedPrepareAnimationProgress));

        poseStack.mulPose(Axis.XP.rotationDegrees(-180 + 90 * easedPrepareAnimationProgress));

        poseStack.mulPose(Axis.XP.rotationDegrees(-35 * easedUseProgress));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-25 * easedUseProgress));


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

        if (useTicks != 0) {
            poseStack.popPose();
            return;
        }
        ;

        poseStack.mulPose(Axis.YP.rotationDegrees(90));
        poseStack.translate(0.1, 0.6, -0.35);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-65));

        itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.GROUND,
                packedLight,
                109,
                poseStack,
                multiBufferSource,
                player.level(),
                0
        );

        poseStack.popPose();
    }
}
