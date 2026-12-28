package dev.saeta.milf.blocks.anvils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.AbstractWorldInteractionScreen;
import dev.saeta.milf.blocks.anvils.bronze_anvil.BronzeAnvilBlockEntity;
import dev.saeta.milf.blocks.anvils.stone_anvil.StoneAnvilBlockEntity;
import dev.saeta.milf.client.blocks.world_interaction.AbstractWorldInteractionScreenController;
import dev.saeta.milf.client.rendering.AlphaMultiBufferSource;
import dev.saeta.milf.networking.payloads.AnvilHitPayload;
import dev.saeta.milf.recipes.SingleRecipeInput;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.concurrent.ConcurrentLinkedQueue;

public class MILFAnvilScreen extends AbstractWorldInteractionScreen<MILFAnvilScreenHandler> {
    protected final ResourceLocation guiTexture;

    private float currentRecipeProgress;
    private float prevCurrentRecipeProgress;

    private float hitRecipeProgress = 0;
    private float targerRecipeProgress = 0;

    protected int refillDelayTicks = 0;

    private int prevRefillStackTicks = 0;
    private int refillStackTicks = 0;
    private final static int MAX_REFILL_STACK_TICKS = 20;

    private int ticks = 0;
    private float volume = 1;

    private boolean shouldResetProgress = false;

    private ItemStack refillItemStack;


    private final MILFAnvilScreenController controller = new MILFAnvilScreenController(this);

    private final ConcurrentLinkedQueue<HitMarker> HIT_MARKERS = new ConcurrentLinkedQueue<>();

    public MILFAnvilScreen(MILFAnvilScreenHandler menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        switch (menu.getBlockEntity()) {
            case StoneAnvilBlockEntity ignored -> {
                guiTexture = MILostFavor.locate("textures/gui/stone_anvil_screen_gui.png");
            }

            case BronzeAnvilBlockEntity ignored -> {
                guiTexture = MILostFavor.locate("textures/gui/bronze_anvil_screen_gui.png");
            }
            default -> throw new IllegalStateException("Uhmmm...");
        }
    }

    @Override
    public AbstractWorldInteractionScreenController<?> getWorldInteractionScreenController() {
        return controller;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderProgress(guiGraphics, mouseX, mouseY, partialTick);
        Vec3 screenPos = RenderUtil.projectPosToScreen(getCameraTargetPos());
        HIT_MARKERS.forEach(hitMarker -> hitMarker.render(guiGraphics, Minecraft.getInstance().getTimer(), screenPos));
    }

    @Override
    protected void init() {
        super.init();
        currentRecipeProgress = menu.getBlockEntity().getRecipeProgress();
    }

    @Override
    protected void containerTick() {
        super.containerTick();

        prevCurrentRecipeProgress = currentRecipeProgress;
        prevRefillStackTicks = refillStackTicks;

        if (refillStackTicks > 0) {
            refillStackTicks--;
        }

        if (refillDelayTicks > 0) {
            refillDelayTicks--;
        }

        ticks++;

        float hitMultiplier = menu.getBlockEntity().getHitMultiplier();

        HIT_MARKERS.removeIf(HitMarker::tick);

        if (ticks % 5 == 0) {

            volume = Mth.approach(volume, 1f, 0.1f);
        }

        if (ticks % (20 - (int) hitMultiplier) == 0) {
            ticks = 0;

            if (checkForValidRecipes()) {
                HIT_MARKERS.add(new HitMarker((float) Math.pow(0.45f + hitMultiplier * 0.22f, 1.72)));
            }

        }

        if (controller.useTicks != 0) {
            float recipeProgressIncreaseProgress = (float) controller.useTicks / controller.maxUseTicks;
            recipeProgressIncreaseProgress = RenderUtil.EasingFunctions.easeInExpo(recipeProgressIncreaseProgress);
            currentRecipeProgress = Mth.lerp(1 - recipeProgressIncreaseProgress, hitRecipeProgress, targerRecipeProgress);
        }

        if (shouldResetProgress) {
            targerRecipeProgress = Mth.approach(targerRecipeProgress, 0, -0.05f - (targerRecipeProgress / 2.5f) * targerRecipeProgress / 2.5f);

            currentRecipeProgress = targerRecipeProgress;
            hitRecipeProgress = targerRecipeProgress;
            if (currentRecipeProgress == 0) {
                currentRecipeProgress = menu.getBlockEntity().getRecipeProgress();
                shouldResetProgress = false;
            }

        }
    }

    private boolean checkForValidRecipes() {
        return menu.getBlockEntity().getValidRecipe(new SingleRecipeInput(menu.getBlockEntity().getItem(0))).isPresent() || menu.getBlockEntity().getValidRecipe(new SingleRecipeInput(minecraft.player.getOffhandItem().copyWithCount(1))).isPresent();
    }


    private void renderProgress(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

        Vec3 screenPos = RenderUtil.projectPosToScreen(getCameraTargetPos());
        if (screenPos == null) {
            return;
        }
        PoseStack poseStack = guiGraphics.pose();

        poseStack.pushPose();

        poseStack.translate(screenPos.x, screenPos.y, screenPos.z);

        guiGraphics.blit(guiTexture, -64, 22, 128, 23, 0, 0, 128, 23, 128, 32);

        float recipeProgress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), prevCurrentRecipeProgress, currentRecipeProgress);

        int progressOffset = (int) (84 * recipeProgress);

        guiGraphics.blit(guiTexture, -64, 30, progressOffset, 10, 0, 22, progressOffset, 10, 128, 32);


        ItemStack stack = menu.getBlockEntity().getItem(0);


        poseStack.translate(49, 3, 0);

        if (refillStackTicks > 0) {

            poseStack.pushPose();

            float refillProgress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                    (float) prevRefillStackTicks / MAX_REFILL_STACK_TICKS, (float) refillStackTicks / MAX_REFILL_STACK_TICKS);

            float easedRefillProgress = RenderUtil.EasingFunctions.easeInOutExpo(refillProgress);

            ItemStack offhandItem = Minecraft.getInstance().player.getOffhandItem();


            poseStack.translate(0, easedRefillProgress * 25, 0);

            guiGraphics.setColor(1f, 1f, 1f, easedRefillProgress);

            guiGraphics.renderItemDecorations(Minecraft.getInstance().font, offhandItem, -8, 23);

            guiGraphics.setColor(1f, 1f, 1f, 1f);


            float finalRefillProgress = Mth.clamp(1 - refillProgress, 0.35f, 1);

            ItemStack stackToRender = offhandItem.isEmpty() ? stack : offhandItem;

            RenderUtil.renderGuiStack(
                    guiGraphics,
                    stackToRender,
                    poseStack,
                    renderType -> new AlphaMultiBufferSource(guiGraphics.bufferSource(), finalRefillProgress).getBuffer(renderType)
            );


            poseStack.popPose();

            if (refillItemStack != null && !refillItemStack.isEmpty()) {
                RenderUtil.renderGuiStack(
                        guiGraphics,
                        refillItemStack,
                        poseStack,
                        guiGraphics.bufferSource()
                );

                guiGraphics.renderItemDecorations(Minecraft.getInstance().font, stack, -8, 23);
            }

        } else {

            if (!stack.isEmpty()) {

                refillItemStack = stack;

                RenderUtil.renderGuiStack(
                        guiGraphics,
                        stack,
                        poseStack,
                        guiGraphics.bufferSource()
                );

                guiGraphics.renderItemDecorations(Minecraft.getInstance().font, stack, -8, 23);

            }
        }


        poseStack.popPose();

    }


    private class HitMarker {

        private final float speed;
        private float progress = 0;
        private float prevProgress = 0;

        public HitMarker(float speed) {
            this.speed = speed;

        }

        public boolean tick() {
            move(0.05f);
            if (progress >= 1) {
                if (menu.getBlockEntity().getValidRecipe(new SingleRecipeInput(menu.getBlockEntity().getItem(0))).isPresent()) {
                    PacketDistributor.sendToServer(new AnvilHitPayload(menu.getBlockEntity().getBlockPos(), -1, 0));
                }
                return true;
            }
            return false;
        }

        public float getHitAccuracy() {
            float easedProgress = getEasedProgress(Minecraft.getInstance().getTimer());
            return (float) Math.clamp(easedProgress * 1.2, 0, 1);
        }

        public void move(float percentage) {
            prevProgress = progress;
            progress += speed * percentage;
        }

        private float getEasedProgress(DeltaTracker deltaTracker) {
            float interpolatedProgress = Mth.lerp(deltaTracker.getGameTimeDeltaPartialTick(true), prevProgress, progress);

            return RenderUtil.EasingFunctions.easeInOutQuad(interpolatedProgress);
        }

        private Vec3 getRelativePos(DeltaTracker deltaTracker, Vec3 screenPos) {

            float easedProgress = getEasedProgress(deltaTracker);

            return new Vec3(screenPos.x + 100 * easedProgress, screenPos.y, screenPos.z);
        }

        private float getScale(DeltaTracker deltaTracker) {
            float easedProgress = getEasedProgress(deltaTracker);

            if (easedProgress < 0.1) {
                float t = Mth.clamp(easedProgress / 0.1f, 0, 1);
                return RenderUtil.EasingFunctions.easeInOutSine(t);
            }

            if (easedProgress > 0.9) {
                float t = Mth.clamp((easedProgress - 0.9f) / 0.1f, 0, 1);
                return 1 - RenderUtil.EasingFunctions.easeInOutSine(t);
            }

            return 1;

        }

        public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Vec3 screenPos) {

            PoseStack poseStack = guiGraphics.pose();

            poseStack.pushPose();

            Vec3 relativePos = getRelativePos(deltaTracker, screenPos);
            float scale = getScale(deltaTracker);

            poseStack.translate(relativePos.x - 60, relativePos.y + 32, relativePos.z);

            float easedProgress = getEasedProgress(deltaTracker);
            float highlightAlpha = (float) Mth.clamp((easedProgress - 1 / 1.3) / (1 - 1 / 1.3), 0, 1);
            highlightAlpha = RenderUtil.mapProgressTo010(highlightAlpha);


            poseStack.translate(2, 2, 0);
            poseStack.scale(scale, scale, 1);


            guiGraphics.blit(guiTexture, -2, -2, 4, 4, 85, 24, 4, 4, 128, 32);

            if (highlightAlpha > 0) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(1, 1, 1, highlightAlpha);

                guiGraphics.blit(guiTexture, -3, -3, 6, 6, 90, 24, 6, 6, 128, 32);

                RenderSystem.setShaderColor(1, 1, 1, 1);
                RenderSystem.disableBlend();
            }


            poseStack.popPose();

        }
    }

    public class MILFAnvilScreenController extends AbstractWorldInteractionScreenController<MILFAnvilScreen> {

        protected MILFAnvilScreenController(MILFAnvilScreen screen) {
            super(screen);
        }

        @Override
        protected void onUse() {
            useTicks = maxUseTicks;

            if (getMenu().getBlockEntity().getCurrentRecipeId().isEmpty()) {
                return;
            }

            HitMarker lastHit = HIT_MARKERS.poll();

            float accuracy = (lastHit != null) ? lastHit.getHitAccuracy() : 0;

            if (shouldResetProgress) {
                shouldResetProgress = false;
                currentRecipeProgress = 0;
                prevCurrentRecipeProgress = 0;
            }

            hitRecipeProgress = currentRecipeProgress;

            float target = currentRecipeProgress + menu.getBlockEntity().getHitProgress(accuracy);
            if (target >= 1) {
                targerRecipeProgress = 1;
                shouldResetProgress = true;
            } else {
                targerRecipeProgress = target;
            }

            volume = Mth.approach(volume, 0.1f, -0.1f);

            if (getMenu().getBlockEntity().canNextHitCraft(accuracy) && !minecraft.player.getOffhandItem().isEmpty()) {
                refillStackTicks = MAX_REFILL_STACK_TICKS;
                shouldRenderLeftHand = true;
                shouldTryRefill = true;
                shouldRenderOffhandItem = true;
                refillItemStack = ItemStack.EMPTY;

            } else {
                shouldRenderLeftHand = false;
            }

            PacketDistributor.sendToServer(new AnvilHitPayload(menu.getBlockEntity().getBlockPos(), accuracy, volume));


        }

        @Override
        public boolean canRefill() {
            return useTicks == 0;
        }

        @Override
        public boolean shouldIncreasePrepareAnimProgress() {
            return super.shouldIncreasePrepareAnimProgress();
        }

        @Override
        public boolean shouldDecreasePrepareAnimProgress() {
            return super.shouldDecreasePrepareAnimProgress();
        }

        @Override
        public void onOffhandAnimationEnd() {
            ItemStack itemStack = menu.getBlockEntity().getItem(0);
            if (!itemStack.isEmpty() && itemStack.getCount() < menu.getBlockEntity().getMaxStackSize() && !Minecraft.getInstance().player.getOffhandItem().isEmpty()) {
                refillStackTicks = MAX_REFILL_STACK_TICKS;
                shouldRenderLeftHand = true;
                shouldTryRefill = true;
                shouldRenderOffhandItem = true;
                refillDelayTicks = 12;
                useTicks = 10;
                HIT_MARKERS.clear();
            }

        }

        @Override
        public void onRefill() {
            super.onRefill();
            if (!checkForValidRecipes()) HIT_MARKERS.clear();
        }

        @Override
        protected boolean canUse() {
            return checkForValidRecipes();
        }

        @Override
        public float getItemPrepareAnimationIncreaseSpeed() {
            return refillDelayTicks == 0 ? 0.18f : 0.4f;
        }

        @Override
        public float getItemPrepareAnimationDecreaseSpeed() {
            return refillDelayTicks == 0 ? -0.09f : -0.3f;
        }

        @Override
        protected void applyRightHandTransforms(PoseStack poseStack, float easedPrepareAnimationProgress, float easedUseProgress, float normX, float normY) {


            if (easedUseProgress >= 0.5 && refillDelayTicks == 0) {
                poseStack.translate(0, (easedUseProgress - 0.5) * 2 * 0.13, (easedUseProgress - 0.5) * 2 * 0.09);
                poseStack.mulPose(Axis.XP.rotationDegrees((float) (15 * (easedUseProgress - 0.5) * 2)));
            }

            poseStack.mulPose(Axis.ZP.rotationDegrees(-8 * easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.ZP.rotationDegrees(9 * normX));
            poseStack.mulPose(Axis.YP.rotationDegrees(3 * normX));

            poseStack.mulPose(Axis.XP.rotationDegrees(5 * normY));


            if (refillDelayTicks == 0) {

                if (easedUseProgress > 0.6) {
                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress - 0.5) * 2)));
                }

                poseStack.mulPose(Axis.YP.rotationDegrees(-12 * easedUseProgress));

                poseStack.translate(-normX * easedUseProgress * 0.7, -normY * normY * normY * easedUseProgress / 2, 0);

            }

        }
    }
}
