package dev.saeta.milf.client.blocks.basin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.client.AbstractUsableItemHandler;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.blocks.basin.StoneBasinBlockEntity;
import dev.saeta.milf.networking.payloads.BasinStirPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.PacketDistributor;

import static dev.saeta.handbaglib.util.RenderUtil.applyEmptyArmTransforms;

public class StoneBasinUseHandler extends AbstractUsableItemHandler {

    private int stirTicks = 0;

    public StoneBasinUseHandler() {
        super(25);
    }

    public static StoneBasinUseHandler getNewInstance() {
        if (Minecraft.getInstance().player != null && !Minecraft.getInstance().player.isShiftKeyDown()) {
            return new StoneBasinUseHandler();
        }
        return null;
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null &&
                Minecraft.getInstance().player.getMainHandItem().isEmpty() &&
                Minecraft.getInstance().player.getOffhandItem().isEmpty() &&
                !(!isPrimed && prepareAnimationProgress == 0);
    }

    @Override
    public boolean onLeftClick(boolean isPress) {
        if (!isPress) {
            //useTicks = 0;
            stirTicks = 0;
        }
        return super.onLeftClick(isPress);
    }

    @Override
    protected boolean canUse() {
        return isPrimed;
    }

    @Override
    public boolean isTicking() {
        return !isHoldingLMB;
    }

    @Override
    protected void onPrimedTick() {
        super.onPrimedTick();
        if (isHoldingLMB) {
            useTicks++;
            stirTicks++;

            if (useTicks >= maxUseTicks) {
                useTicks = 0;
                prevUseTicks = 0;
            }

            if (stirTicks >= 10) {
                stirTicks = 0;
                stir();
            }
        }
    }

    private void stir() {
        Minecraft minecraft = Minecraft.getInstance();
        HitResult hitResult = minecraft.hitResult;

        if (hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS) {
            Level level = minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();

            if (level.getBlockEntity(pos) instanceof StoneBasinBlockEntity stoneBasinBlockEntity) {
                stoneBasinBlockEntity.stir();
                PacketDistributor.sendToServer(new BasinStirPayload(pos));
            }
        }
    }

    @Override
    public boolean shouldConsumeLMB() {
        return isPrimed;
    }

    @Override
    protected boolean areBothItemsHandled() {
        return true;
    }

    @Override
    protected void renderHands(ItemStack stack, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, float equipProgress, float swingProgress, float prepareAnimationLocalProgress, InteractionHand interactionHand) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;


        float prevStirProgress = (float) prevUseTicks / maxUseTicks;
        float stirProgress = (float) useTicks / maxUseTicks;
        float interpolatedStirProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevStirProgress, stirProgress);
        float stirProgress010 = RenderUtil.mapProgressTo010(interpolatedStirProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutCirc(stirProgress010);

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);

        poseStack.pushPose();

        if (interactionHand == InteractionHand.MAIN_HAND) {


            applyEmptyArmTransforms(poseStack, HumanoidArm.RIGHT, equipProgress, swingProgress);

            poseStack.mulPose(Axis.YP.rotationDegrees(11 * easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-4 * easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15 * easedPrepareAnimationProgress));

            poseStack.translate(0.11 * easedPrepareAnimationProgress, -0.06 * easedPrepareAnimationProgress, -0.22 * easedPrepareAnimationProgress);

            poseStack.translate(-0.18 * easedUseProgress, 0.08 * easedUseProgress, 0.15 * easedUseProgress);


            poseStack.mulPose(Axis.ZP.rotationDegrees(-25 * easedUseProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15 * easedUseProgress));

            if (easedUseProgress >= 0.84) {
                float localProgress = 1f - easedUseProgress / 0.84f;
                poseStack.translate(-0.18 * localProgress, 0.08 * localProgress, 0.15 * localProgress);
                poseStack.mulPose(Axis.ZP.rotationDegrees(-25 * localProgress));

            }

            playerRenderer.renderRightHand(poseStack, multiBufferSource, packedLight, player);

        } else {

            applyEmptyArmTransforms(poseStack, HumanoidArm.LEFT, equipProgress, swingProgress);

            poseStack.translate(-0.12 * easedUseProgress, -0.04 * easedUseProgress, 0);

            if (easedUseProgress >= 0.83) {
                float localProgress = 1f - easedUseProgress / 0.83f;
                localProgress = RenderUtil.EasingFunctions.easeInExpo(localProgress);
                poseStack.translate(0, 0.22 * localProgress, 0.12 * localProgress);

            }

            poseStack.mulPose(Axis.YP.rotationDegrees(-11 * easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.ZP.rotationDegrees(4 * easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15 * easedPrepareAnimationProgress));

            poseStack.mulPose(Axis.YP.rotationDegrees(-15 * easedUseProgress));
            poseStack.translate(-0.09 * easedUseProgress, 0, 0);


            poseStack.translate(-0.11 * easedPrepareAnimationProgress, -0.06 * easedPrepareAnimationProgress, -0.22 * easedPrepareAnimationProgress);

            poseStack.translate(-0.18 * easedUseProgress, 0.19 * easedUseProgress, 0.15 * easedUseProgress);

            poseStack.mulPose(Axis.ZP.rotationDegrees(-25 * easedUseProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15 * easedUseProgress));
            poseStack.mulPose(Axis.YP.rotationDegrees(-15 * easedUseProgress));

            if (easedUseProgress >= 0.71) {
                float localProgress = 1f - easedUseProgress / 0.71f;
                poseStack.translate(0.11 * localProgress, -0.32 * localProgress, 0.15 * localProgress);

                poseStack.mulPose(Axis.XP.rotationDegrees(12 * localProgress));
                poseStack.mulPose(Axis.ZP.rotationDegrees(14 * localProgress));
                poseStack.mulPose(Axis.YP.rotationDegrees(-22 * localProgress));

            }

            poseStack.translate(0, -0.52 + 0.52 * easedPrepareAnimationProgress, 0);

            poseStack.mulPose(Axis.XP.rotationDegrees(23));
            poseStack.mulPose(Axis.XP.rotationDegrees(-23 * easedPrepareAnimationProgress));

            poseStack.mulPose(Axis.YP.rotationDegrees(16));
            poseStack.mulPose(Axis.YP.rotationDegrees(-16 * easedPrepareAnimationProgress));


            playerRenderer.renderLeftHand(poseStack, multiBufferSource, packedLight, player);


        }


        poseStack.popPose();
    }
}
