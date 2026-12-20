package dev.saeta.milf.blocks.tanning_rack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TanningRackBlockEntityRenderer implements BlockEntityRenderer<TanningRackBlockEntity> {

    private static ItemRenderer itemRenderer;

    public TanningRackBlockEntityRenderer(BlockEntityRendererProvider.Context context) {

        itemRenderer = context.getItemRenderer();

    }
    @Override
    public void render(TanningRackBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if(!blockEntity.getItems().getFirst().isEmpty()){

            poseStack.pushPose();

            ItemStack stack =  blockEntity.getItem(0);

            poseStack.translate(0.5, 0.5, 0.5);


            switch (blockEntity.getBlockState().getValue(TanningRackBlock.FACING)) {
                case DOWN, UP -> {
                }
                case NORTH -> {
                    poseStack.translate(0, 0, -0.1);

                    poseStack.mulPose(Axis.YP.rotationDegrees(180));

                }
                case SOUTH -> {
                    poseStack.translate(0, 0, 0.1);
                }
                case WEST -> {
                    poseStack.translate(-0.1, 0, 0);
                    poseStack.mulPose(Axis.YP.rotationDegrees(-90));


                }
                case EAST -> {
                    poseStack.translate(0.1, 0, 0);
                    poseStack.mulPose(Axis.YP.rotationDegrees(90));

                }
            }

            //poseStack.scale(0.32f, 0.32f, 0.32f);

            poseStack.mulPose(Axis.XP.rotationDegrees(-22.5f));
            itemRenderer.renderStatic(
                    stack,
                    ItemDisplayContext.NONE,
                    LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos()),
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    bufferSource,
                    blockEntity.getLevel(),
                    0
            );


            poseStack.popPose();
        }
    }
}
