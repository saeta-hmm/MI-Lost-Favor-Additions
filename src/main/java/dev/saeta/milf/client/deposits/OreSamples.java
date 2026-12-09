package dev.saeta.milf.client.deposits;

import com.alessandro.astages.api.holder.AClientHolder;
import com.alessandro.astages.api.holder.AHolder;
import com.alessandro.astages.api.util.AStagesClientUtils;
import com.alessandro.astages.api.util.AStagesUtils;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.data.Deposit;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFRegistryKeys;
import dev.saeta.milf.util.DepositUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashSet;
import java.util.Set;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class OreSamples {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {

        BlockPos pos = getBlockPos();

        if(pos != null){

            ClientLevel level = Minecraft.getInstance().level;

            if(level == null) {
                HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.ORE_SAMPLE.id);
                return;
            }



            var sampleId = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString();


            //ehm, hehe... ( ⓛ ω ⓛ *)
            ResourceLocation depositId = ResourceLocation.tryParse(sampleId.replace("_ore_sample", ""));

            Deposit deposit = level.registryAccess().registry(MILFRegistryKeys.DEPOSITS).map(registry -> registry.get(depositId)).orElse(null);
            if(deposit == null){
                HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.ORE_SAMPLE.id);
                return;
            }



            Set<String> playerStages = AStagesClientUtils.getStages(AClientHolder.player());

            if(deposit.stageName().isPresent() && playerStages.contains(deposit.stageName().get())){
                HighlightRenderer.setTargetBlock(pos, deposit.color(), HighlightRenderer.Sources.ORE_SAMPLE.id);

            }

        } else {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.ORE_SAMPLE.id);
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

            if (blockState.is(MILFBlockTags.ORE_SAMPLES)) {
                return pos;
            }
        }

        return null;
    }

}
