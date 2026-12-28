package dev.saeta.milf.blocks.tanning_rack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.AbstractWorldInteractionScreen;
import dev.saeta.milf.client.blocks.world_interaction.AbstractWorldInteractionScreenController;
import dev.saeta.milf.client.rendering.AlphaMultiBufferSource;
import dev.saeta.milf.networking.payloads.TanningRackHandleSegmentPayload;
import dev.saeta.milf.networking.payloads.WorldInteractionBlockRefillPayload;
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

public class TanningRackScreen extends AbstractWorldInteractionScreen<TanningRackScreenHandler> {

    private final static ResourceLocation GUI_TEXTURE_RAW_HIDE = MILostFavor.locate("textures/gui/tanning_rack_gui_raw_hide.png");
    private final static ResourceLocation GUI_TEXTURE_RAW_HIDE_SELECT = MILostFavor.locate("textures/gui/tanning_rack_gui_raw_hide_select.png");
    private final static ResourceLocation GUI_TEXTURE_LEATHER = MILostFavor.locate("textures/gui/tanning_rack_gui_leather.png");

    protected boolean isHolding = false;
    private int prevRefillStackTicks = 0;
    private int refillStackTicks = 0;
    private final static int MAX_REFILL_STACK_TICKS = 20;


    private final TanningRackScreenController controller = new TanningRackScreenController(this);

    public TanningRackScreen(TanningRackScreenHandler menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = 0;
        this.topPos = 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && !controller.shouldTryRefill) {
            isHolding = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            isHolding = false;
            if (menu.getBlockEntity().isEmpty() && !controller.shouldTryRefill) {

                controller.useTicks = controller.maxUseTicks;

                controller.shouldTryRefill = true;
                controller.shouldRenderOffhandItem = true;
                controller.shouldRenderLeftHand = true;
                controller.itemPrepareAnimationProgress = 0;
                controller.prevItemPrepareAnimationProgress = 0;


                if (Minecraft.getInstance().player != null && !Minecraft.getInstance().player.getOffhandItem().isEmpty()) {
                    refillStackTicks = MAX_REFILL_STACK_TICKS;
                    prevRefillStackTicks = MAX_REFILL_STACK_TICKS;
                }
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public Vec3 getCameraTargetPos() {
        BlockPos blockPos = getMenu().getBlockEntity().getBlockPos();
        return blockPos.getCenter();
    }

    @Override
    public AbstractWorldInteractionScreenController<?> getWorldInteractionScreenController() {
        return controller;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderHide(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        prevRefillStackTicks = refillStackTicks;
        if (refillStackTicks > 0) {
            refillStackTicks--;
        }
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (isHolding && !menu.getBlockEntity().isEmpty() && minecraft != null) {

                    double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
                    double mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();

                    Vec3 screenPos = RenderUtil.projectPosToScreen(menu.getBlockEntity().getBlockPos().getCenter());
                    if (screenPos == null) return;
                    boolean isMouseOver = RenderUtil.isMouseOverGlobal(screenPos.x - 32 + i * 18, screenPos.y - 32 + j * 18, 18, 18, (int) mouseX, (int) mouseY);
                    if (isMouseOver) {
                        int index = i + j * 3;
                        int progress = menu.getBlockEntity().getSegmentProgress(index);
                        if (progress != 7) {
                            PacketDistributor.sendToServer(new TanningRackHandleSegmentPayload(menu.getBlockEntity().getBlockPos(), index));
                            controller.currentSegmentProgress = menu.getBlockEntity().getSegmentProgress(index) / 7f;
                        }
                    }
                }
            }
        }

    }

    private void renderHide(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Vec3 screenPos = RenderUtil.projectPosToScreen(menu.getBlockEntity().getBlockPos().getCenter());

        if (screenPos == null) return;

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(screenPos.x - 32, screenPos.y - 32, screenPos.z);

        if (!menu.getBlockEntity().getItem(0).isEmpty()) {

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {

                    poseStack.pushPose();


                    ResourceLocation texture = GUI_TEXTURE_RAW_HIDE;
                    boolean isMouseOver = RenderUtil.isMouseOverGlobal(screenPos.x - 32 + i * 18, screenPos.y - 32 + j * 18, 18, 18, mouseX, mouseY);

                    if (isMouseOver) {
                        texture = GUI_TEXTURE_RAW_HIDE_SELECT;

                    }


                    guiGraphics.blit(texture, i * 18, j * 18, 18, 18, 5 + i * 18, 5 + j * 18, 18, 18, 64, 64);

                    float segmentProgress = menu.getBlockEntity().getSegmentProgress(i + j * 3) / 7f;


                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    guiGraphics.setColor(1, 1, 1, segmentProgress);

                    poseStack.translate(0, 0, 10);

                    guiGraphics.blit(GUI_TEXTURE_LEATHER, i * 18, j * 18, 18, 18, 5 + i * 18, 5 + j * 18, 18, 18, 64, 64);

                    guiGraphics.setColor(1, 1, 1, 1);
                    RenderSystem.disableBlend();

                    poseStack.popPose();
                }
            }
        }

        ItemStack offhandItem = Minecraft.getInstance().player.getOffhandItem();
        ItemStack stackToRender = offhandItem.isEmpty() ? menu.getBlockEntity().getItem(0) : offhandItem;


        if (refillStackTicks > 0 && !stackToRender.isEmpty()) {

            float refillProgress = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),
                    (float) prevRefillStackTicks / MAX_REFILL_STACK_TICKS, (float) refillStackTicks / MAX_REFILL_STACK_TICKS);

            float easedRefillProgress = RenderUtil.EasingFunctions.easeInOutExpo(refillProgress);

            float refillProgress010 = RenderUtil.mapProgressTo010(refillProgress);

            poseStack.translate(32 - 5, easedRefillProgress * 30, 0);

            guiGraphics.setColor(1f, 1f, 1f, easedRefillProgress);

            guiGraphics.renderItemDecorations(Minecraft.getInstance().font, offhandItem, -8, 23);

            guiGraphics.setColor(1f, 1f, 1f, 1f);

            float finalRefillProgress = Mth.clamp(refillProgress010, 0f, 1);


            RenderUtil.renderGuiStack(
                    guiGraphics,
                    stackToRender,
                    poseStack,
                    renderType -> new AlphaMultiBufferSource(guiGraphics.bufferSource(), finalRefillProgress).getBuffer(renderType)
            );
        }

        poseStack.popPose();
    }


    public class TanningRackScreenController extends AbstractWorldInteractionScreenController<TanningRackScreen> {

        public float currentSegmentProgress = 0;
        public float prevSegmentProgress = 0;

        protected TanningRackScreenController(TanningRackScreen screen) {
            super(screen);
        }

        @Override
        public void onClientTick() {
            prevSegmentProgress = currentSegmentProgress;
            prevUseTicks = useTicks;
            prevPrepareAnimationProgress = prepareAnimationProgress;
            prevToolPrepareAnimationProgress = toolPrepareAnimationProgress;
            prevItemPrepareAnimationProgress = itemPrepareAnimationProgress;

            if (shouldTryRefill) {
                itemPrepareAnimationProgress = Mth.approach(itemPrepareAnimationProgress, 1, 0.18f);
            } else {
                itemPrepareAnimationProgress = Mth.approach(itemPrepareAnimationProgress, 0, -0.09f);
                if (itemPrepareAnimationProgress == 0) {
                    shouldRenderLeftHand = false;
                }
            }

            if (useTicks != 0) {
                useTicks--;
            }

            if (Minecraft.getInstance().screen == screen) {
                prepareAnimationProgress = Mth.approach(prepareAnimationProgress, 1, 0.18f);
                if (shouldTryRefill && useTicks == 0) {
                    shouldRenderOffhandItem = false;
                    shouldTryRefill = false;
                    PacketDistributor.sendToServer(new WorldInteractionBlockRefillPayload(screen.getMenu().getBlockEntity().getBlockPos()));
                }
            } else {
                prepareAnimationProgress = 0;
                isPrimed = false;
            }

            if (isPrimed) {
                toolPrepareAnimationProgress = Mth.approach(toolPrepareAnimationProgress, 1, 0.13f);

            } else {
                toolPrepareAnimationProgress = Mth.approach(toolPrepareAnimationProgress, 0, -0.09f);

            }
            if (isHolding && useTicks < maxUseTicks) {
                useTicks += 3;
                if (useTicks > maxUseTicks) {
                    useTicks = maxUseTicks;
                }
            }
        }

        @Override
        protected void onUse() {

        }

        @Override
        protected boolean canUse() {
            return true;
        }

        @Override
        protected void applyRightHandTransforms(PoseStack poseStack, float easedPrepareAnimationProgress, float easedUseProgress, float normX, float normY) {
            float segmentProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevSegmentProgress, currentSegmentProgress);

            segmentProgress = RenderUtil.EasingFunctions.easeInExpo(segmentProgress);
            segmentProgress = RenderUtil.mapProgressTo010(segmentProgress);

            poseStack.translate(-0.23, segmentProgress * 0.09, 0);

            if (easedUseProgress >= 0.5) {
                poseStack.translate(0, (easedUseProgress - 0.5) * 2 * 0.13, (easedUseProgress - 0.5) * 2 * 0.09);
                poseStack.mulPose(Axis.XP.rotationDegrees((float) (22 * (easedUseProgress - 0.5) * 2)));
            }

            poseStack.translate(
                    Mth.clamp(-normX, -0.1, 0.4) * easedUseProgress * 0.7,
                    Mth.clamp(-normY + 0.3, -0.66, 0.66) * easedUseProgress / 5,
                    Mth.clamp(-normY, -0.26, 0.36) * easedUseProgress / 8
            );

            poseStack.mulPose(Axis.YP.rotationDegrees(-55 * easedUseProgress));

            poseStack.mulPose(Axis.ZP.rotationDegrees(-8 * easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.ZP.rotationDegrees(9 * normX));
            poseStack.mulPose(Axis.YP.rotationDegrees(30 * normX));

            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (43 * Mth.clamp(-normY * 2.2, -0.3, 0.3))));
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (13 * Mth.clamp(-normY, -0.2, 0.2))));


            if (easedUseProgress > 0.6) {
                poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress - 0.5) * 2)));
            }

            poseStack.mulPose(Axis.YP.rotationDegrees(-12 * easedUseProgress));

        }
    }
}
