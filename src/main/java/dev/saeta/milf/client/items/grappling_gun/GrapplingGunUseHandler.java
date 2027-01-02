package dev.saeta.milf.client.items.grappling_gun;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.client.AbstractUsableItemHandler;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.networking.payloads.GrapplingGunUsePayload;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import static dev.saeta.milf.items.GrapplingGunItem.getNearbyFencePos;

public class GrapplingGunUseHandler extends AbstractUsableItemHandler {

    private BlockPos lastNearbyPos;
    private BlockPos lasDestinationPos;

    public GrapplingGunUseHandler() {
        super(12);
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null && Minecraft.getInstance().player.getMainHandItem().is(MILFItems.GRAPPLING_GUN);
    }

    @Override
    protected boolean canUse() {
        Player player = Minecraft.getInstance().player;

        return useTicks == 0 &&
                isPrimed &&
                player.onGround() &&
                !Minecraft.getInstance().level.getBlockState(player.getOnPos()).isAir();
    }

    @Override
    public void onUse() {
        if (lastNearbyPos != null && lasDestinationPos != null) {
            useTicks = maxUseTicks;

            PacketDistributor.sendToServer(new GrapplingGunUsePayload(lastNearbyPos, lasDestinationPos));
        }
    }

    @Override
    public boolean shouldRenderOffhand() {
        return false;
    }

    @Override
    public boolean shouldConsumeLMB() {
        return isPrimed;
    }

    @Override
    public boolean onLeftClick(boolean isPress) {
        if (!isPress) {
            lastNearbyPos = null;
            lasDestinationPos = null;
        }
        return super.onLeftClick(isPress);
    }

    @Override
    public void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (Minecraft.getInstance().player != null &&
                !Minecraft.getInstance().player.getCooldowns().isOnCooldown(MILFItems.GRAPPLING_GUN.asItem()) &&
                isPrimed &&
                prepareAnimationProgress >= 0.95 &&
                Minecraft.getInstance().player.onGround() &&
                !Minecraft.getInstance().level.getBlockState(Minecraft.getInstance().player.getOnPos()).isAir()
        ) {
            renderZiplinePlacement(Minecraft.getInstance().player, event.getPoseStack(), event.getCamera());
        }
    }

    private void renderZiplinePlacement(Player player, PoseStack pose, Camera camera) {
        var ziplinePlacementPos = getLookingAtBlockPos(player, 28);
        if (ziplinePlacementPos == null) return;

        Level level = Minecraft.getInstance().level;

        var playerBlockPos = player.getOnPos().above();
        var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        BlockPos fencePosNearDestination = getNearbyFencePos(level, ziplinePlacementPos);
        BlockPos fencePosNearPlayer = getNearbyFencePos(level, playerBlockPos);

        BlockPos pos1, pos2;

        boolean isPos1Pole = false, isPos2Pole = false;

        if (fencePosNearDestination != null) {
            pos1 = fencePosNearDestination;
        } else if (checkColumnFromPos(Minecraft.getInstance().level, ziplinePlacementPos, 3)) {
            pos1 = ziplinePlacementPos.above(2);
            isPos1Pole = true;
        } else {
            pos1 = null;
        }

        if (fencePosNearPlayer != null) {
            pos2 = fencePosNearPlayer;
        } else if (checkColumnFromPos(Minecraft.getInstance().level, playerBlockPos, 3)) {
            pos2 = playerBlockPos.above(2);
            isPos2Pole = true;
        } else {
            pos2 = null;
        }

        lasDestinationPos = pos1;
        lastNearbyPos = pos2;

        if (lastNearbyPos == null || lasDestinationPos == null) return;

        Vec3 cameraPos = camera.getPosition();

        renderFence(pose, pos1, cameraPos, bufferSource, isPos1Pole);
        renderFence(pose, pos2, cameraPos, bufferSource, isPos2Pole);

        renderZipline(
                pos1.getCenter().add(0, 0.3, 0),
                pos2.getCenter().add(0, 0.3, 0),
                25,
                pose,
                bufferSource.getBuffer(RenderType.lines()),
                cameraPos,
                (float) Math.max((Math.sqrt(pos1.distSqr(pos2)) / 28 * 2.5), 0.8)
        );


    }

    private boolean checkColumnFromPos(Level level, BlockPos pos, int height) {
        for (int i = 0; i < height; i++) {
            if (!level.isEmptyBlock(pos.above(i))) return false;
        }
        return true;
    }

    private BlockPos getLookingAtBlockPos(Player player, int maxDistance) {
        var eyePosition = player.getEyePosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        var lookVector = player.getLookAngle();

        var traceEnd = eyePosition.add(lookVector.scale(maxDistance));
        var blockHit = player.level().clip(new ClipContext(
                eyePosition,
                traceEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        if (blockHit.getType() != HitResult.Type.MISS) {
            var direction = blockHit.getDirection();
            var isBottomFace = direction.step().y == -1;
            var blockPos = blockHit.getBlockPos();

            if (isBottomFace) {
                return null;
            }

            return blockPos.above();
        }

        return null;
    }


    private void renderFence(
            PoseStack pose,
            BlockPos fencePos,
            Vec3 cameraPos,
            MultiBufferSource bufferSource,
            boolean isFullPole
    ) {
        pose.pushPose();
        float fenceOffset = 6 / 16f;

        double yOffset = fencePos.getY() - cameraPos.y;
        if (isFullPole) {
            yOffset -= 2;
        }

        pose.translate(fencePos.getX() - cameraPos.x, yOffset, fencePos.getZ() - cameraPos.z);
        LevelRenderer.renderLineBox(
                pose, bufferSource.getBuffer(RenderType.lines()),
                fenceOffset, 0, fenceOffset,
                1 - fenceOffset, isFullPole ? 3 : 1, 1 - fenceOffset,
                0.953f, 0.784f, 0.969f, 1
        );


        pose.popPose();
    }

    private void renderZipline(Vec3 fromPos, Vec3 toPos, int segments, PoseStack pose, VertexConsumer consumer, Vec3 cameraPos, float sag) {

        var midPos = fromPos.add(toPos).scale(0.5);
        var controlPos = midPos.add(0, -sag, 0);

        renderBezierCurve(pose, consumer, fromPos, controlPos, toPos, cameraPos, segments, 0.953f, 0.784f, 0.969f, 1);
    }

    private void renderBezierCurve(
            PoseStack pose,
            VertexConsumer consumer,
            Vec3 fromPos,
            Vec3 controlPos,
            Vec3 toPos,
            Vec3 cameraPos,
            int segments,
            float r,
            float g,
            float b,
            float a
    ) {
        var matrix = pose.last().pose();
        Vec3 previousPoint = fromPos;

        for (int i = 1; i <= segments; i++) {
            float t = (float) i / segments;
            var currentPoint = getQuadraticBezierPoint(fromPos, controlPos, toPos, t);

            consumer.addVertex(matrix,
                    (float) (previousPoint.x - cameraPos.x),
                    (float) (previousPoint.y - cameraPos.y),
                    (float) (previousPoint.z - cameraPos.z)
            ).setColor(r, g, b, a).setNormal(0, 1, 0);

            consumer.addVertex(matrix,
                    (float) (currentPoint.x - cameraPos.x),
                    (float) (currentPoint.y - cameraPos.y),
                    (float) (currentPoint.z - cameraPos.z)
            ).setColor(r, g, b, a).setNormal(0, 1, 0);

            previousPoint = currentPoint;
        }
    }

    private Vec3 getQuadraticBezierPoint(Vec3 fromPos, Vec3 controlPos, Vec3 toPos, float t) {
        float u = 1 - t;
        float tt = t * t;
        float uu = u * u;

        double x = (uu * fromPos.x) + (2 * u * t * controlPos.x) + (tt * toPos.x);
        double y = (uu * fromPos.y) + (2 * u * t * controlPos.y) + (tt * toPos.y);
        double z = (uu * fromPos.z) + (2 * u * t * controlPos.z) + (tt * toPos.z);

        return new Vec3(x, y, z);
    }

    @Override
    protected void renderHands(ItemStack stack, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, float equipProgress, float swingProgress, float prepareAnimationLocalProgress, InteractionHand interactionHand) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();

        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeOutExpo(interpolatedUseProgress);

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);

        poseStack.translate(0.43 - 0.2 * easedPrepareAnimationProgress, -1.11 + 0.3 * easedPrepareAnimationProgress, -0.28);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-180));

        poseStack.mulPose(Axis.XP.rotationDegrees(-130 * easedPrepareAnimationProgress));


        poseStack.mulPose(Axis.XP.rotationDegrees(-21 * easedUseProgress));
        poseStack.mulPose(Axis.ZP.rotationDegrees(6 * easedUseProgress));

        poseStack.translate(0.06 * easedUseProgress, -0.12 * easedUseProgress, 0);


        poseStack.pushPose();

        poseStack.pushPose();

        poseStack.translate(-0, -0.1, -0.05);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-12 * easedPrepareAnimationProgress));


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

        poseStack.popPose();

        poseStack.pushPose();

        poseStack.translate(-0.26, 0.1, 0);

        poseStack.mulPose(Axis.ZP.rotationDegrees(7 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(-22 * easedPrepareAnimationProgress));


        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.leftArm,
                model.leftSleeve
        );

        poseStack.popPose();


        poseStack.translate(-0.08, 0.88, 0.16);


        poseStack.scale(1, 1, 1);

        poseStack.mulPose(Axis.YP.rotationDegrees(-175));
        poseStack.mulPose(Axis.XP.rotationDegrees(50));
        poseStack.mulPose(Axis.ZP.rotationDegrees(7));

        itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                packedLight,
                109,
                poseStack,
                multiBufferSource,
                player.level(),
                0
        );

        poseStack.popPose();


        poseStack.popPose();
    }
}
