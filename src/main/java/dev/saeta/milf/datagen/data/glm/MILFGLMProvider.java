package dev.saeta.milf.datagen.data.glm;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.loot.modifier.AddItemToBlockLootModifier;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.neoforged.neoforge.common.crafting.BlockTagIngredient;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;

import java.util.concurrent.CompletableFuture;

public class MILFGLMProvider extends GlobalLootModifierProvider {
    public MILFGLMProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, MILostFavor.MOD_ID);
    }

    @Override
    protected void start() {
        add(
                "add_plant_fibers_drop",
                new AddItemToBlockLootModifier(new LootItemCondition[]{
                        LootItemRandomChanceCondition.randomChance(0.109f*7).build(),
                        MatchTool.toolMatches(ItemPredicate.Builder.item().of(MILFItemTags.SHARP_THINGIES)).build()
                }, new ItemStack(MILFItems.PLANT_FIBERS.get()), MILFBlockTags.FIBER_PLANTS)
        );


    }
}
