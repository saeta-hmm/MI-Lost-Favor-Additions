package dev.saeta.milf.compat.emi.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.emi.emi.api.stack.EmiIngredient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

import java.util.List;

public class CraftingPlatformSlotWidget extends MILFEmiSlotWidget {

    public final int zOffset;
    public boolean isMissing = false;

    public CraftingPlatformSlotWidget(EmiIngredient stack, int x, int y, int zOffset) {
        super(stack, x, y);
        this.zOffset = zOffset;
    }

    @Override
    public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        draw.pose().pushPose();
        draw.pose().translate(0, 0, zOffset);
        super.render(draw, mouseX, mouseY, delta);
        draw.pose().popPose();

        isMissing = false;
    }


    @Override
    public boolean shouldDrawSlotHighlight(int mouseX, int mouseY) {
        return false;
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        return List.of();
    }

    @Override
    public void drawStack(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        if (isMissing) {
            RenderSystem.setShaderColor(0.95f, 0.22f, 0.22f, 1f);
            stack.render(draw, x, y, delta, EmiIngredient.RENDER_ICON);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        } else {
            stack.render(draw, x, y, delta, EmiIngredient.RENDER_ICON);

        }
    }

}
