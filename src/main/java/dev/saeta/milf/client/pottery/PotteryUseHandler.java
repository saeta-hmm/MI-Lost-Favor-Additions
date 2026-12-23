package dev.saeta.milf.client.pottery;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.shapeable_blocks.AbstractShapeableBlock;
import dev.saeta.milf.blocks.shapeable_blocks.clay.MoldedBlockEntity;
import dev.saeta.milf.client.AbstractUsableItemHandler;
import dev.saeta.milf.client.render_stuff.GenericNumberTextWidget;
import dev.saeta.milf.data.Color;
import dev.saeta.milf.networking.data.ShapingType;
import dev.saeta.milf.networking.payloads.ShapeableHitPayload;
import dev.saeta.milf.networking.payloads.ShapingStartPayload;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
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

import static dev.saeta.milf.util.RenderUtil.*;

public class PotteryUseHandler extends AbstractUsableItemHandler {

    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/pottery_gui.png");
    private final static ResourceLocation QM_TEXTURE = MILostFavor.locate("textures/gui/shaping_output_qm.png");


    private final static Color TEXT_COLOR = Color.fromRgb(0xa0a7b8) ;
    private final GenericNumberTextWidget hitsWidget = new GenericNumberTextWidget(TEXT_COLOR.getWithAlpha()).centered();

    public PotteryUseHandler() {
        super(10);
    }

    @Override
    protected boolean stillValid() {
        return Minecraft.getInstance().player != null &&
                Minecraft.getInstance().player.getMainHandItem().isEmpty() &&
                Minecraft.getInstance().player.getOffhandItem().isEmpty() &&
                !(!isPrimed && prepareAnimationProgress == 0);
    }

    @Override
    protected boolean canUse() {
        return isPrimed && useTicks <= 5;
    }

    @Override
    public void onUse() {
        useTicks = maxUseTicks;

        HitResult hitResult = Minecraft.getInstance().hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= Minecraft.getInstance().level;
            BlockPos pos = blockHitResult.getBlockPos();

            if (level.getBlockEntity(pos) instanceof MoldedBlockEntity) {
                PacketDistributor.sendToServer(new ShapeableHitPayload(pos, blockHitResult.getDirection()));
            } else {
                PacketDistributor.sendToServer(new ShapingStartPayload(pos, blockHitResult.getDirection(), ShapingType.POTTERY));
            }
        }
    }

    @Override
    public void onRenderGuiLayer(RenderGuiLayerEvent.Post event) {
        if(event.getName() != VanillaGuiLayers.CAMERA_OVERLAYS) return;
        if(!isPrimed) return;
        BlockPos pos = getClayBlockPos();
        if(pos != null) {

            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(pos));

            if (screenPos == null) return;

            BlockEntity blockEntity = Minecraft.getInstance().level.getBlockEntity(pos);

            if(blockEntity instanceof MoldedBlockEntity moldedBlockEntity){

                BlockState currentOutputBlockState = moldedBlockEntity.getCurrentOutputBlock().defaultBlockState();
                BlockState blockState = Minecraft.getInstance().level.getBlockState(pos);

                renderOutput(event.getGuiGraphics(), event.getPartialTick(), screenPos, currentOutputBlockState, blockState);


            }



        }
    }

    private BlockPos getClayBlockPos(){
        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.level == null || minecraft.player == null || minecraft.screen != null ) return null;

        HitResult hitResult = minecraft.hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(pos);

            if (blockState.is(MILFBlocks.MOLDED_BLOCK)) {
                return pos;
            }
        }

        return null;
    }


    private void renderOutput(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Vec3 screenPos, BlockState stateToRender, BlockState state){


        float r = TEXT_COLOR.rFloat();
        float g = TEXT_COLOR.gFloat();
        float b = TEXT_COLOR.bFloat();
        float a = TEXT_COLOR.aFloat();


        Font font = Minecraft.getInstance().font;
        PoseStack poseStack = guiGraphics.pose();

        poseStack.pushPose();
        poseStack.translate(screenPos.x, screenPos.y, screenPos.z);

        guiGraphics.blit(GUI_TEXTURE, 0,-64,64,64,0,0, 64, 64, 64, 64);

        guiGraphics.setColor(r,g,b,a);

        poseStack.pushPose();

        poseStack.translate(32.5, font.lineHeight - 64 - 1, 0);

        hitsWidget.render(0,0, guiGraphics, 0, state.getValue(AbstractShapeableBlock.TOP_LAYERS_CHIPPED));

        poseStack.translate(0, 43, 0);

        hitsWidget.render(0,0, guiGraphics, 0, state.getValue(AbstractShapeableBlock.SIDE_LAYERS_CHIPPED));


        guiGraphics.setColor(1,1,1,1);

        poseStack.popPose();



        if(!stateToRender.isAir() && !Minecraft.getInstance().player.isShiftKeyDown()){
            poseStack.translate(32, -32, 0);
            poseStack.scale(2,2,1);
            guiGraphics.renderFakeItem(new ItemStack(stateToRender.getBlock()),  -8, -8);
        } else {
            guiGraphics.setColor(r,g,b,a);

            guiGraphics.blit(QM_TEXTURE, 0,-64,64,64,0,0, 64, 64, 64, 64);

            guiGraphics.setColor(1,1,1,1);
        }


        poseStack.popPose();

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
            InteractionHand interactionHand
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if(player == null) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

        if(!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;



        float useProgress = (float) useTicks / maxUseTicks;
        float prevUseProgress = (float) prevUseTicks / maxUseTicks;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedUseProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(prepareAnimationLocalProgress);

        poseStack.pushPose();

        if(interactionHand ==  InteractionHand.MAIN_HAND){


            applyEmptyArmTransforms(poseStack, HumanoidArm.RIGHT, equipProgress, swingProgress);

            poseStack.mulPose(Axis.YP.rotationDegrees(11* easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-4* easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15* easedPrepareAnimationProgress));

            poseStack.translate(0.11* easedPrepareAnimationProgress,-0.06 * easedPrepareAnimationProgress,-0.22* easedPrepareAnimationProgress);


            poseStack.mulPose(Axis.ZP.rotationDegrees(-15 * easedUseProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-5 * easedUseProgress));

            playerRenderer.renderRightHand(poseStack, multiBufferSource, packedLight, player);

        } else {

            applyEmptyArmTransforms(poseStack, HumanoidArm.LEFT, equipProgress, swingProgress);

            poseStack.mulPose(Axis.YP.rotationDegrees(-11* easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.ZP.rotationDegrees(4* easedPrepareAnimationProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15* easedPrepareAnimationProgress));

            poseStack.translate(-0.11* easedPrepareAnimationProgress,-0.06 * easedPrepareAnimationProgress,-0.22* easedPrepareAnimationProgress);

            poseStack.translate(0,-0.52 + 0.52 * easedPrepareAnimationProgress,0);

            poseStack.mulPose(Axis.XP.rotationDegrees(23));
            poseStack.mulPose(Axis.XP.rotationDegrees(-23 * easedPrepareAnimationProgress));

            poseStack.mulPose(Axis.YP.rotationDegrees(16));
            poseStack.mulPose(Axis.YP.rotationDegrees(-16 * easedPrepareAnimationProgress));


            poseStack.mulPose(Axis.ZP.rotationDegrees(15 * easedUseProgress));
            poseStack.mulPose(Axis.XP.rotationDegrees(5 * easedUseProgress));

            playerRenderer.renderLeftHand(poseStack, multiBufferSource, packedLight, player);


        }

        poseStack.popPose();

    }

}
