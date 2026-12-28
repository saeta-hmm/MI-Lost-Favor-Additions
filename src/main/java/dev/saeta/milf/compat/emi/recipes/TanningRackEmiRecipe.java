package dev.saeta.milf.compat.emi.recipes;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.saeta.milf.compat.emi.MILFEmiRecipeCategories;
import dev.saeta.milf.compat.emi.widgets.EmiTexture;
import dev.saeta.milf.compat.emi.widgets.MILFEmiSlotWidget;
import dev.saeta.milf.compat.emi.widgets.MILFEmiTextureWidget;
import dev.saeta.milf.recipes.tanning_rack.TanningRackRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TanningRackEmiRecipe implements EmiRecipe {

    public final SizedIngredient input;
    public final ItemStack output;
    public final ResourceLocation id;
    private final Ingredient tool;

    public TanningRackEmiRecipe(RecipeHolder<TanningRackRecipe> holder) {
        TanningRackRecipe tanningRackRecipe = holder.value();
        this.input = tanningRackRecipe.input();

        this.output = tanningRackRecipe.output();
        this.tool = tanningRackRecipe.tool();

        this.id = holder.id();
    }


    @Override
    public EmiRecipeCategory getCategory() {
        return MILFEmiRecipeCategories.TANNING_RACK;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        List<EmiIngredient> inputs = new ArrayList<>();
        inputs.add(EmiIngredient.of(input.ingredient()).setAmount(input.count()));
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        List<EmiStack> outputs = new ArrayList<>();
        outputs.add(EmiStack.of(output));
        return outputs;
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        List<EmiIngredient> catalysts = new ArrayList<>();
        catalysts.add(EmiIngredient.of(tool));
        return catalysts;
    }

    @Override
    public int getDisplayWidth() {
        return 144;
    }

    @Override
    public int getDisplayHeight() {
        return 64;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {

        widgets.add(new MILFEmiTextureWidget(EmiTexture.TANNING_RACK, 0, 0));

        widgets.add(new MILFEmiSlotWidget(getInputs().get(0), 23, 24));

        widgets.add(new MILFEmiSlotWidget(getCatalysts().get(0), 63, 11));

        widgets.add(new MILFEmiSlotWidget(getOutputs().get(0), 103, 24).recipeContext(this));

    }
}
