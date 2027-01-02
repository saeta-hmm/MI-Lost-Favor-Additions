package dev.saeta.milf.recipes.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.neoforged.neoforge.common.Tags;

public interface ToolDamageRecipe {
    default NonNullList<ItemStack> getRemainingTools(NonNullList<ItemStack> remainingItems, CraftingInput input){
        for (int i = 0; i < remainingItems.size(); i++) {
            ItemStack stack = input.getItem(i);

            if(stack.has(DataComponents.UNBREAKABLE)){
                remainingItems.set(i, stack.copy());
                continue;
            }

            if (stack.isDamageableItem()) {
                ItemStack damagedStack = stack.copy();
                damagedStack.setDamageValue(damagedStack.getDamageValue() + 1);

                if (damagedStack.getDamageValue() < damagedStack.getMaxDamage()) {
                    remainingItems.set(i, damagedStack);
                } else {
                    remainingItems.set(i, ItemStack.EMPTY);
                }

            } else if (stack.is(Tags.Items.TOOLS)) {
                remainingItems.set(i, stack.copy());
            }
        }
        return remainingItems;
    }

}
