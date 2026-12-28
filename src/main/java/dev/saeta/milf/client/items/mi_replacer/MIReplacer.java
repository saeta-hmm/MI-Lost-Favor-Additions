package dev.saeta.milf.client.items.mi_replacer;

import dev.saeta.handbaglib.util.CommonUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.client.rendering.BlockActionPanel;
import dev.saeta.handbaglib.client.rendering.GenericNumberTextWidget;
import dev.saeta.milf.items.MIReplacerItem;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MIReplacer {

    public final static ResourceLocation ID = MILostFavor.locate("mi_replacer_overlay");

    private final static BlockActionPanel PANEL = new BlockActionPanel(
            MILostFavor.locate("textures/gui/mi_replacer_gui.png"),
            MILostFavor.locate("textures/gui/mi_replacer_gui_f.png")
    );

    private final static GenericNumberTextWidget blocksCountWidget = new GenericNumberTextWidget(0xFFbeaddf).centered().stripDecimalPart();

    private static BlockPos lastTargetedBlockPos = null;
    private static Block lastTargetedBlock = null;
    private static BlockPos[] currentlyConnectedBlocks = new BlockPos[0];

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || !minecraft.player.getMainHandItem().is(MILFItems.MI_REPLACER)) {
            clearTarget();
            return;
        }

        BlockPos pos = BlockActionPanel.getTargetedPos(state -> state.is(MILFBlockTags.MI_REPLACER_BLOCKS));
        if (pos == null) {
            clearTarget();
            return;
        }

        ItemStack offhand = minecraft.player.getOffhandItem();
        BlockState blockState = minecraft.level.getBlockState(pos);

        if (MIReplacerItem.getReplacement(blockState, offhand).isEmpty()) {
            clearTarget();
            return;
        }

        if (!pos.equals(lastTargetedBlockPos) || blockState.getBlock() != lastTargetedBlock) {
            lastTargetedBlockPos = pos;
            lastTargetedBlock = blockState.getBlock();
            currentlyConnectedBlocks = CommonUtil.getConnectedBlocks(minecraft.level, pos, MIReplacerItem.MAX_CONNECTED_BLOCKS);
        }

        HighlightRenderer.setTargetBlocks(currentlyConnectedBlocks, 0xbeaddf, HighlightRenderer.Sources.MI_REPLACER.id);

        PANEL.render(guiGraphics, pos, blockState, offhand, graphics -> {
            graphics.pose().pushPose();
            graphics.pose().translate(55 + 12 + 8, 6 + 12 + 6, 0);
            blocksCountWidget.render(0, 0, graphics, deltaTracker.getGameTimeDeltaPartialTick(true), currentlyConnectedBlocks.length);
            graphics.pose().popPose();
        });
    }

    private static void clearTarget() {
        lastTargetedBlockPos = null;
        HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MI_REPLACER.id);
    }
}
