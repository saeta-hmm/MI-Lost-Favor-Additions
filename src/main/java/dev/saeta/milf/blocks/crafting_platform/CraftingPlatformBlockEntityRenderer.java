package dev.saeta.milf.blocks.crafting_platform;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.client.MILFModelLayerLocations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.List;

public class CraftingPlatformBlockEntityRenderer implements BlockEntityRenderer<CraftingPlatformBlockEntity> {


    private static final ResourceLocation TEXTURE = MILostFavor.locate("textures/block/crafting_platform.png");
    private static ItemRenderer itemRenderer;
    private static BlockRenderDispatcher blockRenderDispatcher;

    private final ModelPart base;
    private final ModelPart platform;
    private final RandomSource randomSource = RandomSource.create();

    public CraftingPlatformBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(MILFModelLayerLocations.CRAFTING_PLATFORM);

        this.platform = root.getChild("platform");
        this.base = root.getChild("base");

        itemRenderer = context.getItemRenderer();
        blockRenderDispatcher = context.getBlockRenderDispatcher();

    }

    @Override
    public void render(CraftingPlatformBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutout(TEXTURE));

        poseStack.pushPose();

        poseStack.scale(-1, -1, 1f);

        base.render(poseStack, vertexConsumer, packedLight, packedOverlay);

        poseStack.translate(-0.5f, -0.5f, 0.5f);

        float useProgress = RenderUtil.EasingFunctions.easeInBack(blockEntity.getInterpolatedClientUseProgress());

        poseStack.mulPose(Axis.YP.rotationDegrees(useProgress * 3f));

        float spinDegrees = blockEntity.getInterpolatedClientSpinDegrees(partialTick);

        spinDegrees = RenderUtil.EasingFunctions.easeInOutExpo(spinDegrees / 360) * 360;

        poseStack.mulPose(Axis.YP.rotationDegrees(spinDegrees));

        poseStack.translate(0.5f, 0.5f, -0.5f);

        platform.render(poseStack, vertexConsumer, packedLight, packedOverlay);


        Level level = blockEntity.getLevel();

        poseStack.popPose();

        poseStack.pushPose();

        poseStack.translate(0.5f, 0.5f, 0.5f);

        poseStack.mulPose(Axis.YN.rotationDegrees(useProgress * 3f));
        poseStack.mulPose(Axis.YN.rotationDegrees(spinDegrees));

        poseStack.translate(-0.5f, -0.5f, -0.5f);

        if (blockEntity.getCurrentOutput().isEmpty()) {
            for (int i = 0; i < blockEntity.getContainerSize(); i++) {
                ItemStack stack = blockEntity.getItem(i);
                if (stack.isEmpty()) continue;

                poseStack.pushPose();
                //  poseStack.translate(0.25, 0 ,0.25);
                poseStack.translate((i % 3 + 0.5) / 3f, (i / 9 + 0.5) / 3f + 3 / 16f, ((i / 3) % 3 + 0.5) / 3f);

                poseStack.scale(0.32f, 0.32f, 0.32f);

                if (blockEntity.getClientSelectedGridPos() != null && blockEntity.gentIndexFromGridPos(blockEntity.getClientSelectedGridPos()) == i) {
                    float sizeFloat = 1f - RenderUtil.EasingFunctions.easeInOutExpo(RenderUtil.mapProgressTo010(blockEntity.getInterpolatedSelectProgress(partialTick)));
                    poseStack.scale(0.7f + 0.22f * sizeFloat, 0.7f + 0.22f * sizeFloat, 0.7f + 0.22f * sizeFloat);
                }

                if (blockEntity.getItemRotation(i) != null) {
                    poseStack.mulPose(Axis.YP.rotation(blockEntity.getItemRotation(i)));
                }

                itemRenderer.renderStatic(
                        stack,
                        ItemDisplayContext.NONE,
                        LevelRenderer.getLightColor(level, blockEntity.getBlockPos()),
                        OverlayTexture.NO_OVERLAY,
                        poseStack,
                        bufferSource,
                        level,
                        0
                );

                poseStack.popPose();
            }
        } else {
            ItemStack currentOutput = blockEntity.getCurrentOutput();

            if (currentOutput.getItem() instanceof BlockItem blockItem) {
                Block block = blockItem.getBlock();

                BlockState blockToRender = block.defaultBlockState();

                poseStack.pushPose();

                poseStack.translate(0.5f, 0.5f, 0.5f);

                poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getLastDirection().getOpposite().toYRot()));

                poseStack.translate(-0.5f, -0.5f, -0.5f);

                poseStack.translate(0.001, 3 / 16f, 0.001);
                poseStack.scale(0.9985f, 1f, 0.9985f);

                List<RenderType> renderTypes = blockRenderDispatcher.getBlockModel(blockToRender).getRenderTypes(blockToRender, randomSource, ModelData.EMPTY).asList();


                RenderType renderType = renderTypes.isEmpty() ? RenderType.solid() : renderTypes.getFirst();

                BlockPos pos = blockEntity.getBlockPos();

                if (level != null) {
                    blockRenderDispatcher.getModelRenderer().tesselateBlock(
                            level,
                            blockRenderDispatcher.getBlockModel(blockToRender),
                            blockToRender,
                            pos,
                            poseStack,
                            bufferSource.getBuffer(renderType),
                            false,
                            randomSource,
                            109109,
                            packedOverlay,
                            ModelData.EMPTY,
                            renderType
                    );
                }


                poseStack.popPose();
            }
        }


        poseStack.popPose();


    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition root = meshDefinition.getRoot();

        root.addOrReplaceChild(
                "base",
                CubeListBuilder.create()
                        .texOffs(0, 35)
                        .addBox(-3, -1, -3, 6, 1, 6)
                        .texOffs(24, 35)
                        .addBox(-1, -2, -1, 2, 1, 2),
                PartPose.offset(-8, 0, 8)
        );


        root.addOrReplaceChild(
                "platform",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(-8, -3, -8, 16, 1, 16)
                        .texOffs(0, 0)
                        .addBox(-8, -5, -8, 16, 2, 16)
                        .texOffs(0, 0)
                        .addBox(7.99f, -5, -8, -15.99f, 2, 16),
                PartPose.offset(-8, 0, 8)
        );

        return LayerDefinition.create(meshDefinition, 64, 64);
    }

}
