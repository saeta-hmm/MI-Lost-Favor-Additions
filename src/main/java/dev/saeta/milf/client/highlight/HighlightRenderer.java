package dev.saeta.milf.client.highlight;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.anvils.AbstractAnvilBlockEntity;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class HighlightRenderer {

    public static final Map<BlockPos, Integer> highlightedBlocks = new HashMap<>();

    public static ShaderInstance highlightShader;

    private static RenderTarget highlightInput;
    private static RenderTarget highlightOutput;
    private static RenderTarget minecraftDepthInput;

    private static PostChain highlightPostChain;

    private static int lastWidth = -1;
    private static int lastHeight = -1;

    private static BlockPos targetBlockPos = null;
    private static int targetBlockHighlightColor = 0xFFFFFF;

    private static void ensureInitialized(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        if (highlightPostChain == null) {
            try {

                ResourceLocation shaderLocation = MILostFavor.locate("shaders/post/highlight.json");
                highlightPostChain = new PostChain(
                        minecraft.getTextureManager(),
                        minecraft.getResourceManager(),
                        minecraft.getMainRenderTarget(),
                        shaderLocation
                );
                highlightPostChain.resize(width, height);

                highlightInput = highlightPostChain.getTempTarget("milf:highlight_input");
                highlightOutput = highlightPostChain.getTempTarget("milf:highlight_output");
                minecraftDepthInput = highlightPostChain.getTempTarget("milf:minecraft_depth");

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (width != lastWidth || height != lastHeight) {

            highlightPostChain.resize(width, height);
            highlightInput = highlightPostChain.getTempTarget("milf:highlight_input");
            highlightOutput = highlightPostChain.getTempTarget("milf:highlight_output");
            minecraftDepthInput = highlightPostChain.getTempTarget("milf:minecraft_depth");

        }

        lastWidth = width;
        lastHeight = height;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        if (highlightedBlocks.isEmpty() && targetBlockPos == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) return;

        ensureInitialized(minecraft);

        minecraftDepthInput.clear(Minecraft.ON_OSX);
        minecraftDepthInput.copyDepthFrom(minecraft.getMainRenderTarget());
        minecraft.getMainRenderTarget().bindWrite(false);

        highlightInput.clear(Minecraft.ON_OSX);

        minecraft.renderBuffers().bufferSource().endBatch();
        highlightInput.bindWrite(false);

        PoseStack poseStack = event.getPoseStack();
        Vec3 cameraPos = event.getCamera().getPosition();

        var bufferSource = new HighlightMultiBufferSource(minecraft.renderBuffers().bufferSource());

        RandomSource randomSource = RandomSource.create(109);
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

        for (Map.Entry<BlockPos, Integer> entry : highlightedBlocks.entrySet()) {

            BlockPos pos = entry.getKey();
            int color = entry.getValue();

            handlePos(partialTick, level, pos, bufferSource, color, poseStack, cameraPos, minecraft, randomSource);
        }

        if(targetBlockPos != null) {

            HitResult hitResult = minecraft.hitResult;

            if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
                handlePos(partialTick, level, targetBlockPos, bufferSource, targetBlockHighlightColor, poseStack, cameraPos, minecraft, randomSource);
            }
        }

        minecraft.renderBuffers().bufferSource().endBatch();
        minecraft.getMainRenderTarget().bindWrite(false);

        render(minecraft, partialTick);


    }

    private static void handlePos(float partialTick, @NotNull ClientLevel level, BlockPos pos, HighlightMultiBufferSource bufferSource, int color, PoseStack poseStack, Vec3 cameraPos, Minecraft minecraft, RandomSource randomSource) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return;

        bufferSource.setColor(color);
        poseStack.pushPose();

        poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);

        BakedModel model = minecraft.getBlockRenderer().getBlockModel(state);
        long seed = state.getSeed(pos);
        randomSource.setSeed(seed);

        for (RenderType renderType : model.getRenderTypes(state, RandomSource.create(seed), ModelData.EMPTY)) {
            minecraft.getBlockRenderer().getModelRenderer().tesselateBlock(
                    level, model, state, pos, poseStack,
                    bufferSource.getBuffer(RenderTypeHelper.getMovingBlockRenderType(renderType)),
                    false, randomSource,
                    seed, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, renderType
            );
        }

        var entity = level.getBlockEntity(pos);

        if (entity != null) {
            minecraft.getBlockEntityRenderDispatcher().render(
                    entity,
                    partialTick,
                    poseStack,
                    bufferSource
            );
        }

        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {

        if(highlightedBlocks.containsKey(event.getTarget().getBlockPos()) || targetBlockPos != null){
            event.setCanceled(true);
        }

    }

    public static void render(Minecraft minecraft, float partialTicks) {

        RenderSystem.setShaderColor(1f,1f,1f,1f);

        highlightPostChain.setUniform("OutlineSize", (float) minecraft.getWindow().getGuiScale());
        highlightPostChain.process(partialTicks);

        minecraft.getMainRenderTarget().bindWrite(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
        );

        highlightOutput.blitToScreen(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight(), false);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();

        minecraft.getMainRenderTarget().bindWrite(false);

    }

    public static void setTargetBlockPos(BlockPos blockPos) {
        targetBlockPos = blockPos;
    }

    public static void setTargetBlockPos(BlockPos blockPos, int color) {
        targetBlockPos = blockPos;
        targetBlockHighlightColor = color;
    }

    public static void clearTargetBlockPos() {
        targetBlockPos = null;
    }

    public static void highlightBlock(BlockPos pos, int color) {
        highlightedBlocks.put(pos, color);
    }

    public static void clearHighlightedBlocks() {
        highlightedBlocks.clear();
    }
}
