package dev.saeta.milf.recipes.chopping_block;

import dev.saeta.milf.recipes.SingleInputToolRecipe;
import dev.saeta.milf.registries.MILFRecipeSerializers;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public record ChoppingBlockRecipe(
        SizedIngredient input,
        ItemStack output,
        Ingredient tool
) implements SingleInputToolRecipe {

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MILFRecipeSerializers.CHOPPING_BLOCK;
    }

    @Override
    public RecipeType<?> getType() {
        return MILFRecipeTypes.CHOPPING_BLOCK;
    }

    public static class Serializer extends SingleInputToolRecipe.Serializer<ChoppingBlockRecipe> {
        public Serializer() {
            super(ChoppingBlockRecipe::new);
        }
    }

}
