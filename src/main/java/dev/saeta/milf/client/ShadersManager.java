package dev.saeta.milf.client;

import com.mojang.blaze3d.platform.Window;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.io.IOException;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class ShadersManager {

    private static final HashMap<ResourceLocation, TickingShaderInstance> tickingShaders =  new HashMap<>();

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Post event) {
        if(!tickingShaders.isEmpty()){
            tickingShaders.values().forEach(TickingShaderInstance::render);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event){
        if(!tickingShaders.isEmpty()){
            tickingShaders.values().removeIf(TickingShaderInstance::tick);
        }
    }

    public static void pushNewInstance(TickingShaderInstance instance){
        TickingShaderInstance existingInstance = tickingShaders.putIfAbsent(instance.shader, instance);
        if (existingInstance != null) {
            existingInstance.resetInstance(instance.progressSupplier);
            if(instance.postChainHandler != null){
                existingInstance.setPostChainHAndler(instance.postChainHandler);
            }
        }
    }

    public static void resetInstanceTime(ResourceLocation shader){
        TickingShaderInstance shaderInstance = tickingShaders.get(shader);
        if(shaderInstance != null){
            shaderInstance.resetTime();
        }
    }

    public static void implodeInstance(ResourceLocation shader){
        TickingShaderInstance shaderInstance = tickingShaders.get(shader);
        if(shaderInstance != null){
            shaderInstance.implode();
        }
    }

    public static Optional<TickingShaderInstance> getInstance(ResourceLocation shader){
        return Optional.ofNullable(tickingShaders.get(shader));
    }



    public static class TickingShaderInstance {

        private final ResourceLocation shader;
        private final int lifespan;

        private Supplier<Float> progressSupplier;

        private int age;

        private int implosionAgeSnapshot;

        private PostChain postChain;
        private int lastWidth = -1;
        private int lastHeight = -1;
        private BiPredicate<PostChain, Float> postChainHandler;

        public TickingShaderInstance(ResourceLocation shader, Supplier<Float> progressSupplier, int lifespan) {
            this.shader = shader;
            this.lifespan = lifespan;
            this.progressSupplier = progressSupplier;
        }

        public TickingShaderInstance(ResourceLocation shader, Supplier<Float> progressSupplier) {
            this(shader, progressSupplier, 100);
        }

        public boolean tick(){
            age++;
            if((age >= lifespan && progressSupplier.get() <= 0) || (age >= lifespan * 3)){
                closeChain();
                return true;
            }
            return false;
        }

        public void implode(){
            float currentProgress = progressSupplier.get();

            implosionAgeSnapshot = age - 1;

            progressSupplier = () -> {
                float thisTick = Mth.clamp(((1f - (age - implosionAgeSnapshot) / 10f)) * currentProgress, 0, currentProgress);
                float nextTick = Mth.clamp(((1f - (age + 1 - implosionAgeSnapshot) / 10f)) * currentProgress, 0, currentProgress);

                return RenderUtil.lerpClient(thisTick, nextTick);

            };
            //age = Integer.MAX_VALUE - 109;
        }

        public void resetTime(){
            age = 0;
        }

        public void resetInstance(Supplier<Float> progressSupplier){
            age = 0;
            this.progressSupplier = progressSupplier;
        }

        public TickingShaderInstance setPostChainHAndler(BiPredicate<PostChain, Float> hAndler){
            postChainHandler = hAndler;
            return this;
        }

        public void render(){
            if(getOrLoadChain(Minecraft.getInstance()) != null) {
                Player player = Minecraft.getInstance().player;
                if(player != null) {
                    float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);

                    if(postChainHandler != null){
                        if (postChainHandler.test(postChain, progressSupplier.get())){
                            postChain.process(partialTick);
                        }
                        return;
                    }

                    postChain.process(partialTick);


                }

            }
        }

        public PostChain getPostChain() {
            return postChain;
        }

        private PostChain getOrLoadChain(Minecraft minecraft) {
            Window window = minecraft.getWindow();
            int width = window.getWidth();
            int height = window.getHeight();

            if (postChain == null) {
                try {

                    postChain = new PostChain(
                            minecraft.getTextureManager(),
                            minecraft.getResourceManager(),
                            minecraft.getMainRenderTarget(),
                            shader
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

        private void closeChain(){
            if(postChain != null){
                postChain.close();
                postChain = null;
            }
        }

    }

}
