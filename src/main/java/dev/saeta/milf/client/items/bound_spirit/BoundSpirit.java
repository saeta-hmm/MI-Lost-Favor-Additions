package dev.saeta.milf.client.items.bound_spirit;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.shapeable_blocks.clay.MoldedBlockEntity;
import dev.saeta.milf.client.render_stuff.GenericNumberTextWidget;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;

public class BoundSpirit {

    public final static ResourceLocation ID = MILostFavor.locate("bound_spirit");
    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/bound_spirit_gui.png");
    private final static GenericNumberTextWidget distanceWidget = new GenericNumberTextWidget(0xFF66c7ff).centered().stripDecimalPart();

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker){
        Player player = Minecraft.getInstance().player;
        if(player == null || !player.getMainHandItem().is(MILFItems.BOUND_SPIRIT)) return;
        ItemStack boundSpirit = player.getMainHandItem();
        BlockPos pos = boundSpirit.get(MILFDataComponents.BLOCK_POS);
        if(pos != null && Minecraft.getInstance().level != null && boundSpirit.get(MILFDataComponents.DIMENSION) == Minecraft.getInstance().level.dimension()) {

            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(pos));
            var pose = guiGraphics.pose();

            if (screenPos != null){
                pose.pushPose();

                pose.translate(screenPos.x(), screenPos.y(), 0);

                guiGraphics.renderFakeItem(player.getMainHandItem(), -8, -8);

                pose.popPose();
            }




            int selectedSlot = player.getInventory().selected;

            pose.pushPose();

            pose.translate(
                    (float) guiGraphics.guiWidth() / 2 - 90 + selectedSlot* 20 + 2 - 24,
                    guiGraphics.guiHeight() - 16 - 3 - 14,
                    200 * 15
            );

            guiGraphics.blit(GUI_TEXTURE, 0,0,64,32,0,0, 64, 32, 64, 32);

            pose.translate(32.5, 5, 0);

            distanceWidget.render(
                    0,
                    0,
                    guiGraphics,
                    deltaTracker.getGameTimeDeltaPartialTick(true),
                    Math.sqrt(player.distanceToSqr(pos.getCenter()))
            );

            pose.popPose();


        }
    }
}
