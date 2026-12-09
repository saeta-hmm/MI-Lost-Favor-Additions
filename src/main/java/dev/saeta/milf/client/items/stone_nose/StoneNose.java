package dev.saeta.milf.client.items.stone_nose;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.items.StoneNoseItem;
import dev.saeta.milf.networking.payloads.StoneNoseUsePayload;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class StoneNose {

    private final static ResourceLocation SHADER = MILostFavor.locate("shaders/post/recall_concoction.json");
    private final static int MAX_USE_TICKS = StoneNoseItem.USE_TICKS;
    private final static float NOSE_SCALE = 1.7f;

    private static boolean isRenderingArms = false;
    private static boolean isPrimed = false;
    private static boolean isHolding = false;

    private static float prepareAnimationProgress = 0;
    private static float prevPrepareAnimationProgress = 0;

    private static int shaderProgressTicks;
    private static int shaderProgressPrevTicks;
    private final static int MAX_SHADER_TICKS = MAX_USE_TICKS;

    private static int useTicks = 0;
    private static int prevUseTicks = 0;

    private static PostChain postChain;
    private static int lastWidth = -1;
    private static int lastHeight = -1;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        prevPrepareAnimationProgress = prepareAnimationProgress;
        prevUseTicks = useTicks;
        shaderProgressPrevTicks = shaderProgressTicks;

        if (isPrimed) {

            prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 1, 0.12f);

        }

        if(isHolding) {
            if(useTicks < MAX_USE_TICKS) {
                useTicks++;
            }
            if(shaderProgressTicks < MAX_USE_TICKS) {
                shaderProgressTicks++;
            }
            getOrLoadChain(Minecraft.getInstance());
            if(useTicks == MAX_USE_TICKS * 3/4) {
                Minecraft.getInstance().player.playSound(SoundEvents.SNIFFER_SNIFFING);
            }
            if(useTicks == MAX_USE_TICKS ) {
                useTicks = 0;
                Minecraft.getInstance().player.playSound(SoundEvents.TURTLE_AMBIENT_LAND, 1.9f, 1.4f);
                PacketDistributor.sendToServer(new StoneNoseUsePayload());
                isPrimed = false;
                isHolding = false;
                prepareAnimationProgress = 0;
            }
        } else {
            if(shaderProgressTicks > 0) {
                shaderProgressTicks -= 4;
                if(shaderProgressTicks <= 0) {
                    shaderProgressTicks = 0;
                }
            } else {
                closeChain();
            }
        }


    }

    @SubscribeEvent
    public static void handleClick(InputEvent.MouseButton.Pre event) {

        if (event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT) {

            if (event.getAction() == InputConstants.PRESS) {

                Minecraft minecraft = Minecraft.getInstance();

                Player player = minecraft.player;
                if (player != null && minecraft.screen == null && player.getMainHandItem().is(MILFItemTags.STONE_NOSES)) isPrimed = true;


            } else if (event.getAction() == InputConstants.RELEASE) {
                if (isPrimed) {
                    isPrimed = false;
                    isHolding = false;
                    prepareAnimationProgress = 0;

                }
            }

        }

        if (isPrimed && event.getButton() == InputConstants.MOUSE_BUTTON_LEFT) {

            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;

            if (player == null) return;

            if (!player.getMainHandItem().is(MILFItemTags.STONE_NOSES)) {
                isPrimed = false;
                prepareAnimationProgress = 0;

                return;
            }

            if (event.getAction() == InputConstants.RELEASE) {
                isHolding = false;
                useTicks = 0;
                event.setCanceled(true);
            } else {

                isHolding = true;

                event.setCanceled(true);
            }


        }

    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Post event) {
        if(postChain != null) {
            Player player = Minecraft.getInstance().player;
            if(player != null) {

                float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
                float prevProgress = (float) shaderProgressPrevTicks / MAX_SHADER_TICKS;
                float progress = (float) shaderProgressTicks / MAX_SHADER_TICKS;

                progress = Mth.lerp(partialTick, prevProgress, progress);
                progress = RenderUtil.EasingFunctions.easeInOutSine(progress);

                postChain.setUniform("Intensity", progress);

                postChain.process(partialTick);

            }

        }
    }

    private static PostChain getOrLoadChain(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        if (postChain == null) {
            try {

                postChain = new PostChain(
                        minecraft.getTextureManager(),
                        minecraft.getResourceManager(),
                        minecraft.getMainRenderTarget(),
                        SHADER
                );
                postChain.resize(width, height);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (width != lastWidth || height != lastHeight) {

            postChain.resize(width, height);
            lastWidth = width;
            lastHeight = height;
        }


        return postChain;
    }

    private static void closeChain(){
        if(postChain != null){
            postChain.close();
            postChain = null;
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {

        if (isRenderingArms) return;

        if (isPrimed) {

            event.setCanceled(true);

            isRenderingArms = true;

            try {
                renderHands(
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

    private static void renderHands(ItemStack stack, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight) {


        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) return;

        if (!player.getMainHandItem().is(MILFItemTags.STONE_NOSES)) {
            isPrimed = false;
            prepareAnimationProgress = 0;

            return;
        }

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        poseStack.pushPose();

        float useProgress = (float) useTicks / MAX_USE_TICKS;
        float prevUseProgress = (float) prevUseTicks / MAX_USE_TICKS;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevPrepareAnimationProgress, prepareAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);

        poseStack.translate(0.19 - 0.2 * easedPrepareAnimationProgress, -1.03 + 0.3 * easedPrepareAnimationProgress, -0.28);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-180));

        poseStack.mulPose(Axis.XP.rotationDegrees(-130 * easedPrepareAnimationProgress));


        poseStack.pushPose();

        if(easedUseProgress < 0.5){
            poseStack.translate(0.01*Math.sin(interpolatedUseProgress*170),0.01*Math.sin(interpolatedUseProgress*130),0.01*Math.sin(interpolatedUseProgress*190));

        } else {
            poseStack.translate(0, (easedUseProgress-0.5)*2 * -0.1, (easedUseProgress-0.5)*2 * 0.06);
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (25 * (easedUseProgress-0.5)*2)));
        }



        if(interpolatedUseProgress > 0.75) {
            var localProgress = RenderUtil.EasingFunctions.easeOutExpo17((float) (interpolatedUseProgress-0.75)*4);
            poseStack.translate(0,-0.5 * (localProgress),-0.5 * (localProgress));
        }

        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(-5 * easedPrepareAnimationProgress));
        if(easedUseProgress > 0.6){
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (5 * (easedUseProgress-0.5)*2)));
        }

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

        poseStack.mulPose(Axis.ZP.rotationDegrees(5 * easedPrepareAnimationProgress));
        if(easedUseProgress > 0.6){
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress-0.5)*2)));
        }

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



        poseStack.translate(-0.02, 0.745, -0.03);


        poseStack.scale(NOSE_SCALE, NOSE_SCALE, NOSE_SCALE);

        poseStack.mulPose(Axis.XP.rotationDegrees(-55));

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


        poseStack.popPose();


    }

}