package dev.saeta.milf.client.highlight;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public class HighlightMultiBufferSource implements MultiBufferSource {

    private final MultiBufferSource multiBufferSource;
    private int red,green,blue;

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return new HighlightVertexConsumer(multiBufferSource.getBuffer(new HighlightRenderType(renderType)),  red, green, blue);
    }

    public HighlightMultiBufferSource(MultiBufferSource multiBufferSource) {
        this.multiBufferSource = multiBufferSource;
        setColor(0xFFFFFF);
    }

    public void setColor(int color){
        this.red = (color >> 16) & 0xFF;
        this.green = (color >> 8) & 0xFF;
        this.blue = color & 0xFF;
    }

}
