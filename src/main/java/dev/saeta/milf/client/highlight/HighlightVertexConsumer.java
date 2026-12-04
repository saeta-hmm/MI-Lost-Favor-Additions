package dev.saeta.milf.client.highlight;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

public class HighlightVertexConsumer extends VertexConsumerWrapper {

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