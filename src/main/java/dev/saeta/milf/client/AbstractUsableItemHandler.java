package dev.saeta.milf.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.*;

public abstract class AbstractUsableItemHandler {

    protected final int maxUseTicks;

    protected boolean isPrimed = false;
    protected boolean isHoldingLMB = false;

    protected int useTicks = 0;
    protected int prevUseTicks = 0;

    protected float prepareAnimationProgress = 0;
    protected float prevPrepareAnimationProgress = 0;

    protected float prepareAnimationSpeed = 0.1f;
    protected boolean isRenderingArms = false;

    protected float preAnimationFraction = 0.2f;

    protected boolean shouldTryToEliminateMeself;

    public AbstractUsableItemHandler(int maxUseTicks){
        this.maxUseTicks = maxUseTicks;
    };

    public void handleInteractions(InputEvent.MouseButton.InteractionKeyMappingTriggered event){
        if(isPrimed) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    public boolean shouldRenderOffhand(){
        return true;
    }

    public void onTick(){
        prevPrepareAnimationProgress =  prepareAnimationProgress;;
        prevUseTicks = useTicks;

        if(isPrimed) {
            onPrimedTick();
        } else {
            onUnprimedTick();
        }



        if(useTicks != 0 && isTicking()){
            useTicks--;
            onUseTick();
            if (useTicks == 0){
                onUseEnd();
            }
        }

        if(!stillValid()){
            kms();
        }

        if(shouldTryToEliminateMeself && canEliminateMeself()){
            tryImplode();
        }

    }

    public boolean isTicking(){
        return true;
    }

    public void onRenderLevelStage(RenderLevelStageEvent event){}

    public void onRenderGuiLayer(RenderGuiLayerEvent.Post event){}

    public void onRenderFrame(RenderFrameEvent.Post event){}

    protected void onUnprimedTick(){
        prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 0, -prepareAnimationSpeed);
        if(prepareAnimationProgress == 0 && prevPrepareAnimationProgress == 0){
            shouldTryToEliminateMeself = true;
        }
    }

    protected void onPrimedTick(){
        prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 1, prepareAnimationSpeed);
        shouldTryToEliminateMeself = false;
    }

    public boolean onRightClick(boolean isPress){
        if(isPress){
            isPrimed = true;
        } else {
            isPrimed = false;
        }

        return false;

    }

    public boolean onLeftClick(boolean isPress){
        if(isPress && canUse()){
            isHoldingLMB = true;
            onUse();
            return true;
        } else {
            isHoldingLMB = false;
        }
        return shouldConsumeLMB();
    }

    public boolean shouldConsumeLMB(){
        return false;
    }

    public void onUse(){
    }

    public void onStart(){
        isPrimed = true;
        
    }

    public void tryImplode(){
        if(canEliminateMeself()) kms();
    }

    public void onDeath(){

    }

    protected boolean canEliminateMeself(){
        return true;
    }

    protected void onUseTick(){

    }

    protected void onUseEnd(){

    }

    private void kms(){
        onDeath();
        UsableItemsManager.explodeCurrentHandler();
    }

    protected boolean areBothItemsHandled(){
        return false;
    }

    public void onRenderHand(RenderHandEvent event){
        if(isRenderingArms) return;

        if(areBothItemsHandled()){
            if(!stillValid()){
                event.setCanceled(true);
                tryImplode();
                return;
            }

            event.setCanceled(true);
            isRenderingArms = true;

            float interpolatedPrepareAnimationProgress = RenderUtil.lerpClient(prevPrepareAnimationProgress, prepareAnimationProgress);

            try{
                renderHands(
                        event.getItemStack(),
                        event.getPoseStack(),
                        event.getMultiBufferSource(),
                        event.getPackedLight(),
                        event.getEquipProgress(),
                        event.getSwingProgress(),
                        interpolatedPrepareAnimationProgress,
                        event.getHand()
                );

            } finally {
                isRenderingArms = false;
            }

            return;
        }

        if(event.getHand() != InteractionHand.MAIN_HAND){
            if(!shouldRenderOffhand()){
                event.setCanceled(true);
            }
            return;
        }

        if(!stillValid()){
            event.setCanceled(true);
            tryImplode();
            return;
        }

        event.setCanceled(true);
        isRenderingArms = true;

        float interpolatedPrepareAnimationProgress = RenderUtil.lerpClient(prevPrepareAnimationProgress, prepareAnimationProgress);

        if(interpolatedPrepareAnimationProgress <= preAnimationFraction){
            try{
                renderPreAnimationItem(
                        event.getItemStack(),
                        event.getPoseStack(),
                        event.getMultiBufferSource(),
                        event.getPackedLight(),
                        event.getEquipProgress(),
                        event.getSwingProgress(),
                        interpolatedPrepareAnimationProgress / preAnimationFraction
                );
            } finally {
                isRenderingArms = false;
            }
        } else {
            try{

                if(shouldApplyPreAnimationTransformsToAnimation()){
                    PoseStack poseStack = event.getPoseStack();
                    poseStack.pushPose();

                    RenderUtil.applyItemArmAttackTransform(poseStack, HumanoidArm.RIGHT, event.getSwingProgress());
                    RenderUtil.applyItemArmTransform(poseStack, HumanoidArm.RIGHT, event.getEquipProgress());

                    applyPreAnimationTransforms(poseStack, 1);
                }

                renderHands(
                        event.getItemStack(),
                        event.getPoseStack(),
                        event.getMultiBufferSource(),
                        event.getPackedLight(),
                        event.getEquipProgress(),
                        event.getSwingProgress(),
                        (interpolatedPrepareAnimationProgress - preAnimationFraction) / (1 - preAnimationFraction),
                        InteractionHand.MAIN_HAND
                );

                if(shouldApplyPreAnimationTransformsToAnimation()){
                    PoseStack poseStack = event.getPoseStack();
                    poseStack.popPose();
                }
            } finally {
                isRenderingArms = false;
            }
        }



    }

    protected boolean shouldApplyPreAnimationTransformsToAnimation(){
        return false;
    }

    protected void renderPreAnimationItem(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            float equipProgress,
            float swingProgress,
            float preAnimationLocalProgress
    ){
        poseStack.pushPose();


        RenderUtil.applyItemArmAttackTransform(poseStack, HumanoidArm.RIGHT, swingProgress);
        RenderUtil.applyItemArmTransform(poseStack, HumanoidArm.RIGHT, equipProgress);

        applyPreAnimationTransforms(poseStack, preAnimationLocalProgress);

        Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(
                Minecraft.getInstance().player,
                stack,
                ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                false,
                poseStack,
                multiBufferSource,
                packedLight
        );

        poseStack.popPose();

    }

    protected void applyPreAnimationTransforms(PoseStack poseStack, float preAnimationLocalProgress){

        //preAnimationLocalProgress = RenderUtil.EasingFunctions.easeInOutExpo(preAnimationLocalProgress);


        poseStack.translate(0, -0.4*preAnimationLocalProgress, 0.17*preAnimationLocalProgress);

        poseStack.mulPose(Axis.XP.rotationDegrees(-40 * preAnimationLocalProgress));

    }

    protected abstract boolean stillValid();
    
    protected abstract boolean canUse();

    protected abstract void renderHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            float equipProgress,
            float swingProgress,
            float prepareAnimationLocalProgress,
            InteractionHand interactionHand
    );

}
