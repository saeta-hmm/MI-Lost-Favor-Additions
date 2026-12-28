package dev.saeta.milf.client.highlight;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

public class HighlightWrappers {
    public static class HighlightMultiBufferSource implements MultiBufferSource {

        private final MultiBufferSource multiBufferSource;
        private int red, green, blue;

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            return new HighlightVertexConsumer(multiBufferSource.getBuffer(new HighlightRenderType(renderType)), red, green, blue);
        }

        public HighlightMultiBufferSource(MultiBufferSource multiBufferSource) {
            this.multiBufferSource = multiBufferSource;
            setColor(0xFFFFFF);
        }

        public void setColor(int color) {
            this.red = (color >> 16) & 0xFF;
            this.green = (color >> 8) & 0xFF;
            this.blue = color & 0xFF;
        }

    }

    public static class HighlightRenderType extends RenderType {
        public HighlightRenderType(RenderType renderType) {
            super("milf:highlight",
                    renderType.format(),
                    renderType.mode(),
                    renderType.bufferSize(),
                    renderType.affectsCrumbling(),
                    renderType.sortOnUpload(),
                    () -> {
                        renderType.setupRenderState();
                        RenderSystem.setShader(() -> HighlightRenderer.highlightShader);
                    },
                    renderType::clearRenderState
            );
        }

    }

    public static class HighlightVertexConsumer extends VertexConsumerWrapper {

        private final int red;
        private final int green;
        private final int blue;

        public HighlightVertexConsumer(VertexConsumer parent, int red, int green, int blue) {
            super(parent);

            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {

            parent.setColor(red, green, blue, 255);
            return this;
        }

    }

}
