package dev.saeta.milf.compat.emi.widgets;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.TextureWidget;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

import java.util.ArrayList;
import java.util.List;

public class CraftingPlatformGridWidget extends MILFEmiTextureWidget {

    private int layer = 1;

    private final List<EmiIngredient> emiIngredients;
    private List<MILFEmiSlotWidget> gridSlots;
    private final NumberTextWidget layerNumberWidget;

    public CraftingPlatformGridWidget(List<EmiIngredient> emiIngredients, int x, int y) {
        super(EmiTexture.CRAFTING_PLATFORM_GRID, x, y);
        this.emiIngredients = emiIngredients;

        updateGridSlots();

        this.layerNumberWidget = new NumberTextWidget(x+5,y+29,0xFF6b6649, () -> layer);
    }

    private void updateGridSlots() {
        List<MILFEmiSlotWidget> newGridSlots = new ArrayList<>();
        for (int i = 0 ; i < 9; i++) {
            newGridSlots.add(new MILFEmiSlotWidget(emiIngredients.get(i +(9* (layer - 1))), 5+8+x+18*(i%3), 5+y+18*(i/3)));
        }

        this.gridSlots = newGridSlots;
    }

    @Override
    public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        super.render(draw, mouseX, mouseY, delta);
        for (MILFEmiSlotWidget widget : gridSlots) {
            widget.render(draw, mouseX, mouseY, delta);
        }
        layerNumberWidget.render(draw, mouseX, mouseY, delta);
    }

    private boolean isMouseOverUpButton(int mouseX, int mouseY){
        return mouseX >= getBounds().x() && mouseX <= getBounds().x() + 10 && mouseY >= getBounds().y() + 20 && mouseY <= getBounds().y() + 20 + 5;
    }

    private boolean isMouseOverDownButton(int mouseX, int mouseY){
        return mouseX >= getBounds().x() && mouseX <= getBounds().x() + 10 && mouseY >= getBounds().y() + 38 && mouseY <= getBounds().y() + 38 + 5;
    }



    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {

        if(isMouseOverUpButton(mouseX, mouseY)) {
            if(layer < 3){
                layer++;
                updateGridSlots();
                return true;
            }
        }

        if(isMouseOverDownButton(mouseX, mouseY)) {
            if(layer > 1){
                layer--;
                updateGridSlots();
                return true;
            }
        }

        for (MILFEmiSlotWidget widget : gridSlots) {
            if(widget.getBounds().contains(mouseX, mouseY)) {
                return widget.mouseClicked(mouseX, mouseY, button);
            }

        }
        return false;
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        for (MILFEmiSlotWidget widget : gridSlots) {
            if(widget.getBounds().contains(mouseX, mouseY)) {
                return widget.getTooltip(mouseX, mouseY);
            }

        }
        return super.getTooltip(mouseX, mouseY);
    }
}
