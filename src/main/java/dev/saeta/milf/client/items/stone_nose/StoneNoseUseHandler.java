package dev.saeta.milf.client.items.stone_nose;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.items.AbstractUsableItemHandler;
import dev.saeta.milf.items.StoneNoseItem;
import dev.saeta.milf.networking.payloads.StoneNoseUsePayload;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;

public class StoneNoseUseHandler extends AbstractUsableItemHandler {
    private final static ResourceLocation SHADER = MILostFavor.locate("shaders/post/recall_concoction.json");
    private final static float NOSE_SCALE = 1.7f;

    private int shaderProgressTicks;
    private int shaderProgressPrevTicks;
    private int MAX_SHADER_TICKS = maxUseTicks;

    private PostChain postChain;
    private int lastWidth = -1;
    private int lastHeight = -1;

    public StoneNoseUseHandler() {
        super(StoneNoseItem.USE_TICKS);
        this.prepareAnimationSpeed = 0.12f;
    }

    @Override
    public void handleInteractions(InputEvent.MouseButton.InteractionKeyMappingTriggered event) {
        if(isPrimed && event.getHand() == InteractionHand.OFF_HAND) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @Override
    public void onTick() {
        shaderProgressPrevTicks = shaderProgressTicks;
        super.onTick();
        if(isHoldingLMB && isPrimed){
            if(useTicks < maxUseTicks){
                useTicks++;
            }

            if(shaderProgressTicks < maxUseTicks){
                shaderProgressTicks++;
            }

            getOrLoadChain(Minecraft.getInstance());
            if(useTicks == maxUseTicks * 3/4) {
                Minecraft.getInstance().player.playSound(SoundEvents.SNIFFER_SNIFFING);
            }
            if(useTicks == maxUseTicks ) {
                useTicks = 0;
                Minecraft.getInstance().player.playSound(SoundEvents.TURTLE_AMBIENT_LAND, 1.9f, 1.4f);
                PacketDistributor.sendToServer(new StoneNoseUsePayload());
                isPrimed = false;
                isHoldingLMB = false;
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

    @Override
    public boolean onLeftClick(boolean isPress) {
        if(!isPress){
            useTicks = 0;
        }
        return super.onLeftClick(isPress);
    }

    @Override
    public void onRenderFrame(RenderFrameEvent.Post event) {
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

    private PostChain getOrLoadChain(Minecraft minecraft) {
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

    private void closeChain(){
        if(postChain != null){
            postChain.close();
            postChain = null;
        }
    }

    @Override
    public boolean isTicking() {
        return false;
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null && Minecraft.getInstance().player.getMainHandItem().is(MILFItemTags.STONE_NOSES);
    }

    @Override
    protected boolean canUse() {
        return isPrimed;
    }

    @Override
    public void onDeath() {
        closeChain();
        super.onDeath();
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
    protected boolean canEliminateMeself() {
        return shaderProgressTicks == 0;
    }

    @Override
    protected void renderHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            float equipProgress,
            float swingProgress,
            float prepareAnimationLocalProgress
    ) {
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

        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);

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
