package dev.saeta.milf.recipes.chopping_block;

import dev.saeta.milf.MILostFavor;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class ChoppingBlockRecipeBuilder implements RecipeBuilder {

    private final SizedIngredient input;
    private final ItemStack output;
    private final Ingredient tool;

    public ChoppingBlockRecipeBuilder(Ingredient input, ItemLike output, Ingredient tool, int count) {
        this(new SizedIngredient(input, 1), new ItemStack(output, count), tool);
    }

    private ChoppingBlockRecipeBuilder(SizedIngredient input, ItemStack output, Ingredient tool) {
        this.input = input;
        this.output = output;
        this.tool = tool;
    }

    public static ChoppingBlockRecipeBuilder recipe(Ingredient input, ItemLike output, Ingredient tool){
        return new ChoppingBlockRecipeBuilder(input, output, tool, 1);
    }

    public static ChoppingBlockRecipeBuilder recipe(Ingredient input, ItemLike output, Ingredient tool,  int count){
        return new ChoppingBlockRecipeBuilder(input, output, tool, count);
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
        ChoppingBlockRecipe choppingBlockRecipe = new ChoppingBlockRecipe(input, output, tool);

        recipeOutput.accept(id, choppingBlockRecipe, null);
    }

    @Override
    public void save(RecipeOutput recipeOutput) {
        save(recipeOutput, MILostFavor.locate("chopping_block/" + getDefaultRecipeId(getResult()).getPath()) );
    }

    private ResourceLocation getDefaultRecipeId(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem());
    }
}
