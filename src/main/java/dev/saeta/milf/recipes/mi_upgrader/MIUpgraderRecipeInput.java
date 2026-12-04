package dev.saeta.milf.recipes.mi_upgrader;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.ArrayList;

public record MIUpgraderRecipeInput (
        ItemStack inputBlock
) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {

        return inputBlock;

    }

    @Override
    public int size() {
        return 1;
    }

}
