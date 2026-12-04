package dev.saeta.milf.compat.emi.recipes;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.saeta.milf.compat.emi.MILFEmiRecipeCategories;
import dev.saeta.milf.compat.emi.widgets.EmiSlot;
import dev.saeta.milf.compat.emi.widgets.EmiTexture;
import dev.saeta.milf.compat.emi.widgets.MILFEmiSlotWidget;
import dev.saeta.milf.compat.emi.widgets.MILFEmiTextureWidget;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipe;
import dev.saeta.milf.recipes.world.ChiselHitRecipe;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MIUpgraderEmiRecipe implements EmiRecipe {


    public final Ingredient inputBlock;
    public final ItemStack outputBlock;
    public final List<SizedIngredient> upgradeMaterials;

    public final ResourceLocation id;


    public MIUpgraderEmiRecipe(RecipeHolder<MIUpgraderRecipe> holder) {
        MIUpgraderRecipe pitFiringRecipe = holder.value();
        this.inputBlock = pitFiringRecipe.inputBlock();

        this.outputBlock = pitFiringRecipe.outputBlock();

        this.upgradeMaterials = pitFiringRecipe.upgradeMaterials();
        this.id = holder.id();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return MILFEmiRecipeCategories.MI_UPGRADER;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        List<EmiIngredient> inputs = new ArrayList<>();
        inputs.add(EmiIngredient.of(inputBlock).setAmount(1));
        for(SizedIngredient ingredient : upgradeMaterials) {
            inputs.add(EmiIngredient.of(ingredient.ingredient()).setAmount(ingredient.count()));
        }
        return inputs;
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        List<EmiIngredient> catalysts = new ArrayList<>();

        catalysts.add(EmiStack.of(MILFItems.MI_UPGRADER.get().asItem()));

        return catalysts;
    }

    @Override
    public List<EmiStack> getOutputs() {
        List<EmiStack> outputs = new ArrayList<>();
        outputs.add(EmiStack.of(outputBlock));
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return 151;
    }

    @Override
    public int getDisplayHeight() {
        return 80;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {

        widgets.add(new MILFEmiTextureWidget(EmiTexture.MI_UPGRADER, 0, 0));

        //widgets.add(new MILFEmiSlotWidget(getCatalysts().get(1), 8,8, EmiSlot.STONE).drawBack(false).catalyst(true));

        widgets.add(new MILFEmiSlotWidget(getInputs().get(0), 10,58, EmiSlot.STONE).drawBack(false));

        int size = getInputs().size();

        if(size >= 5){
            widgets.add(new MILFEmiSlotWidget(getInputs().get(4), 49,36, EmiSlot.STONE).drawBack(false));
        }
        if(size >= 4){
            widgets.add(new MILFEmiSlotWidget(getInputs().get(3), 32,19, EmiSlot.STONE).drawBack(false));
        }
        if(size >= 3){
            widgets.add(new MILFEmiSlotWidget(getInputs().get(2), 49,19, EmiSlot.STONE).drawBack(false));
        }
        if(size >= 2){
            widgets.add(new MILFEmiSlotWidget(getInputs().get(1), 32,36, EmiSlot.STONE).drawBack(false));
        }

        widgets.add(new MILFEmiSlotWidget(getOutputs().get(0), 123,3, EmiSlot.STONE).recipeContext(this).drawBack(false));


    }

}
