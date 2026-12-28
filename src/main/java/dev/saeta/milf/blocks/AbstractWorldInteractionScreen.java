package dev.saeta.milf.blocks;

import dev.saeta.milf.client.blocks.world_interaction.AbstractWorldInteractionScreenController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractWorldInteractionScreen<T extends AbstractWorldInteractionScreenHandler<?>> extends AbstractContainerScreen<T> {
    public AbstractWorldInteractionScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {

    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {

    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

    }

    public Vec3 getCameraTargetPos() {
        BlockPos blockPos = getMenu().getBlockEntity().getBlockPos();
        return blockPos.getCenter();
    }

    public abstract AbstractWorldInteractionScreenController<?> getWorldInteractionScreenController();
}
