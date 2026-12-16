package dev.saeta.milf.compat.emi.recipes;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.saeta.milf.compat.emi.MILFEmiRecipeCategories;
import dev.saeta.milf.compat.emi.widgets.*;
import dev.saeta.milf.recipes.basin.StoneBasinRecipe;
import dev.saeta.milf.recipes.crafting_platform.CraftingPlatformRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CraftingPlatformEmiRecipe implements EmiRecipe {

    public final List<Ingredient> ingredients;
    public final ItemStack result;
    public final Ingredient tool;
    public final ResourceLocation id;


    public CraftingPlatformEmiRecipe(RecipeHolder<CraftingPlatformRecipe> holder){
        CraftingPlatformRecipe craftingPlatformRecipe = holder.value();

        this.ingredients = craftingPlatformRecipe.ingredients();
        this.result = craftingPlatformRecipe.result();
        this.tool = craftingPlatformRecipe.tool();

        this.id = holder.id();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return MILFEmiRecipeCategories.CRAFTING_PLATFORM;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }



    @Override
    public List<EmiIngredient> getInputs() {
        return new ArrayList<>(new ArrayList<>(ingredients.stream().map(EmiIngredient::of).toList()));
    }

    @Override
    public List<EmiStack> getOutputs() {
        List<EmiStack> outputs = new ArrayList<>();
        outputs.add(EmiStack.of(result));
        return outputs;
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        return new ArrayList<>(List.of(EmiIngredient.of(tool)));
    }

    @Override
    public int getDisplayWidth() {
        return 144;
    }

    @Override
    public int getDisplayHeight() {
        return 124;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {

        widgets.add(new MILFEmiTextureWidget(EmiTexture.CRAFTING_PLATFORM, 0, 40));

        for (int y = 0; y < 3; y++) {
            int layerOriginY = 77 - (y * 38);

            for (int depth = 0; depth <= 4; depth++) {
                for (int x = 0; x < 3; x++) {
                    for (int z = 0; z < 3; z++) {
                        int rotX = z;
                        int rotZ = 2 - x;

                        if (rotX + rotZ != depth) continue;

                        int index = x + z * 3 + y * 9;
                        EmiIngredient ingredient = EmiIngredient.of(ingredients.get(index));

                        if (ingredient.isEmpty()) continue;

                        int slotX = 24 + (rotX - rotZ) * 10;
                        int slotY = layerOriginY + (rotX + rotZ) * 5;

                        int zOffset = y * 10 + depth * 10;

                        widgets.add(new CraftingPlatformSlotWidget(ingredient, slotX, slotY, zOffset));
                    }
                }
            }
        }

        widgets.add(new MILFEmiTextureWidget(EmiTexture.CRAFTING_PLATFORM_OVERLAY, 0, 40));

        widgets.add(new MILFEmiSlotWidget(getOutputs().get(0), 52,101){
            @Override
            public boolean shouldDrawSlotHighlight(int mouseX, int mouseY) {
                return false;
            }
        }.recipeContext(this));

        widgets.add(new CraftingPlatformGridWidget(getInputs(), 80-8, 0));

        widgets.add(new MILFEmiSlotWidget(getCatalysts().get(0), 79,47 + 40));

    }

}
