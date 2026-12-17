package dev.saeta.milf.registries.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.client.items.ms_s_second_order.StaticEffectMultiBufferSource;
import dev.saeta.milf.client.render_stuff.AlphaMultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

public class MILFShaders {

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(
                        event.getResourceProvider(),
                        MILostFavor.locate("highlight_rendertype"),
                        DefaultVertexFormat.POSITION_TEX_COLOR),
                shaderInstance -> HighlightRenderer.highlightShader = shaderInstance
        );

        event.registerShader(new ShaderInstance(
                        event.getResourceProvider(),
                        MILostFavor.locate("static_rendertype"),
                        DefaultVertexFormat.POSITION_COLOR),
                shaderInstance -> StaticEffectMultiBufferSource.staticShader = shaderInstance
        );

    }

}
