package dev.saeta.milf.client.highlight;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;


@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class HighlightRenderer {

    public static ShaderInstance highlightShader;

    private static RenderTarget highlightInput;
    private static RenderTarget highlightOutput;
    private static RenderTarget minecraftDepthInput;

    private static PostChain highlightPostChain;

    private static int lastWidth = -1;
    private static int lastHeight = -1;

    private static HighlightTarget highlightTarget = null;
    private static HighlightTarget lastHighlightTarget = null;

    private static VertexBuffer highlightVertexBuffer = null;

    public enum Sources {

        MI_UPGRADER(0),
        MI_REPLACER(1),
        DATA_MAP(2);

        public final int id;

        Sources(int id) {
            this.id = id;
        }

    }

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

                highlightPostChain.setUniform("OutlineSize", (float) minecraft.getWindow().getGuiScale());

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (width != lastWidth || height != lastHeight) {

            highlightPostChain.resize(width, height);
            highlightInput = highlightPostChain.getTempTarget("milf:highlight_input");
            highlightOutput = highlightPostChain.getTempTarget("milf:highlight_output");
            minecraftDepthInput = highlightPostChain.getTempTarget("milf:minecraft_depth");

            highlightPostChain.setUniform("OutlineSize", (float) minecraft.getWindow().getGuiScale());

        }

        lastWidth = width;
        lastHeight = height;
    }

    private static void closeChain() {
        if (highlightPostChain != null) {

            highlightPostChain.close();
            highlightPostChain = null;
            highlightInput = null;
            highlightOutput = null;
            minecraftDepthInput = null;

        }
    }

    public static void onReload() {
        closeChain();
        highlightTarget = null;
        lastHighlightTarget = null;
        if (highlightVertexBuffer != null) {
            highlightVertexBuffer.close();
            highlightVertexBuffer = null;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiLayerEvent.Pre event) {
        if (event.getName() == VanillaGuiLayers.CROSSHAIR && highlightTarget != null) {
            highlightTarget.attachment.ifPresent(attachment -> attachment.render(event.getGuiGraphics()));
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            if (highlightTarget == null) return;

            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            if (level == null || minecraft.player == null) return;

            ensureInitialized(minecraft);

            if (highlightTarget != null && highlightVertexBuffer != null) {

                HitResult hitResult = minecraft.hitResult;

                if (hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS) {


                    Camera camera = minecraft.gameRenderer.getMainCamera();

                    Matrix4f modelViewMatrix = new Matrix4f();
                    Matrix4f modelViewMatrixEvent = event.getModelViewMatrix();

                    BlockPos anchorPos = highlightTarget.anchorPos;

                    modelViewMatrixEvent.translate(
                            (float) (anchorPos.getX() - camera.getPosition().x),
                            (float) (anchorPos.getY() - camera.getPosition().y),
                            (float) (anchorPos.getZ() - camera.getPosition().z),
                            modelViewMatrix
                    );

                    minecraftDepthInput.clear(Minecraft.ON_OSX);
                    minecraftDepthInput.copyDepthFrom(minecraft.getMainRenderTarget());
                    minecraft.getMainRenderTarget().bindWrite(false);

                    highlightInput.clear(Minecraft.ON_OSX);
                    highlightInput.bindWrite(false);

                    RenderSystem.enableDepthTest();
                    RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);

                    if (highlightVertexBuffer.getFormat() != null) {
                        highlightVertexBuffer.bind();
                        highlightVertexBuffer.drawWithShader(
                                modelViewMatrix,
                                event.getProjectionMatrix(),
                                highlightShader
                        );
                        VertexBuffer.unbind();
                    }


                    minecraft.getMainRenderTarget().bindWrite(false);


                }
            }


        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            if (highlightTarget == null) return;

            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            if (level == null || minecraft.player == null) return;

            ensureInitialized(minecraft);

            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

            render(minecraft, partialTick);

        }

    }

    private static void handleNewTarget(HighlightTarget highlightTarget) {
        if (highlightVertexBuffer != null) {
            highlightVertexBuffer.close();
            highlightVertexBuffer = null;
        }

        ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(4194304);

        try {

            VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);

            MeshData meshData = getTargetMesh(highlightTarget, byteBufferBuilder, Color.fromRgb(highlightTarget.color));

            if (meshData != null) {
                vertexBuffer.bind();
                vertexBuffer.upload(meshData);
                VertexBuffer.unbind();
            }

            highlightVertexBuffer = vertexBuffer;

        } finally {
            byteBufferBuilder.close();
        }


    }

    private static MeshData getTargetMesh(
            HighlightTarget highlightTarget,
            ByteBufferBuilder byteBufferBuilder,
            Color color
    ) {
        if (highlightTarget.isEmpty()) return null;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;
        ModelManager modelManager = Minecraft.getInstance().getModelManager();
        RandomSource randomSource = RandomSource.create();

        BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        PoseStack tempPoseStack = new PoseStack();
        tempPoseStack.translate(
                -highlightTarget.anchorPos.getX(),
                -highlightTarget.anchorPos.getY(),
                -highlightTarget.anchorPos.getZ()
        );

        for (BlockPos blockPos : highlightTarget.toRender) {
            addQuadsToBuffer(
                    blockPos,
                    level.getBlockState(blockPos),
                    level,
                    randomSource,
                    modelManager,
                    tempPoseStack,
                    bufferBuilder,
                    color
            );
        }

        MeshData meshData = bufferBuilder.build();

        if (meshData != null) {
            return meshData;
        }

        return null;

    }

    private static void addQuadsToBuffer(
            BlockPos blockPos,
            BlockState blockState,
            ClientLevel level,
            RandomSource randomSource,
            ModelManager modelManager,
            PoseStack tempPose,
            BufferBuilder bufferBuilder,
            Color color
    ) {
        BakedModel model = modelManager.getBlockModelShaper().getBlockModel(blockState);
        ModelData modelData = model.getModelData(level, blockPos, blockState, level.getModelData(blockPos));

        long seed = blockState.getSeed(blockPos);
        randomSource.setSeed(seed);
        var allQuads = new ArrayList<BakedQuad>();
        for (RenderType renderType : model.getRenderTypes(blockState, randomSource, modelData)) {
            for (Direction direction : Direction.values()) {
                randomSource.setSeed(seed);
                allQuads.addAll(model.getQuads(blockState, direction, randomSource, modelData, renderType));
            }

            randomSource.setSeed(seed);
            allQuads.addAll(model.getQuads(blockState, null, randomSource, modelData, renderType));
        }


        putQuadsData(tempPose, blockPos, allQuads, bufferBuilder, color);

    }

    private static void putQuadsData(
            PoseStack tempPose,
            BlockPos blockPos,
            ArrayList<BakedQuad> allQuads,
            BufferBuilder bufferBuilder,
            Color color
    ) {

        tempPose.pushPose();

        tempPose.translate(
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ()
        );
        var pose = tempPose.last();

        for (BakedQuad bakedQuad : allQuads) {
            bufferBuilder.putBulkData(
                    pose,
                    bakedQuad,
                    new float[]{1f, 1f, 1f, 1f},
                    color.rFloat(), color.gFloat(), color.bFloat(), color.aFloat(),
                    new int[]{1, 1, 1, 1},
                    OverlayTexture.NO_OVERLAY, false
            );
        }

        tempPose.popPose();

    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {

        if (highlightTarget != null) {
            event.setCanceled(true);
        }

    }

    public static void render(Minecraft minecraft, float partialTicks) {

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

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

    public static void setTargetBlocks(BlockPos[] pos, int color, int sourceId) {
        updateHighlightTarget(new HighlightTarget(pos, color, sourceId));

    }

    public static void setTargetBlock(BlockPos pos, int color, int sourceId) {
        updateHighlightTarget(new HighlightTarget(pos, color, sourceId));
    }

    public static void setTarget(HighlightTarget target) {
        updateHighlightTarget(target);
    }

    public interface HighlightRenderableAttachment {
        void render(GuiGraphics guiGraphics);
    }

    private static void updateHighlightTarget(HighlightTarget newTarget) {
        HighlightRenderer.highlightTarget = newTarget;
        if (!Objects.equals(lastHighlightTarget, highlightTarget)) {
            lastHighlightTarget = highlightTarget;
            handleNewTarget(highlightTarget);
        }
    }

    public static void clearTargetBlock(int sourceId) {
        if (highlightTarget != null && highlightTarget.sourceId == sourceId) {
            highlightTarget = null;
            lastHighlightTarget = null;
            if (highlightVertexBuffer != null) {
                highlightVertexBuffer.close();
                highlightVertexBuffer = null;
            }
        }
    }

    public static class HighlightTarget {

        final int color;
        final int sourceId;
        final BlockPos[] toRender;
        final BlockPos anchorPos;
        private Optional<HighlightRenderableAttachment> attachment = Optional.empty();


        public HighlightTarget(BlockPos pos, int color, int sourceId) {
            this.color = color;
            this.sourceId = sourceId;
            toRender = new BlockPos[]{pos};
            anchorPos = pos;
        }

        public HighlightTarget(BlockPos[] pos, int color, int sourceId) {
            this.color = color;
            this.sourceId = sourceId;
            toRender = pos;
            anchorPos = pos[0];
        }

        public boolean isEmpty() {
            return toRender.length == 0;
        }

        public HighlightTarget attach(HighlightRenderableAttachment attachment) {
            this.attachment = Optional.ofNullable(attachment);
            return this;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            HighlightTarget target = (HighlightTarget) obj;
            return color == target.color && sourceId == target.sourceId && Arrays.equals(toRender, target.toRender);
        }

        @Override
        public int hashCode() {
            int hash = Objects.hash(color, sourceId);
            hash = 31 * hash + Arrays.hashCode(toRender);
            return hash;
        }
    }

}
