package dev.saeta.milf.client.render_stuff;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.Sheets;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

public class AlphaMultiBufferSource implements MultiBufferSource {

    private final MultiBufferSource multiBufferSource;
    private final float alpha;

    public AlphaMultiBufferSource(MultiBufferSource multiBufferSource, float alpha) {
        this.multiBufferSource = multiBufferSource;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return new AlphaVertexConsumer(multiBufferSource.getBuffer(new AlphaRenderType(renderType, alpha)), alpha);
    }

    public static class AlphaVertexConsumer extends VertexConsumerWrapper {

        private final float alpha;

        public AlphaVertexConsumer(VertexConsumer parent, float alpha) {
            super(parent);

            this.alpha = alpha;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            parent.setColor(r, g, b, (int) (a * alpha));
            return this;
        }
    }

    public static class AlphaRenderType extends RenderType {
        public AlphaRenderType(RenderType renderType, float alpha) {
            super("milf:alpha_wrapper",
                    renderType.format(),
                    renderType.mode(),
                    renderType.bufferSize(),
                    renderType.affectsCrumbling(),
                    renderType.sortOnUpload(),
                    ()->{
                        renderType.setupRenderState();
                        RenderSystem.enableBlend();
                        RenderSystem.blendFuncSeparate(
                                GlStateManager.SourceFactor.SRC_ALPHA,
                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                                GlStateManager.SourceFactor.ONE,
                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
                        );
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        renderType.clearRenderState();
                    }
            );
        }

    }
}
