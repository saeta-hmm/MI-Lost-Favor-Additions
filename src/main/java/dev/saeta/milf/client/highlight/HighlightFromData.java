package dev.saeta.milf.client.highlight;

import com.alessandro.astages.api.holder.AClientHolder;
import com.alessandro.astages.api.util.AStagesClientUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.HighlightColorGroup;
import dev.saeta.milf.registries.MILFDataMaps;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.List;
import java.util.Optional;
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

            List<HighlightColorGroup> highlightColorGroups = blockState.getBlockHolder().getData(MILFDataMaps.HIGHLIGHT_COLOR_GROUPS);

            if(highlightColorGroups != null){
                for(HighlightColorGroup highlightColorGroup : highlightColorGroups){
                    if ((!highlightColorGroup.requiresItem() || highlightColorGroup.checkItem(minecraft.player.getMainHandItem())) &&
                            highlightColorGroup.checkState(blockState) &&
                            (!highlightColorGroup.requiresShift() || minecraft.player.isShiftKeyDown())
                    ) {

                        HighlightRenderer.HighlightTarget target = new HighlightRenderer.HighlightTarget(pos, highlightColorGroup.color(), HighlightRenderer.Sources.DATA_MAP.id);

                        highlightColorGroup.tooltipLangKey().ifPresent(tooltipLangKey -> {

                            List<FormattedCharSequence> tooltip = Minecraft.getInstance().font.split(
                                    Component.translatable(tooltipLangKey),
                                    109*2
                            );

                            target.attach(guiGraphics -> {
                                Vec3 screenPos = RenderUtil.projectPosToScreen(pos.getCenter());
                                if(screenPos == null) return;

                                PoseStack poseStack = guiGraphics.pose();
                                poseStack.pushPose();
                                poseStack.translate(screenPos.x, screenPos.y, screenPos.z);

                                guiGraphics.renderTooltip(Minecraft.getInstance().font, tooltip,0,0);

                                poseStack.popPose();
                            });
                        });

                        if(highlightColorGroup.stage().isPresent()){
                            if(checkStages(highlightColorGroup)) {
                                HighlightRenderer.setTarget(target);
                                break;

                            }
                        } else {
                            HighlightRenderer.setTarget(target);
                            break;
                        }


                    }else {
                        HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.DATA_MAP.id);
                    }
                }
            } else {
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
