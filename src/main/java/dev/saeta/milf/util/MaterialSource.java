package dev.saeta.milf.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public interface MaterialSource {

    int count(Ingredient wanted, int limit);

    List<ItemStack> take(Ingredient wanted, int amount);

    void giveBack(ItemStack stack);
}
