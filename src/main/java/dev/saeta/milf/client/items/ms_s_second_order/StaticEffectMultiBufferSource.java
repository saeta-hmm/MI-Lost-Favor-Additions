package dev.saeta.milf.client.items.ms_s_second_order;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.saeta.milf.client.highlight.HighlightRenderType;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

public class StaticEffectMultiBufferSource implements MultiBufferSource {

    private final MultiBufferSource multiBufferSource;
    private final float alpha;
    public static ShaderInstance staticShader;

    public StaticEffectMultiBufferSource(MultiBufferSource multiBufferSource, float alpha) {
        this.multiBufferSource = multiBufferSource;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return new StaticEffectVertexConsumer(multiBufferSource.getBuffer(new StaticEffectRenderType(renderType)), alpha);
    }

    private static class StaticEffectVertexConsumer extends VertexConsumerWrapper {
        private final float alpha;

        public StaticEffectVertexConsumer(VertexConsumer parent, float alpha) {
            super(parent);
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {

            parent.setColor(r, g, b, (int) (alpha * 255));
            return this;
        }
    }

    private static class StaticEffectRenderType extends RenderType {

        public StaticEffectRenderType(RenderType renderType) {
            super("milf:static_effect",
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
                        RenderSystem.setShader(() -> staticShader);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        renderType.clearRenderState();
                    }
            );
        }
    }
}
