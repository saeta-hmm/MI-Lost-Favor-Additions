package dev.saeta.milf.recipes.fire_pit;

import dev.saeta.milf.MILostFavor;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class PitFiringRecipeBuilder implements RecipeBuilder {

    private final SizedIngredient input;
    private final ItemStack output;

    public PitFiringRecipeBuilder(Ingredient input, ItemLike output, int count) {
        this(new SizedIngredient(input, 1), new ItemStack(output, count));
    }

    private PitFiringRecipeBuilder(SizedIngredient input, ItemStack output) {
        this.input = input;
        this.output = output;
    }

    public static PitFiringRecipeBuilder recipe(Ingredient input, ItemLike output){
        return new PitFiringRecipeBuilder(input, output, 1);
    }

    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String groupName) {
        return this;
    }

    @Override
    public Item getResult() {
        return output.getItem();
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        PitFiringRecipe pitFiringRecipe = new PitFiringRecipe(input, output);

        recipeOutput.accept(id, pitFiringRecipe, null);
    }

    @Override
    public void save(RecipeOutput recipeOutput) {
        save(recipeOutput, MILostFavor.locate("pit_firing/" + getDefaultRecipeId(getResult()).getPath()) );
    }

    private ResourceLocation getDefaultRecipeId(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem());
    }
}
