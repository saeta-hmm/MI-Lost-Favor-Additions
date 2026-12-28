package dev.saeta.milf.recipes.tanning_rack;

import dev.saeta.milf.recipes.SingleInputToolRecipe;
import dev.saeta.milf.registries.MILFRecipeSerializers;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public record TanningRackRecipe(
        SizedIngredient input,
        ItemStack output,
        Ingredient tool
) implements SingleInputToolRecipe {

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MILFRecipeSerializers.TANNING_RACK;
    }

    @Override
    public RecipeType<?> getType() {
        return MILFRecipeTypes.TANNING_RACK;
    }

    public static class Serializer extends SingleInputToolRecipe.Serializer<TanningRackRecipe> {
        public Serializer() {
            super(TanningRackRecipe::new);
        }
    }

}

