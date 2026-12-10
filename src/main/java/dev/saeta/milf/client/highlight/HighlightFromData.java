package dev.saeta.milf.client.highlight;

import com.alessandro.astages.api.holder.AClientHolder;
import com.alessandro.astages.api.util.AStagesClientUtils;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.Deposit;
import dev.saeta.milf.data.HighlightColorGroup;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFDataMaps;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFRegistryKeys;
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

import java.util.Set;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class HighlightFromData {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {

        Minecraft minecraft = Minecraft.getInstance();
        if(minecraft.level == null || minecraft.screen != null || minecraft.player == null) return;

        HitResult hitResult = minecraft.hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(pos);

            HighlightColorGroup highlightColorGroup = blockState.getBlockHolder().getData(MILFDataMaps.HIGHLIGHT_COLOR_GROUPS);

            if (highlightColorGroup != null && (!highlightColorGroup.requiresItem() || highlightColorGroup.checkItem(minecraft.player.getMainHandItem()))) {

                if(highlightColorGroup.stage().isPresent()){
                    if(checkStages(highlightColorGroup)) HighlightRenderer.setTargetBlock(pos, highlightColorGroup.color(), HighlightRenderer.Sources.DATA_MAP.id);
                } else {
                    HighlightRenderer.setTargetBlock(pos, highlightColorGroup.color(), HighlightRenderer.Sources.DATA_MAP.id);
                }

            }else {
                HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.DATA_MAP.id);
            }
        } else {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.DATA_MAP.id);
        }



    }

    private static boolean checkStages(HighlightColorGroup highlightColorGroup) {
        ClientLevel level = Minecraft.getInstance().level;

        if(level == null) {
            return false;
        }

        Set<String> playerStages = AStagesClientUtils.getStages(AClientHolder.player());

        if(highlightColorGroup.stage().isPresent() && playerStages.contains(highlightColorGroup.stage().get())){
            return true;

        }
        return false;
    }


}
