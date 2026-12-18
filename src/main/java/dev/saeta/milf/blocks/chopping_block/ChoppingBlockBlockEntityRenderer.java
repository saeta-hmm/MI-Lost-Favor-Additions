package dev.saeta.milf.blocks.chopping_block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import dev.saeta.milf.registries.client.MILFModelLayerLocations;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Vector3f;

import java.util.List;

public class ChoppingBlockBlockEntityRenderer implements BlockEntityRenderer<ChoppingBlockBlockEntity> {

    private static ItemRenderer itemRenderer;

    public ChoppingBlockBlockEntityRenderer(BlockEntityRendererProvider.Context context) {

        itemRenderer = context.getItemRenderer();

    }

    @Override
    public void render(ChoppingBlockBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {

        if(!blockEntity.getItems().getFirst().isEmpty()){

            poseStack.pushPose();


            ItemStack stack =  blockEntity.getItem(0);

            poseStack.translate(0.5, 16.25/16f, 0.5);

            poseStack.scale(0.32f, 0.32f, 0.32f);

            if(stack.getItem() instanceof BlockItem){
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
            } else {

                poseStack.translate(0, - 6.5/16f, 0);

                poseStack.mulPose(Axis.XP.rotationDegrees(90));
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
            }



            poseStack.popPose();
        }



    }
}
