package dev.saeta.milf.recipes.crafting;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

public class ToolDamageShapedRecipeBuilder extends ShapedRecipeBuilder {
    public ToolDamageShapedRecipeBuilder(RecipeCategory category, ItemLike result, int count) {
        super(category, result, count);
    }

    public static ToolDamageShapedRecipeBuilder shaped(RecipeCategory category, ItemLike result) {
        return shaped(category, result, 1);
    }

    public static ToolDamageShapedRecipeBuilder shaped(RecipeCategory category, ItemLike result, int count) {
        return new ToolDamageShapedRecipeBuilder(category, result, count);
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        super.save(new RecipeOutput() {
            @Override
            public Advancement.Builder advancement() {
                return recipeOutput.advancement();
            }

            @Override
            public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
                recipeOutput.accept(id, new ToolDamageShapedRecipe((ShapedRecipe) recipe), advancement, conditions);
            }

            @Override
            public void accept(ResourceLocation location, Recipe<?> recipe, @org.jspecify.annotations.Nullable AdvancementHolder advancement) {
                recipeOutput.accept(id, new ToolDamageShapedRecipe((ShapedRecipe) recipe), advancement);
            }
        }, id);
    }
}
