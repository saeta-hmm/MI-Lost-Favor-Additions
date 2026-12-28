package dev.saeta.milf.client.items.recall_concoction;

import dev.saeta.handbaglib.client.ShadersManager;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class RecallConcoction {

    private final static ResourceLocation SHADER = MILostFavor.locate("shaders/post/recall_concoction.json");

    private static int shaderProgressTicks;
    private static int shaderProgressPrevTicks;
    private final static int MAX_USE_TICKS = 80;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {

        Player player = Minecraft.getInstance().player;
        shaderProgressPrevTicks = shaderProgressTicks;
        if (player == null || !(player.getMainHandItem().is(MILFItems.RECALL_CONCOCTION) || player.getOffhandItem().is(MILFItems.RECALL_CONCOCTION))) {
            if (shaderProgressTicks > 0) {
                shaderProgressTicks -= 4;
                if (shaderProgressTicks <= 0) {
                    shaderProgressTicks = 0;
                }
            }
            return;
        }

        if (player.isUsingItem()) {

            if (shaderProgressTicks == 0) {
                var shaderInstance = new ShadersManager.TickingShaderInstance(SHADER, () -> {

                    float prevProgress = (float) shaderProgressPrevTicks / MAX_USE_TICKS;
                    float progress = (float) shaderProgressTicks / MAX_USE_TICKS;

                    return RenderUtil.lerpClient(prevProgress, progress);
                }, MAX_USE_TICKS
                ).setPostChainHAndler((postChain, progress) -> {
                    if (progress > 0) {
                        postChain.setUniform("Intensity", progress);
                        return true;
                    }
                    return false;
                });


                ShadersManager.pushNewInstance(shaderInstance);
            }

            if (shaderProgressTicks < MAX_USE_TICKS) {
                shaderProgressTicks++;
            }

        } else {
            if (shaderProgressTicks > 0) {
                shaderProgressTicks -= 4;
                if (shaderProgressTicks <= 0) {
                    shaderProgressTicks = 0;
                }
            }

        }


    }

}
