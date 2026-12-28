package dev.saeta.milf.client.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class BlockActionPanel {

    private static final float ITEM_SCALE = 2.5f;
    private static final int PANEL_WIDTH = 148;
    private static final int PANEL_HEIGHT = 52;
    private static final int POINTER_SIZE = 18;
    private static final int POINTER_OFFSET = 5;

    private final ResourceLocation panelTexture;
    private final ResourceLocation pointerTexture;

    public BlockActionPanel(ResourceLocation panelTexture, ResourceLocation pointerTexture) {
        this.panelTexture = panelTexture;
        this.pointerTexture = pointerTexture;
    }

    public static BlockPos getTargetedPos(Predicate<BlockState> filter) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null) return null;

        if (minecraft.hitResult instanceof BlockHitResult hit && hit.getType() != HitResult.Type.MISS) {
            BlockPos pos = hit.getBlockPos();

            if (filter.test(minecraft.level.getBlockState(pos))) return pos;
        }

        return null;
    }

    public void render(GuiGraphics guiGraphics, BlockPos blockPos, BlockState blockState, ItemStack result, Consumer<GuiGraphics> middle) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;

        AABB aabb = blockState.getShape(level, blockPos).bounds().move(blockPos);

        double[][] corners = new double[][]{
                {aabb.minX, aabb.minY, aabb.minZ}, {aabb.maxX, aabb.minY, aabb.minZ},
                {aabb.maxX, aabb.minY, aabb.maxZ}, {aabb.minX, aabb.minY, aabb.maxZ},
                {aabb.minX, aabb.maxY, aabb.minZ}, {aabb.maxX, aabb.maxY, aabb.minZ},
                {aabb.maxX, aabb.maxY, aabb.maxZ}, {aabb.minX, aabb.maxY, aabb.maxZ}
        };

        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        boolean anyValid = false;

        for (double[] corner : corners) {
            Vec3 screenCorner = RenderUtil.projectPosToScreen(new Vec3(corner[0], corner[1], corner[2]));

            if (screenCorner != null) {
                anyValid = true;
                if (screenCorner.x > maxX) maxX = screenCorner.x;
                if (screenCorner.y < minY) minY = screenCorner.y;
            }
        }

        if (!anyValid) return;

        Vec3 screenBlockCenter = RenderUtil.projectPosToScreen(aabb.getCenter());

        if (screenBlockCenter == null) return;

        double baseX = maxX + minecraft.getWindow().getGuiScaledWidth() / 65f;
        double baseY = minY - PANEL_HEIGHT - minecraft.getWindow().getGuiScaledHeight() / 12f;

        PoseStack pose = guiGraphics.pose();

        pose.pushPose();
        pose.translate(baseX, baseY, 0);

        pose.pushPose();
        pose.translate(0, PANEL_HEIGHT, 0);
        double angle = RenderUtil.toPolar(screenBlockCenter, new Vec3(baseX, baseY + PANEL_HEIGHT, 0));
        pose.mulPose(Axis.ZP.rotation((float) (Math.PI * 1.5 + angle)));
        pose.translate(-POINTER_SIZE / 2f, POINTER_OFFSET, 0);
        guiGraphics.blit(pointerTexture, 0, 0, POINTER_SIZE, POINTER_SIZE, 0, 0, POINTER_SIZE, POINTER_SIZE, POINTER_SIZE, POINTER_SIZE);
        pose.popPose();

        guiGraphics.blit(panelTexture, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);

        renderScaledItem(guiGraphics, new ItemStack(blockState.getBlock().asItem()), 6);
        renderScaledItem(guiGraphics, result, 102);

        middle.accept(guiGraphics);

        pose.popPose();
    }

    private static void renderScaledItem(GuiGraphics guiGraphics, ItemStack stack, int x) {
        PoseStack pose = guiGraphics.pose();

        pose.pushPose();
        pose.translate(x, 6, 0);
        pose.scale(ITEM_SCALE, ITEM_SCALE, 1);
        guiGraphics.renderFakeItem(stack, 0, 0);
        pose.popPose();
    }
}
