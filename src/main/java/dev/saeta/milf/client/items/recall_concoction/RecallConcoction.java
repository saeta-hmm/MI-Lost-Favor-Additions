package dev.saeta.milf.client.items.recall_concoction;

import com.mojang.blaze3d.platform.Window;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.io.IOException;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class RecallConcoction {

    private final static ResourceLocation SHADER = MILostFavor.locate("shaders/post/recall_concoction.json");

    private static int shaderProgressTicks;
    private static int shaderProgressPrevTicks;
    private final static int MAX_USE_TICKS = 80;

    private static PostChain postChain;
    private static int lastWidth = -1;
    private static int lastHeight = -1;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {

        Player player = Minecraft.getInstance().player;
        shaderProgressPrevTicks = shaderProgressTicks;
        if(player == null || !player.getMainHandItem().is(MILFItems.RECALL_CONCOCTION)) {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.RecallConcoction.id);
            if(shaderProgressTicks > 0) {
                shaderProgressTicks -= 4;
                if(shaderProgressTicks <= 0) {
                    shaderProgressTicks = 0;
                }
            } else {
                closeChain();
            }
            return;
        }

        BlockPos pos = getBlockPos();

        if(pos != null){
            HighlightRenderer.setTargetBlock(new HighlightRenderer.TargetBlock(pos, 0xc6b2db,  HighlightRenderer.Sources.RecallConcoction.id ));
        } else {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.RecallConcoction.id);
        }

        if(player.isUsingItem()) {
            if(shaderProgressTicks < MAX_USE_TICKS) {
                shaderProgressTicks++;
            }
            getOrLoadChain(Minecraft.getInstance());

        } else {
            if(shaderProgressTicks > 0) {
                shaderProgressTicks -= 4;
                if(shaderProgressTicks <= 0) {
                    shaderProgressTicks = 0;
                }
            } else {
                closeChain();
            }

        }


    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Post event) {
        if(postChain != null) {
            Player player = Minecraft.getInstance().player;
            if(player != null) {

                float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
                float prevProgress = (float) shaderProgressPrevTicks / MAX_USE_TICKS;
                float progress = (float) shaderProgressTicks / MAX_USE_TICKS;

                progress = Mth.lerp(partialTick, prevProgress, progress);

                postChain.setUniform("Intensity", progress);

                postChain.process(partialTick);

            }

        }
    }

    @SubscribeEvent
    public static void onRenderCrosshair(RenderGuiLayerEvent.Pre event) {

        if(event.getName() == VanillaGuiLayers.CROSSHAIR &&
                Minecraft.getInstance().player != null &&
                Minecraft.getInstance().player.getMainHandItem().is(MILFItems.RECALL_CONCOCTION) &&
                Minecraft.getInstance().player.isUsingItem()
        ) {
            event.setCanceled(true);
        }

    }

    private static PostChain getOrLoadChain(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        if (postChain == null) {
            try {

                postChain = new PostChain(
                        minecraft.getTextureManager(),
                        minecraft.getResourceManager(),
                        minecraft.getMainRenderTarget(),
                        SHADER
                );
                postChain.resize(width, height);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (width != lastWidth || height != lastHeight) {

            postChain.resize(width, height);
            lastWidth = width;
            lastHeight = height;
        }


        return postChain;
    }

    private static void closeChain(){
        if(postChain != null){
            postChain.close();
            postChain = null;
        }
    }

    private static BlockPos getBlockPos(){
        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.level == null || minecraft.screen != null ) return null;

        HitResult hitResult = minecraft.hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(pos);

            if (blockState.is(MILFBlockTags.RECALL_CONCOCTION_BLOCKS)) {
                return pos;
            }
        }

        return null;
    }
}
