package dev.saeta.milf.client.items.chisel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.client.AbstractUsableItemHandler;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.shapeable_blocks.AbstractShapeableBlock;
import dev.saeta.milf.blocks.shapeable_blocks.chisel.ChiseledBlockEntity;
import dev.saeta.handbaglib.client.rendering.GenericNumberTextWidget;
import dev.saeta.milf.data.Color;
import dev.saeta.milf.networking.data.ShapingType;
import dev.saeta.milf.networking.payloads.ShapeableHitPayload;
import dev.saeta.milf.networking.payloads.ShapingStartPayload;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

import static dev.saeta.handbaglib.util.RenderUtil.applyItemArmAttackTransform;
import static dev.saeta.handbaglib.util.RenderUtil.applyItemArmTransform;

public class ChiselUseHandler extends AbstractUsableItemHandler {

    private final static Color TEXT_COLOR = Color.fromRgb(0xa5a5a5);
    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/chisel_gui.png");
    private final static ResourceLocation QM_TEXTURE = MILostFavor.locate("textures/gui/shaping_output_qm.png");


    private final GenericNumberTextWidget hitsWidget = new GenericNumberTextWidget(TEXT_COLOR.getWithAlpha()).centered();


    public ChiselUseHandler() {
        super(20);
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null &&
                Minecraft.getInstance().player.getMainHandItem().is(MILFItemTags.CHISELS) &&
                Minecraft.getInstance().player.getOffhandItem().is(MILFItemTags.HAMMERS);
    }

    @Override
    protected boolean canUse() {
        return isPrimed && useTicks <= maxUseTicks / 4;
    }

    @Override
    public void onUse() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) return;

        HitResult hitResult = minecraft.hitResult;

        if (hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS) {

            useTicks = maxUseTicks;
            Level level = minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();


            if (level.getBlockEntity(pos) instanceof ChiseledBlockEntity chiseledBlockEntity) {
                PacketDistributor.sendToServer(new ShapeableHitPayload(pos, blockHitResult.getDirection()));
            } else {
                PacketDistributor.sendToServer(new ShapingStartPayload(pos, blockHitResult.getDirection(), ShapingType.CHISEL));
            }

        }
    }

    @Override
    protected boolean areBothItemsHandled() {
        return true;
    }

    @Override
    public void onRenderGuiLayer(RenderGuiLayerEvent.Post event) {
        if (event.getName() != VanillaGuiLayers.CAMERA_OVERLAYS) return;
        if (!isPrimed) return;
        BlockPos pos = getChiseledBlockPos();
        if (pos != null) {

            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(pos));

            if (screenPos == null) return;

            BlockEntity blockEntity = Minecraft.getInstance().level.getBlockEntity(pos);

            if (blockEntity instanceof ChiseledBlockEntity chiseledBlockEntity) {
                BlockState currentOutputBlockState = chiseledBlockEntity.getCurrentOutputBlock().defaultBlockState();
                BlockState blockState = Minecraft.getInstance().level.getBlockState(pos);

                renderOutput(event.getGuiGraphics(), event.getPartialTick(), screenPos, currentOutputBlockState, blockState);
            }


        }
    }

    private BlockPos getChiseledBlockPos() {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null) return null;

        HitResult hitResult = minecraft.hitResult;

        if (hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS) {
            Level level = minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(pos);

            if (blockState.is(MILFBlocks.CHISELED_BLOCK)) {
                if (level.getBlockEntity(pos) instanceof ChiseledBlockEntity chiseledBlockEntity) {
                    return pos;
                }
            }
        }

        return null;
    }

    private void renderOutput(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Vec3 screenPos, BlockState stateToRender, BlockState state) {

        float r = TEXT_COLOR.rFloat();
        float g = TEXT_COLOR.gFloat();
        float b = TEXT_COLOR.bFloat();
        float a = TEXT_COLOR.aFloat();


        Font font = Minecraft.getInstance().font;
        PoseStack poseStack = guiGraphics.pose();

        poseStack.pushPose();
        poseStack.translate(screenPos.x, screenPos.y, screenPos.z);

        guiGraphics.blit(GUI_TEXTURE, 0, -64, 64, 64, 0, 0, 64, 64, 64, 64);

        guiGraphics.setColor(r, g, b, a);

        poseStack.pushPose();

        poseStack.translate(32.5, font.lineHeight - 64 - 1, 0);

        hitsWidget.render(0, 0, guiGraphics, 0, state.getValue(AbstractShapeableBlock.TOP_LAYERS_CHIPPED));

        poseStack.translate(0, 43, 0);

        hitsWidget.render(0, 0, guiGraphics, 0, state.getValue(AbstractShapeableBlock.SIDE_LAYERS_CHIPPED));


        guiGraphics.setColor(1, 1, 1, 1);

        poseStack.popPose();


        if (!stateToRender.isAir() && !Minecraft.getInstance().player.isShiftKeyDown()) {
            poseStack.translate(32, -32, 0);
            poseStack.scale(2, 2, 1);
            guiGraphics.renderFakeItem(new ItemStack(stateToRender.getBlock()), -8, -8);
        } else {
            guiGraphics.setColor(r, g, b, a);

            guiGraphics.blit(QM_TEXTURE, 0, -64, 64, 64, 0, 0, 64, 64, 64, 64);

            guiGraphics.setColor(1, 1, 1, 1);
        }


        poseStack.popPose();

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

        float prevHammerProgress = (float) prevUseTicks / maxUseTicks;
        float hammerProgress = (float) useTicks / maxUseTicks;
        hammerProgress = RenderUtil.lerpClient(prevHammerProgress, hammerProgress);
        hammerProgress = RenderUtil.EasingFunctions.easeInBack(hammerProgress);

        poseStack.pushPose();

        ItemDisplayContext context;
        if (stack.is(MILFItemTags.CHISELS)) {

            context = ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;

            applyItemArmAttackTransform(poseStack, HumanoidArm.RIGHT, swingProgress);
            applyItemArmTransform(poseStack, HumanoidArm.RIGHT, equipProgress);

            poseStack.translate(0, easedPrepareAnimationProgress * 0.22, easedPrepareAnimationProgress * -0.3 + -0.05 * hammerProgress);

            poseStack.mulPose(Axis.XN.rotationDegrees(easedPrepareAnimationProgress * 35));
            poseStack.mulPose(Axis.ZN.rotationDegrees(easedPrepareAnimationProgress * 15));
            poseStack.mulPose(Axis.XN.rotationDegrees(easedPrepareAnimationProgress * 75));

        } else {

            context = ItemDisplayContext.FIRST_PERSON_LEFT_HAND;

            applyItemArmAttackTransform(poseStack, HumanoidArm.LEFT, swingProgress);
            applyItemArmTransform(poseStack, HumanoidArm.LEFT, equipProgress);

            //l/r  u/d f/b
            poseStack.translate(easedPrepareAnimationProgress * 0.94, easedPrepareAnimationProgress * 0.04, easedPrepareAnimationProgress * 0.08);

            poseStack.translate(0, 0, -0.11 * hammerProgress);
            poseStack.mulPose(Axis.XN.rotationDegrees(12 * hammerProgress));

            poseStack.mulPose(Axis.ZN.rotationDegrees(easedPrepareAnimationProgress * 15));
            poseStack.mulPose(Axis.ZN.rotationDegrees(easedPrepareAnimationProgress * 45));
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
