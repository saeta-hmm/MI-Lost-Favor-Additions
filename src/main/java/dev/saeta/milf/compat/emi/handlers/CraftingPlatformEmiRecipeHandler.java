package dev.saeta.milf.compat.emi.handlers;

import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Widget;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformScreenHandler;
import dev.saeta.milf.compat.emi.MILFEmiRecipeCategories;
import dev.saeta.milf.compat.emi.widgets.CraftingPlatformSlotWidget;
import dev.saeta.milf.networking.payloads.FillCraftingPlatformPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CraftingPlatformEmiRecipeHandler implements EmiRecipeHandler<CraftingPlatformScreenHandler> {
    @Override
    public EmiPlayerInventory getInventory(AbstractContainerScreen<CraftingPlatformScreenHandler> screen) {
        ArrayList<EmiStack> all = new ArrayList<>();

        for (Slot slot : screen.getMenu().slots) {
            if (slot.hasItem()) {
                all.add(EmiStack.of(slot.getItem()));
            }
        }

        CraftingPlatformBlockEntity platform = screen.getMenu().getBlockEntity();
        for (int i = 0; i < platform.getContainerSize(); i++) {
            ItemStack stack = platform.getItem(i);
            if (!stack.isEmpty()) {
                all.add(EmiStack.of(stack));
            }
        }

        return new EmiPlayerInventory(all);

    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return recipe.getCategory().equals(MILFEmiRecipeCategories.CRAFTING_PLATFORM);
    }

    @Override
    public boolean canCraft(EmiRecipe recipe, EmiCraftContext<CraftingPlatformScreenHandler> context) {
        return context.getInventory().canCraft(recipe);
    }

    @Override
    public boolean craft(EmiRecipe recipe, EmiCraftContext<CraftingPlatformScreenHandler> context) {
        AbstractContainerScreen<CraftingPlatformScreenHandler> screen = context.getScreen();
        CraftingPlatformBlockEntity craftingPlatformBlockEntity = screen.getMenu().getBlockEntity();

        craftingPlatformBlockEntity.setClientSpinDegrees(360f);
        PacketDistributor.sendToServer(new FillCraftingPlatformPayload(
                craftingPlatformBlockEntity.getBlockPos(),
                recipe.getId()
        ));

        Minecraft.getInstance().setScreen(screen);
        return true;
    }

    @Override
    public void render(EmiRecipe recipe, EmiCraftContext<CraftingPlatformScreenHandler> context, List<Widget> widgets, GuiGraphics draw) {

        Map<EmiStack, Long> stackToAmountMap = new HashMap<>();

        for (Map.Entry<EmiStack, EmiStack> entry : context.getInventory().inventory.entrySet()) {
            stackToAmountMap.merge(entry.getKey(), entry.getValue().getAmount(), Long::sum);
        }

        for (Widget widget : widgets) {
            if (widget instanceof CraftingPlatformSlotWidget slotWidget) {
                EmiIngredient ingredient = slotWidget.getStack();
                if (ingredient.isEmpty()) continue;

                if (!checkAndReduceAmount(ingredient, stackToAmountMap)) {
                    slotWidget.isMissing = true;
                    slotWidget.render(draw, 0, 0, 0);
                }
            }
        }
    }

    private boolean checkAndReduceAmount(EmiIngredient ingredient, Map<EmiStack, Long> stackToAmountMap) {

        for (EmiStack validStack : ingredient.getEmiStacks()) {
            for (Map.Entry<EmiStack, Long> entry : stackToAmountMap.entrySet()) {
                if (entry.getValue() > 0 && entry.getKey().isEqual(validStack)) {
                    entry.setValue(entry.getValue() - 1);
                    return true;
                }
            }
        }
        return false;
    }
}
