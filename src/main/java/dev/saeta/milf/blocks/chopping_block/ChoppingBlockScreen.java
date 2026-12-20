package dev.saeta.milf.blocks.chopping_block;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.AbstractWorldInteractionScreen;
import dev.saeta.milf.client.blocks.world_interaction.AbstractWorldInteractionScreenController;
import dev.saeta.milf.client.render_stuff.AlphaMultiBufferSource;
import dev.saeta.milf.networking.payloads.ChoppingBlockHitPayload;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class ChoppingBlockScreen extends AbstractWorldInteractionScreen<ChoppingBlockScreenHandler> {

    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/chopping_block_gui.png");
    public final static int MAX_USE_TICKS = 10;

    private float barProgress = 0;
    private float prevBarProgress = 0;

    private int barFreezeTicks = 0;
    private final static int MAX_BAR_FREEZE_TICKS = MAX_USE_TICKS + 4;

    private int prevRefillStackTicks = 0;
    private int refillStackTicks = 0;
    private final static int MAX_REFILL_STACK_TICKS = MAX_USE_TICKS * 2;

    private float prevCurrentRecipeProgress = 0;
    private float currentRecipeProgress = 0;

    private float hitRecipeProgress = 0;
    private float targerRecipeProgress = 0;

    private float frozenBarProgress = 0;

    private boolean shouldResetProgress = false;

    private final ChoppingBlockScreenController controller = new ChoppingBlockScreenController(this);

    public ChoppingBlockScreen(ChoppingBlockScreenHandler menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    public Vec3 getCameraTargetPos() {
        BlockPos blockPos = getMenu().getBlockEntity().getBlockPos();
        return blockPos.getCenter().add(0,0.5,0);
    }

    @Override
    public AbstractWorldInteractionScreenController<?> getWorldInteractionScreenController() {
        return controller;
    }

    @Override
    protected void init() {
        super.init();
        currentRecipeProgress = menu.getBlockEntity().getRecipeProgress();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        prevBarProgress = barProgress;
        prevCurrentRecipeProgress = currentRecipeProgress;
        prevRefillStackTicks = refillStackTicks;
        if(barFreezeTicks > 0){
            barFreezeTicks--;

            float recipeProgressIncreaseProgress = (float) barFreezeTicks /MAX_BAR_FREEZE_TICKS;
            recipeProgressIncreaseProgress = RenderUtil.EasingFunctions.easeInExpo(recipeProgressIncreaseProgress);

            currentRecipeProgress = Mth.lerp(1 - recipeProgressIncreaseProgress, hitRecipeProgress, targerRecipeProgress);

        } else {
            barProgress = Mth.approach(barProgress, 1, 0.012f * menu.getBlockEntity().getSpeedMultiplier());
            if(barProgress == 1){
                barProgress = 0;
                prevBarProgress = 0;
            }
        }

        if(refillStackTicks > 0){
            refillStackTicks--;
        }



        if(shouldResetProgress && barFreezeTicks ==0){
            targerRecipeProgress = Mth.approach(targerRecipeProgress, 0,  -0.05f- (targerRecipeProgress/2.5f) * targerRecipeProgress/2.5f);

            currentRecipeProgress = targerRecipeProgress;
            hitRecipeProgress = targerRecipeProgress;
            if(currentRecipeProgress== 0)shouldResetProgress = false;

        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderLogSlot(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void renderLogSlot(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Vec3 screenPos = RenderUtil.projectPosToScreen(menu.getBlockEntity().getBlockPos().getCenter());

        if(screenPos == null) return;

        PoseStack poseStack = guiGraphics.pose();

        poseStack.pushPose();

        poseStack.translate(screenPos.x, screenPos.y, screenPos.z);

        guiGraphics.blit(GUI_TEXTURE, -84,20,168,22,0,0, 168, 22, 192, 32);

        ItemStack toChopStack = menu.getBlockEntity().getItem(0);



        if(refillStackTicks > 0){

            poseStack.pushPose();

            float refillProgress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                    (float) prevRefillStackTicks / MAX_REFILL_STACK_TICKS, (float) refillStackTicks / MAX_REFILL_STACK_TICKS);

            float easedRefillProgress = RenderUtil.EasingFunctions.easeInOutExpo(refillProgress);

            ItemStack offhandItem = Minecraft.getInstance().player.getOffhandItem();

            //guiGraphics.renderFakeItem(Minecraft.getInstance().player.getOffhandItem(), -8, 23 + 30);

            poseStack.translate(0, easedRefillProgress * 25, 0);

            guiGraphics.setColor(1f,1f,1f, easedRefillProgress);

            guiGraphics.renderItemDecorations(Minecraft.getInstance().font, offhandItem, -8, 23);

            guiGraphics.setColor(1f,1f,1f, 1f);


            float finalRefillProgress = Mth.clamp(1-refillProgress, 0.35f, 1) ;

            ItemStack stackToRender = offhandItem.isEmpty() ? toChopStack : offhandItem;

            RenderUtil.renderGuiStack(
                    guiGraphics,
                    stackToRender,
                    poseStack,
                    renderType -> new AlphaMultiBufferSource(guiGraphics.bufferSource(), finalRefillProgress).getBuffer(renderType)
            );

            poseStack.popPose();

        } else {
            if(!toChopStack.isEmpty()){

                RenderUtil.renderGuiStack(
                        guiGraphics,
                        toChopStack,
                        poseStack,
                        guiGraphics.bufferSource()
                );
            }
        }

        float recipeProgress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), prevCurrentRecipeProgress, currentRecipeProgress);
        int filledWidth = (int) (168 / 2 * recipeProgress);

        guiGraphics.blit(GUI_TEXTURE, -84,26,filledWidth,10,0,22, filledWidth, 10, 192, 32);
        guiGraphics.blit(GUI_TEXTURE, 168 / 2-filledWidth,26,filledWidth,10,168 - filledWidth,22, filledWidth, 10, 192, 32);


        float progress = (barFreezeTicks > 0) ? frozenBarProgress : getBarProgress();


        if(barFreezeTicks == 0){
            poseStack.translate(-2.5 + 80 * progress, 0, 160);

            guiGraphics.blit(GUI_TEXTURE, 0,15,5,32,180,0, 5, 32, 192, 32);
        } else {
            poseStack.translate(-3 + 80 * progress, 0, 160);

            guiGraphics.blit(GUI_TEXTURE, 0,15,7,32,170,0, 7, 32, 192, 32);
        }

        poseStack.popPose();
    }

    public float getHitAccuracy(){

        float progress = Math.abs(getBarProgress());

        return (float) Mth.clamp(1.45f - (progress * 4) / (progress + 1.2), 0.07f, 1f);
    }

    private float getBarProgress(){
        float progress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), prevBarProgress, barProgress);
        progress = RenderUtil.mapProgressTo010(progress);
        progress = RenderUtil.EasingFunctions.easeInOutSine(progress);
        progress = RenderUtil.expandProgressToNegativeValues(progress);
        return progress;
    }

    public void onToolHit(){
        frozenBarProgress = getBarProgress();

        if (shouldResetProgress) {
            shouldResetProgress = false;
            currentRecipeProgress = 0;
            prevCurrentRecipeProgress = 0;
        }

        hitRecipeProgress = currentRecipeProgress;

        float target= currentRecipeProgress + getHitAccuracy();
        if(target >= 1){
            targerRecipeProgress = 1;
            shouldResetProgress = true;
        } else {
            targerRecipeProgress = target;
        }
        barFreezeTicks = MAX_BAR_FREEZE_TICKS;

    }

    public void renderRefillStack(){
        ItemStack itemStack = menu.getBlockEntity().getItem(0);
        if(itemStack.isEmpty() || (itemStack.is(Minecraft.getInstance().player.getOffhandItem().getItem()) && menu.getBlockEntity().canNextHitCraft(getHitAccuracy()))){
            refillStackTicks = MAX_REFILL_STACK_TICKS;
        }
    }

    public class ChoppingBlockScreenController extends AbstractWorldInteractionScreenController<ChoppingBlockScreen> {

        protected ChoppingBlockScreenController(ChoppingBlockScreen screen) {
            super(screen);
            this.maxUseTicks = MAX_USE_TICKS;
        }


        @Override
        protected void onUse() {
            useTicks = maxUseTicks;

            if(getMenu().getBlockEntity().getCurrentRecipeId().isEmpty()) {
                return;
            }
            onToolHit();

            float hitAccuracy = getHitAccuracy();



            PacketDistributor.sendToServer(new ChoppingBlockHitPayload(getMenu().getBlockEntity().getBlockPos(), hitAccuracy));

            if(minecraft.player != null && !minecraft.player.getOffhandItem().isEmpty()) {
                renderRefillStack();
                shouldTryRefill = true;
                shouldRenderOffhandItem = true;
            }

            if(getMenu().getBlockEntity().canNextHitCraft(hitAccuracy)){
                shouldRenderLeftHand = true;
            } else {
                shouldRenderLeftHand = false;
            }
        }

        @Override
        protected boolean canUse() {
            return itemPrepareAnimationProgress < 0.5;
        }
    }

}
