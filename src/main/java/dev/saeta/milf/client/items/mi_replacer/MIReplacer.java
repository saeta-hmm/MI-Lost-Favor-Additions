package dev.saeta.milf.client.items.mi_replacer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.client.render_stuff.GenericNumberTextWidget;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashSet;
import java.util.LinkedList;

import static dev.saeta.milf.util.CommonUtil.getConnectedBlocks;

public class MIReplacer {

    public final static ResourceLocation ID = MILostFavor.locate("mi_replacer_overlay");
    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/mi_replacer_gui.png");
    private final static ResourceLocation GUI_F_TEXTURE = MILostFavor.locate("textures/gui/mi_replacer_gui_f.png");

    private final static float UPGRADABLE_SCALE = 2.5f;
    private final static int TOOLTIP_HEIGHT = 52;

    private static BlockPos lastTargetedBlockPos = null;
    private static BlockPos[] currentlyConnectedBlocks;

    private final static GenericNumberTextWidget blocksCountWidget = new GenericNumberTextWidget(0xFFbeaddf).centered().stripDecimalPart();


    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker){
        if(Minecraft.getInstance().player == null || !Minecraft.getInstance().player.getMainHandItem().is(MILFItems.MI_REPLACER)) {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MIReplacer.id);
            return;
        }
        BlockPos pos = getUpgradablePos();
        if(pos != null) {

            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(pos));

            if (screenPos == null) return;

            var upgradesTo = Minecraft.getInstance().player.getOffhandItem();
            if(upgradesTo.isEmpty() || !(upgradesTo.getItem() instanceof BlockItem blockItem) ){
                return;
            }

            if(!blockItem.getBlock().defaultBlockState().is(MILFBlockTags.MI_REPLACER_BLOCKS)) return;


            BlockState blockState = Minecraft.getInstance().level.getBlockState(pos);

            if(!pos.equals(lastTargetedBlockPos)){
                lastTargetedBlockPos = pos;

                currentlyConnectedBlocks = getConnectedBlocks(Minecraft.getInstance().level, pos, 109*5);
            }

            HighlightRenderer.setTargetBlocks(currentlyConnectedBlocks, 0xbeaddf, HighlightRenderer.Sources.MIReplacer.id);

            renderOutput(guiGraphics, deltaTracker, screenPos, blockState, pos);



        } else {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MIReplacer.id);
        }
    }

    private static void renderOutput(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Vec3 screenPos, BlockState blockState, BlockPos blockPos) {

        ClientLevel clientLevel = Minecraft.getInstance().level;

        VoxelShape shape = blockState.getShape(clientLevel, blockPos);
        AABB aabb = shape.bounds().move(blockPos);

        var upgradesTo = Minecraft.getInstance().player.getOffhandItem();

        double[][] corners = new double[][]{
                {aabb.minX, aabb.minY, aabb.minZ}, {aabb.maxX, aabb.minY, aabb.minZ},
                {aabb.maxX, aabb.minY, aabb.maxZ}, {aabb.minX, aabb.minY, aabb.maxZ},
                {aabb.minX, aabb.maxY, aabb.minZ}, {aabb.maxX, aabb.maxY, aabb.minZ},
                {aabb.maxX, aabb.maxY, aabb.maxZ}, {aabb.minX, aabb.maxY, aabb.maxZ}
        };

        Vec3 blockCenter = new Vec3(
                (aabb.minX + aabb.maxX) / 2,
                (aabb.minY + aabb.maxY) / 2,
                (aabb.minZ + aabb.maxZ) / 2
        );

        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        boolean anyValid = false;
        for(var corner : corners) {
            Vec3 pos = new Vec3(corner[0], corner[1], corner[2]);
            Vec3 screenCoordinates = RenderUtil.projectPosToScreen(pos);
            if(screenCoordinates != null) {
                anyValid = true;
                if(screenCoordinates.x > maxX) maxX = screenCoordinates.x;
                if(screenCoordinates.y < minY) minY = screenCoordinates.y;
            }
        }

        if(!anyValid) {
            return;
        }

        Vec3 screenBlockCenter = RenderUtil.projectPosToScreen(blockCenter);

        if(screenBlockCenter == null) return;

        double offsetX = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 65f;
        double offsetY = -TOOLTIP_HEIGHT - Minecraft.getInstance().getWindow().getGuiScaledHeight() / 12f;
        double pointerOffset = 5;

        double baseX = (maxX + offsetX);
        double baseY = (minY + offsetY);

        PoseStack pose = guiGraphics.pose();

        pose.pushPose();
        pose.translate(baseX, baseY, 0);

        pose.pushPose();
        pose.translate(0, TOOLTIP_HEIGHT, 0);

        double angle = RenderUtil.toPolar(screenBlockCenter, new Vec3(baseX, baseY+ TOOLTIP_HEIGHT, 0));

        pose.mulPose(Axis.ZP.rotation((float) (Math.PI * 1.5 + angle)));
        pose.translate(-9, pointerOffset, 0);

        guiGraphics.blit(GUI_F_TEXTURE, 0,0,18,18,0,0, 18, 18, 18, 18);
        pose.popPose();

        guiGraphics.blit(GUI_TEXTURE, 0,0,148,52,0,0, 148, 52, 148, 52);


        pose.pushPose();
        pose.translate(6, 6, 0);
        pose.scale(UPGRADABLE_SCALE, UPGRADABLE_SCALE, 1);
        ItemStack blockToUpgrade = new ItemStack(blockState.getBlock().asItem());
        guiGraphics.renderFakeItem(blockToUpgrade, 0, 0);
        pose.popPose();


        pose.pushPose();

        pose.translate(55 + 12 + 8, 6 + 12 + 6, 0);

        blocksCountWidget.render(0,0,guiGraphics,deltaTracker.getGameTimeDeltaPartialTick(true), currentlyConnectedBlocks.length);
        pose.popPose();

        pose.pushPose();
        pose.translate(102, 6, 0);
        pose.scale(UPGRADABLE_SCALE, UPGRADABLE_SCALE, 1);
        guiGraphics.renderFakeItem(upgradesTo, 0, 0);

        pose.popPose();

        pose.popPose();


    }

    private static BlockPos getUpgradablePos(){
        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.level == null || minecraft.player == null || minecraft.screen != null ) return null;

        HitResult hitResult = minecraft.hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(pos);

            if (blockState.is(MILFBlockTags.MI_REPLACER_BLOCKS)) {
                return pos;
            }
        }

        return null;
    }
}
