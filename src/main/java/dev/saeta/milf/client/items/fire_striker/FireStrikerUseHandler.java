package dev.saeta.milf.client.items.fire_striker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.client.AbstractUsableItemHandler;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.networking.payloads.FireStrikerUsePayload;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import static dev.saeta.handbaglib.util.RenderUtil.applyItemArmAttackTransform;
import static dev.saeta.handbaglib.util.RenderUtil.applyItemArmTransform;

public class FireStrikerUseHandler extends AbstractUsableItemHandler {

    private final static int SOUND_DELAY = 4;

    public FireStrikerUseHandler() {
        super(50);
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null &&
                Minecraft.getInstance().player.getMainHandItem().is(MILFItems.FIRE_STRIKER) &&
                Minecraft.getInstance().player.getOffhandItem().is(Items.FLINT);
    }

    @Override
    protected boolean canUse() {
        return true;
    }

    @Override
    protected void onPrimedTick() {
        super.onPrimedTick();
        if (isHoldingLMB) {
            useTicks++;

            if (useTicks == maxUseTicks / 3 - SOUND_DELAY) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.FLINTANDSTEEL_USE, 0.64f, 0.8f));
                spawnParticles();
            } else if (useTicks == maxUseTicks * 2 / 3 - SOUND_DELAY) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.FLINTANDSTEEL_USE, 0.84f, 0.95f));
                spawnParticles();
            } else if (useTicks == maxUseTicks - SOUND_DELAY) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.FLINTANDSTEEL_USE, 1f, 1.22f));
                spawnParticles();
            }

            if (useTicks == maxUseTicks) {
                isHoldingLMB = false;
                useTicks = 0;
                prevUseTicks = 0;
                Minecraft minecraft = Minecraft.getInstance();
                Player player = minecraft.player;
                if (player == null) return;

                HitResult hitResult = minecraft.hitResult;

                if (hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS) {

                    BlockPos pos = blockHitResult.getBlockPos();
                    PacketDistributor.sendToServer(new FireStrikerUsePayload(pos));

                }
            }
        }
    }

    @Override
    public boolean onLeftClick(boolean isPress) {
        if (!isPress) {
            useTicks = 0;
            prevUseTicks = 0;
        }
        return super.onLeftClick(isPress);

    }

    @Override
    public boolean isTicking() {
        return !isHoldingLMB;
    }

    private void spawnParticles() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;
        HitResult hitResult = minecraft.hitResult;

        if (player == null || level == null || hitResult == null) return;

        Vec3 lookVector = player.getLookAngle();
        Vec3 eyePosition = player.getEyePosition();

        Vec3 flintPosition = eyePosition.add(lookVector.scale(0.39));
        level.addParticle(
                ParticleTypes.SMOKE,
                flintPosition.x, flintPosition.y - 0.23, flintPosition.z,
                0, -0.109 * 1.66, 0
        );

        if (hitResult.getType() == HitResult.Type.MISS) return;

        Vec3 hitVector = hitResult.getLocation();

        level.addParticle(
                ParticleTypes.WHITE_SMOKE,
                hitVector.x, hitVector.y, hitVector.z,
                0, 0, 0
        );

    }

    @Override
    protected boolean areBothItemsHandled() {
        return true;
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

        if (player == null) return;

        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();

        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);

        float prevUseProgress = (float) prevUseTicks / maxUseTicks;
        float useProgress = (float) useTicks / maxUseTicks;

        float interpolatedProgress = RenderUtil.lerpClient(prevUseProgress, useProgress);

        float subProgress = (interpolatedProgress * 3f) % 1f;
        subProgress = RenderUtil.mapProgressTo010(subProgress);

        subProgress = RenderUtil.EasingFunctions.easeInExpo(subProgress);

        poseStack.pushPose();

        ItemDisplayContext context;
        if (stack.is(MILFItems.FIRE_STRIKER)) {

            context = ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;

            applyItemArmAttackTransform(poseStack, HumanoidArm.RIGHT, swingProgress);
            applyItemArmTransform(poseStack, HumanoidArm.RIGHT, equipProgress);

            poseStack.translate(-0.42 * easedPrepareAnimationProgress, easedPrepareAnimationProgress * 0.47 - 0.28 * subProgress, easedPrepareAnimationProgress * -0.16 - 0.13 * subProgress);

            poseStack.mulPose(Axis.XN.rotationDegrees(easedPrepareAnimationProgress * 35));
            poseStack.mulPose(Axis.ZN.rotationDegrees(easedPrepareAnimationProgress * 15));
            poseStack.mulPose(Axis.YN.rotationDegrees(easedPrepareAnimationProgress * -65));

            poseStack.mulPose(Axis.XN.rotationDegrees(easedPrepareAnimationProgress * 25 * subProgress));


            poseStack.mulPose(Axis.XN.rotationDegrees(easedPrepareAnimationProgress * 75));

        } else {

            context = ItemDisplayContext.FIRST_PERSON_LEFT_HAND;

            applyItemArmAttackTransform(poseStack, HumanoidArm.LEFT, swingProgress);
            applyItemArmTransform(poseStack, HumanoidArm.LEFT, equipProgress);

            //l/r  u/d f/b
            poseStack.translate(easedPrepareAnimationProgress * 0.44, easedPrepareAnimationProgress * 0.04, easedPrepareAnimationProgress * -0.36);

            poseStack.translate(0, 0, -0.11 * subProgress);
            poseStack.mulPose(Axis.XN.rotationDegrees(12 * subProgress));

            poseStack.mulPose(Axis.ZN.rotationDegrees(easedPrepareAnimationProgress * 15));
            poseStack.mulPose(Axis.ZN.rotationDegrees(easedPrepareAnimationProgress * -33));
            poseStack.mulPose(Axis.XN.rotationDegrees(easedPrepareAnimationProgress * 15));
        }


        entityRenderDispatcher.getItemInHandRenderer().renderItem(
                player,
                stack,
                context,
                context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                poseStack,
                multiBufferSource,
                packedLight
        );

        poseStack.popPose();
    }

}
