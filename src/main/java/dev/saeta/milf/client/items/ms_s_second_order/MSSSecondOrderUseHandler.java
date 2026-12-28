package dev.saeta.milf.client.items.ms_s_second_order;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.client.AbstractUsableItemHandler;
import dev.saeta.handbaglib.client.ShadersManager;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.networking.payloads.MSSSecondOrderPayload;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public class MSSSecondOrderUseHandler extends AbstractUsableItemHandler {

    private final static ResourceLocation SHADER = MILostFavor.locate("shaders/post/static.json");
    private final static ResourceLocation SCREEN_SHADER = MILostFavor.locate("shaders/post/static_screen.json");

    private final static int MAX_SHADER_TICKS = 20;

    private int shaderProgressTicks;
    private int shaderProgressPrevTicks;

    private float currentAlpha = 0f;

    private Vec3 currentTpPos = null;
    private Vec3 lastValidPos = null;
    private int validPosTicks = 0;


    public MSSSecondOrderUseHandler() {
        super(18);
        this.preAnimationFraction = 0.3f;
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null && Minecraft.getInstance().player.getMainHandItem().is(MILFItemTags.REALITY_DESTABILIZERS);
    }

    @Override
    protected boolean canUse() {
        return isPrimed && useTicks == 0 && currentTpPos != null && !Minecraft.getInstance().player.getCooldowns().isOnCooldown(Minecraft.getInstance().player.getMainHandItem().getItem());
    }

    @Override
    public void onTick() {
        shaderProgressPrevTicks = shaderProgressTicks;
        super.onTick();
    }

    @Override
    protected void onPrimedTick() {
        super.onPrimedTick();
        currentAlpha = Mth.approach(currentAlpha, 1, currentAlpha * currentAlpha + 0.03f);

        if (shaderProgressTicks == 0) {
            var screenShaderInstance = new ShadersManager.TickingShaderInstance(SCREEN_SHADER, () -> {

                float prevProgress = (float) shaderProgressPrevTicks / MAX_SHADER_TICKS;
                float progress = (float) shaderProgressTicks / MAX_SHADER_TICKS;

                progress = RenderUtil.lerpClient(prevProgress, progress);

                return progress;
            }, 109
            ).setPostChainHAndler((postChain, progress) -> {
                if (progress > 0) {
                    postChain.setUniform("Intensity", progress);
                    return true;
                }
                return false;
            });

            ShadersManager.pushNewInstance(screenShaderInstance);

            var shaderInstance = new ShadersManager.TickingShaderInstance(SHADER, () -> {

                float prevProgress = (float) shaderProgressPrevTicks / MAX_SHADER_TICKS;
                float progress = (float) shaderProgressTicks / MAX_SHADER_TICKS;

                progress = RenderUtil.lerpClient(prevProgress, progress);

                return progress;
            }, 109
            ).setPostChainHAndler((postChain, progress) -> false);

            ShadersManager.pushNewInstance(shaderInstance);
        }

        ShadersManager.resetInstanceTime(SHADER);
        ShadersManager.resetInstanceTime(SCREEN_SHADER);

        if (shaderProgressTicks < MAX_SHADER_TICKS / 8) {
            shaderProgressTicks++;
        } else if (shaderProgressTicks > MAX_SHADER_TICKS / 8) {
            shaderProgressTicks--;
            currentAlpha = Mth.approach(currentAlpha, 0, currentAlpha * currentAlpha - 0.03f);
        }
        if (validPosTicks > 0) {
            validPosTicks--;
            if (validPosTicks == 0) {
                lastValidPos = null;
            }
        }
        //ensureInitialized(Minecraft.getInstance());
    }

    @Override
    protected void onUnprimedTick() {
        super.onUnprimedTick();
        if (shaderProgressTicks > 0) {
            shaderProgressTicks--;
        }
    }

    @Override
    public boolean onRightClick(boolean isPress) {
        validPosTicks = 0;
        lastValidPos = null;
        if (!isPress) currentAlpha = 0f;
        return super.onRightClick(isPress);
    }

    @Override
    public boolean shouldConsumeLMB() {
        return useTicks != 0;
    }

    @Override
    public void onUse() {
        useTicks = maxUseTicks;

        currentAlpha = 0;
        shaderProgressTicks = MAX_SHADER_TICKS;

        PacketDistributor.sendToServer(new MSSSecondOrderPayload(currentTpPos));
        super.onUse();
    }

    @Override
    protected boolean canEliminateMeself() {
        return shaderProgressTicks == 0;
    }

    @Override
    public void onDeath() {
        ShadersManager.implodeInstance(SCREEN_SHADER);
        ShadersManager.implodeInstance(SHADER);
        super.onDeath();
    }

    @Override
    public void onRenderLevelStage(RenderLevelStageEvent event) {
        if (!isPrimed) return;

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {

            updateTpDestination();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {

            if (currentTpPos != null) {
                renderTpDestination();
            }

        }
    }

    @Override
    protected void applyPreAnimationTransforms(PoseStack poseStack, float preAnimationLocalProgress) {
        preAnimationLocalProgress = RenderUtil.EasingFunctions.easeInExpo(preAnimationLocalProgress);
        poseStack.translate(0, -preAnimationLocalProgress * 0.13, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(preAnimationLocalProgress * 30f));
        poseStack.mulPose(Axis.XN.rotationDegrees(preAnimationLocalProgress * 30f));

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
        if (stack.is(MILFItems.MS_S_SECOND_ORDER)) {
            renderRapierHands(
                    stack,
                    poseStack,
                    multiBufferSource,
                    packedLight,
                    prepareAnimationLocalProgress
            );
        } else {
            renderItemHands(
                    stack,
                    poseStack,
                    multiBufferSource,
                    packedLight,
                    prepareAnimationLocalProgress
            );
        }
    }

    private void renderRapierHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            float prepareAnimationLocalProgress
    ) {

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();


        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutSine(interpolatedUseProgress);

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);


        poseStack.translate(0.79 - 0.2 * easedPrepareAnimationProgress, -0.84 + 0.31 * easedPrepareAnimationProgress, -0.08);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-65 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.XP.rotationDegrees(-180 + 70 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(49 * easedPrepareAnimationProgress));


        poseStack.mulPose(Axis.ZP.rotationDegrees(-14 * easedUseProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(-18 * easedUseProgress));
        poseStack.mulPose(Axis.XP.rotationDegrees(85 * easedUseProgress));
        poseStack.translate(easedUseProgress * -0.1, easedUseProgress * 0.24, easedUseProgress * 0.14);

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


        poseStack.mulPose(Axis.YP.rotationDegrees(-90));

        poseStack.translate(-0.13, 1, 0.33);

        poseStack.mulPose(Axis.ZP.rotationDegrees(105));

        poseStack.scale(1.5f, 1.5f, 1.5f);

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

    private void renderItemHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            float prepareAnimationLocalProgress
    ) {

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();


        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);


        poseStack.translate(0.69 - 0.2 * easedPrepareAnimationProgress, -0.5 + 0.31 * easedPrepareAnimationProgress, 0.9 + (-0.18 - 0.9) * easedPrepareAnimationProgress);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-65 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.XP.rotationDegrees(-180 + 60 * easedPrepareAnimationProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(112 * easedPrepareAnimationProgress));


        poseStack.mulPose(Axis.ZP.rotationDegrees(-69 * easedUseProgress));
        poseStack.mulPose(Axis.YP.rotationDegrees(-18 * easedUseProgress));
        poseStack.mulPose(Axis.XP.rotationDegrees(12 * easedUseProgress));

        poseStack.mulPose(Axis.ZP.rotationDegrees(-69 * RenderUtil.mapProgressTo010(easedUseProgress)));


        poseStack.translate(easedUseProgress * -0.17, easedUseProgress * 0.14, easedUseProgress * 0.54);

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


        poseStack.mulPose(Axis.YP.rotationDegrees(-90));

        poseStack.translate(0.20, 1, 0.33);

        poseStack.mulPose(Axis.ZP.rotationDegrees(130));

        poseStack.scale(1.5f, 1.5f, 1.5f);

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

    private void updateTpDestination() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (player == null || !(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;

        Vec3 position = getTargetPos(player, 8, 15);
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 cameraPos = camera.getPosition();

        if (position == null) {
            if (currentTpPos != null) {
                lastValidPos = currentTpPos.add(0, 0, 0);
                validPosTicks = 8;
            }
            currentTpPos = null;
        } else {
            currentTpPos = position;
        }

        if (currentTpPos == null && lastValidPos == null) {
            return;
        } else if (currentTpPos == null) {
            position = lastValidPos;
        }

        Vec3 finalPosition = position;

        ShadersManager.getInstance(SHADER).ifPresent(staticShaderInstance -> {


            PostChain postChain = staticShaderInstance.getPostChain();

            if (postChain == null) return;

            blitToShader(
                    minecraft,
                    player,
                    cameraPos,
                    playerRenderer,
                    finalPosition,
                    postChain
            );

        });

    }

    public void blitToShader(
            Minecraft minecraft,
            LocalPlayer player,
            Vec3 cameraPos,
            PlayerRenderer playerRenderer,
            Vec3 position,
            PostChain postChain
    ) {
        minecraft.renderBuffers().bufferSource().endBatch();

        minecraft.getMainRenderTarget().bindWrite(false);

        RenderTarget staticInput = postChain.getTempTarget("milf:static_input");


        staticInput.clear(Minecraft.ON_OSX);
        staticInput.bindWrite(false);

        PoseStack poseStack = new PoseStack();

        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        StaticEffectMultiBufferSource wrappedBufferSource = new StaticEffectMultiBufferSource(bufferSource, currentAlpha);
        StaticEffectMultiBufferSource.staticShader.safeGetUniform("AlphaMultiplier").set(currentAlpha);

        float rotation = player.lerpTargetYRot();

        poseStack.pushPose();

        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        if (minecraft.options.getCameraType() != CameraType.FIRST_PERSON) {
            playerRenderer.render(
                    player,
                    rotation,
                    Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                    poseStack,
                    wrappedBufferSource,
                    LightTexture.FULL_BRIGHT
            );
        }

        poseStack.translate(position.x, position.y, position.z);

        playerRenderer.render(
                player,
                rotation,
                Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                poseStack,
                wrappedBufferSource,
                LightTexture.FULL_BRIGHT
        );

        poseStack.popPose();

        minecraft.renderBuffers().bufferSource().endBatch();
        minecraft.getMainRenderTarget().bindWrite(false);
    }

    private void renderTpDestination() {
        Minecraft minecraft = Minecraft.getInstance();

        ShadersManager.getInstance(SHADER).ifPresent(staticShaderInstance -> {

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

            PostChain postChain = staticShaderInstance.getPostChain();

            if (postChain == null) return;

            postChain.process(minecraft.getTimer().getGameTimeDeltaPartialTick(false));

            minecraft.getMainRenderTarget().bindWrite(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ZERO,
                    GlStateManager.DestFactor.ONE
            );

            RenderTarget staticOutput = postChain.getTempTarget("milf:static_output");

            staticOutput.blitToScreen(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight(), false);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();

            minecraft.getMainRenderTarget().bindWrite(false);
        });


    }

    private Vec3 getTargetPos(Player player, int maxDistance, int additionalDistance) {
        Vec3 eyePosition = player.getEyePosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        Vec3 lookVector = player.getLookAngle();

        Vec3 traceEnd = eyePosition.add(lookVector.scale(maxDistance));

        Level level = player.level();

        BlockHitResult blockHitResult = level.clip(new ClipContext(

                eyePosition,
                traceEnd.add(lookVector.scale(additionalDistance)),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player

        ));

        if (blockHitResult.getType() != BlockHitResult.Type.MISS) {
            Direction direction = blockHitResult.getDirection();
            boolean isSideFace = direction.step().y() == 0f;
            boolean isBottomFace = direction.step().y() == -1f;

            Vec3 blockHitLocation = blockHitResult.getLocation();

            if (isBottomFace) return null;

            if (!isSideFace) return blockHitLocation;

            BlockPos blockPos = blockHitResult.getBlockPos();

            if (level.getBlockState(blockPos.above()).isAir()) {
                return new Vec3(blockHitLocation.x, blockPos.getCenter().add(0, 0.5, 0).y, blockHitLocation.z);
            } else if (level.getBlockState(blockPos.above().above()).isAir()) {
                return new Vec3(blockHitLocation.x, blockPos.above().getCenter().add(0, 0.5, 0).y, blockHitLocation.z);
            } else {
                return new Vec3(blockHitLocation.x, blockHitLocation.y, blockHitLocation.z).add(lookVector.scale(-1));
            }
        }

        return traceEnd;

    }
}
