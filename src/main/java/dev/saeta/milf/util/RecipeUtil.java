package dev.saeta.milf.util;

import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class RecipeUtil {

    public static <I extends RecipeInput, T extends Recipe<I>> Stream<RecipeHolder<T>> getAllRecipes(Level level, RecipeType<T> recipeType){
        if(level == null) return Stream.empty();
        return level.getRecipeManager().getAllRecipesFor(recipeType).stream();
    }

    public static <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getValidRecipe(Level level, RecipeType<T> recipeType, I recipeInput){
        if (level == null) return Optional.empty();

        return getAllRecipes(level, recipeType).filter(holder -> holder.value().matches(recipeInput, level)).findFirst();
    }

    public static boolean checkIngredients(List<ItemStack> toCheck, List<SizedIngredient> ingredients){

        for (SizedIngredient sizedIngredient : ingredients) {
            boolean hasStack = false;
            for (ItemStack stack : toCheck) {

                if (!stack.isEmpty() && sizedIngredient.test(stack)) {
                    hasStack = true;
                    break;
                }
            }
            if(!hasStack){ return false; }
        }

        return true;
    }

    public static boolean checkIngredients(Inventory inventory, List<SizedIngredient> ingredients){

        List<ItemStack> inventoryItems = new ArrayList<>();
        for (ItemStack stack : inventory.items) {
            if (!stack.isEmpty()) {
                inventoryItems.add(stack.copy());
            }
        }

        return checkIngredients(inventoryItems, ingredients);
    }

}
