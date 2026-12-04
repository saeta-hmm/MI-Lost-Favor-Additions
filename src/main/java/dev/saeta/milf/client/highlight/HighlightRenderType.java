package dev.saeta.milf.client.highlight;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;

public class HighlightRenderType extends RenderType {
    public HighlightRenderType(RenderType renderType) {
        super("milf:highlight",
                renderType.format(),
                renderType.mode(),
                renderType.bufferSize(),
                renderType.affectsCrumbling(),
                renderType.sortOnUpload(),
                ()->{
                    renderType.setupRenderState();
                    RenderSystem.setShader(() -> HighlightRenderer.highlightShader);
                },
                renderType::clearRenderState
        );
    }

}
