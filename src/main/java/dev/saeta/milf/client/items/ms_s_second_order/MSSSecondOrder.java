package dev.saeta.milf.client.items.ms_s_second_order;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.networking.payloads.MSSSecondOrderPayload;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class MSSSecondOrder {
    private final static ResourceLocation SHADER = MILostFavor.locate("shaders/post/static.json");
    private final static ResourceLocation SCREEN_SHADER = MILostFavor.locate("shaders/post/static_screen.json");
    private static int shaderProgressTicks;
    private static int shaderProgressPrevTicks;

    private static PostChain screenPostChain;
    private static PostChain staticPostChain;

    private static RenderTarget staticInput;
    private static RenderTarget staticOutput;

    private final static int MAX_USE_TICKS = 18;
    private final static int MAX_SHADER_TICKS = 20;

    private static boolean isRenderingArms = false;
    private static boolean isPrimed = false;

    private static float prepareAnimationProgress = 0;
    private static float prevPrepareAnimationProgress = 0;

    private static int useTicks = 0;
    private static int prevUseTicks = 0;

    private static float currentAlpha = 0f;


    private static boolean isRecovering = false;

    private static Vec3 currentTpPos = null;
    private static Vec3 lastValidPos = null;
    private static int validPosTicks = 0;

    private static int lastWidth = -1;
    private static int lastHeight = -1;

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Post event) {
        if(screenPostChain != null) {
            Player player = Minecraft.getInstance().player;
            if(player != null) {

                float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
                float prevProgress = (float) shaderProgressPrevTicks / MAX_SHADER_TICKS;
                float progress = (float) shaderProgressTicks / MAX_SHADER_TICKS;

                progress = Mth.lerp(partialTick, prevProgress, progress);

                screenPostChain.setUniform("Intensity", progress);

                screenPostChain.process(partialTick);

            }

        }
    }

    private static void ensureInitialized(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        if (screenPostChain == null) {
            try {

                screenPostChain = new PostChain(
                        minecraft.getTextureManager(),
                        minecraft.getResourceManager(),
                        minecraft.getMainRenderTarget(),
                        SCREEN_SHADER
                );
                screenPostChain.resize(width, height);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (width != lastWidth || height != lastHeight) {

            screenPostChain.resize(width, height);
            lastWidth = width;
            lastHeight = height;
        }

        if (staticPostChain == null) {
            try {

                staticPostChain = new PostChain(
                        minecraft.getTextureManager(),
                        minecraft.getResourceManager(),
                        minecraft.getMainRenderTarget(),
                        SHADER
                );
                staticPostChain.resize(width, height);

                staticInput = staticPostChain.getTempTarget("milf:static_input");
                staticOutput = staticPostChain.getTempTarget("milf:static_output");

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (width != lastWidth || height != lastHeight) {

            staticPostChain.resize(width, height);
            lastWidth = width;
            lastHeight = height;
        }

    }

    private static void closeChain(){
        if(screenPostChain != null){
            screenPostChain.close();
            screenPostChain = null;



        }
        if(staticPostChain != null){
            staticPostChain.close();
            staticPostChain = null;
            staticInput = null;
            staticOutput = null;
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event){
        prevPrepareAnimationProgress = prepareAnimationProgress;
        prevUseTicks = useTicks;
        shaderProgressPrevTicks = shaderProgressTicks;

        if(isPrimed) {

            prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 1, 0.2f);
            currentAlpha = Mth.approach(currentAlpha, 1, currentAlpha * currentAlpha  + 0.03f);
            if(shaderProgressTicks < MAX_SHADER_TICKS / 8){
                shaderProgressTicks++;
            } else if (shaderProgressTicks > MAX_SHADER_TICKS / 8){
                shaderProgressTicks--;
                currentAlpha = Mth.approach(currentAlpha, 0, currentAlpha * currentAlpha  - 0.03f);
            }
            if(validPosTicks > 0){
                validPosTicks--;
                if(validPosTicks == 0){
                    lastValidPos = null;
                }
            }
            ensureInitialized(Minecraft.getInstance());
        } else {
            if(shaderProgressTicks > 0) {
                shaderProgressTicks --;
            } else {
                closeChain();
            }
        }

        if(useTicks != 0){
            useTicks--;
//            if(useTicks == MAX_USE_TICKS / 2){
//                prepareAnimationProgress = 0.6f;
//            }
        } else if(isRecovering){
            isRecovering = false;
        }

    }

    @SubscribeEvent
    public static void handleClick(InputEvent.MouseButton.Pre event){

        if(event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT ){

            if(event.getAction() == InputConstants.PRESS){

                Minecraft minecraft = Minecraft.getInstance();

                Player player = minecraft.player;
                if (player != null && minecraft.screen == null && player.getMainHandItem().is(MILFItemTags.REALITY_DESTABILIZERS)) {
                    isPrimed = true;
                    validPosTicks = 0;
                    lastValidPos = null;
                }


            } else if (event.getAction() == InputConstants.RELEASE){
                if(isPrimed) {
                    isPrimed = false;
                    prepareAnimationProgress = 0;
                    currentAlpha = 0;
                }
            }

        }

        if(isPrimed && event.getButton() == InputConstants.MOUSE_BUTTON_LEFT){

            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;

            if (player == null) return;

            if(!player.getMainHandItem().is(MILFItemTags.REALITY_DESTABILIZERS)) {
                isPrimed = false;
                prepareAnimationProgress = 0;
                currentAlpha = 0;
                return;
            }

            if(event.getAction() == InputConstants.RELEASE) {
                event.setCanceled(true);
            } else {

                if(useTicks == 0){

                    if(currentTpPos != null && !player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
                        currentAlpha = 0;
                        useTicks = MAX_USE_TICKS;
                        shaderProgressTicks = MAX_SHADER_TICKS;

                        PacketDistributor.sendToServer(new MSSSecondOrderPayload(currentTpPos));
                        isRecovering = true;
                    }



                }

                event.setCanceled(true);
            }


        }

    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {

        if(isRenderingArms) return;

        if(event.getHand() == InteractionHand.OFF_HAND) return;

        if (!isPrimed) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;

        if(player == null) return;

        if(!player.getMainHandItem().is(MILFItemTags.REALITY_DESTABILIZERS)) {
            isPrimed = false;
            prepareAnimationProgress = 0;
            currentAlpha = 0;
            return;
        }



        event.setCanceled(true);

        isRenderingArms = true;

        if(player.getMainHandItem().is(MILFItems.MS_S_SECOND_ORDER)){
            try{
                renderRapierHands(
                        event.getItemStack(),
                        event.getPoseStack(),
                        event.getMultiBufferSource(),
                        event.getPackedLight()
                );
            } finally {
                isRenderingArms = false;
            }
        } else {
            try{
                renderItemHands(
                        event.getItemStack(),
                        event.getPoseStack(),
                        event.getMultiBufferSource(),
                        event.getPackedLight()
                );
            } finally {
                isRenderingArms = false;
            }
        }




    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {

        if(!isPrimed) return;

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {

            updateTpDestination();
        } else if(event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {

            if(currentTpPos != null) {
                renderTpDestination();
            }

        }


    }

    private static void renderRapierHands(ItemStack stack, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight){

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if(!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();


        float useProgress = (float) useTicks / MAX_USE_TICKS;
        float prevUseProgress = (float) prevUseTicks / MAX_USE_TICKS;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutSine(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevPrepareAnimationProgress, prepareAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);



        poseStack.translate(0.79 - 0.2 * easedPrepareAnimationProgress, -0.84+ 0.31 * easedPrepareAnimationProgress, -0.08);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-65* easedPrepareAnimationProgress));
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

    private static void renderItemHands(ItemStack stack, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight){

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if(!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();


        float useProgress = (float) useTicks / MAX_USE_TICKS;
        float prevUseProgress = (float) prevUseTicks / MAX_USE_TICKS;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevPrepareAnimationProgress, prepareAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);



        poseStack.translate(0.69 - 0.2 * easedPrepareAnimationProgress, -0.5+ 0.31 * easedPrepareAnimationProgress, 0.9 + (-0.18-0.9)* easedPrepareAnimationProgress);

        poseStack.mulPose(Axis.ZP.rotationDegrees(-65* easedPrepareAnimationProgress));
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

    private static void updateTpDestination() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if(player == null || !(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;

        Vec3 position = getTargetPos(player, 8, 15);
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 cameraPos = camera.getPosition();

        if(position == null) {
            if(currentTpPos != null) {
                lastValidPos = currentTpPos.add(0,0,0);
                validPosTicks = 8;
            }
            currentTpPos = null;
        } else {
            currentTpPos = position;
        }

        if(currentTpPos == null && lastValidPos == null) {
            return;
        } else if (currentTpPos == null) {
            position = lastValidPos;
        }

        ensureInitialized(minecraft);
        minecraft.renderBuffers().bufferSource().endBatch();

        minecraft.getMainRenderTarget().bindWrite(false);

        staticInput.clear(Minecraft.ON_OSX);
        staticInput.bindWrite(false);

        PoseStack poseStack = new PoseStack();

        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        StaticEffectMultiBufferSource wrappedBufferSource = new StaticEffectMultiBufferSource(bufferSource, currentAlpha);
        StaticEffectMultiBufferSource.staticShader.safeGetUniform("AlphaMultiplier").set(currentAlpha);

        float rotation = player.lerpTargetYRot();

        poseStack.pushPose();

        poseStack.translate(- cameraPos.x, - cameraPos.y, - cameraPos.z);

        if(minecraft.options.getCameraType() != CameraType.FIRST_PERSON) {
            playerRenderer.render(
                    player,
                    rotation,
                    Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                    poseStack,
                    wrappedBufferSource,
                    15728880
            );
        }

        poseStack.translate( position.x, position.y, position.z);

        playerRenderer.render(
                player,
                rotation,
                Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                poseStack,
                wrappedBufferSource,
                15728880
        );

        poseStack.popPose();

        minecraft.renderBuffers().bufferSource().endBatch();
        minecraft.getMainRenderTarget().bindWrite(false);
    }

    private static void renderTpDestination() {
        Minecraft minecraft = Minecraft.getInstance();

        RenderSystem.setShaderColor(1f,1f,1f,1f);

        staticPostChain.process(minecraft.getTimer().getGameTimeDeltaPartialTick(false));

        minecraft.getMainRenderTarget().bindWrite(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
        );

        staticOutput.blitToScreen(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight(), false);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();

        minecraft.getMainRenderTarget().bindWrite(false);
    }

    private static Vec3 getTargetPos(Player player, int maxDistance, int additionalDistance) {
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

            if(isBottomFace) return null;

            if(!isSideFace ) return blockHitLocation;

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
