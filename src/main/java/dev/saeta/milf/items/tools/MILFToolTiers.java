package dev.saeta.milf.items.tools;

import aztech.modern_industrialization.materials.MIMaterials;
import aztech.modern_industrialization.materials.part.PartKey;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class MILFToolTiers {

    public static final SimpleTier SHARP_FLINT = new SimpleTier(
            BlockTags.INCORRECT_FOR_STONE_TOOL,
            63,
            2.5f,
            1,
            15,
            () -> Ingredient.of(Items.FLINT)
    );

    public static final SimpleTier FLINT = new SimpleTier(
            BlockTags.INCORRECT_FOR_STONE_TOOL,
            109,
            4.5f,
            2,
            15,
            () -> Ingredient.of(Items.FLINT)
    );

    public static final SimpleTier STONE = new SimpleTier(
            BlockTags.INCORRECT_FOR_STONE_TOOL,
            109,
            5f,
            2,
            15,
            () -> Ingredient.of(MILFItems.PEBBLE)
    );

    public static final SimpleTier LEAD = new SimpleTier(
            BlockTags.INCORRECT_FOR_GOLD_TOOL,
            331,
            5.5f,
            2.5f,
            15,
            () -> Ingredient.of(MIMaterials.LEAD.getPart(new PartKey("ingot")))
    );

    public static final SimpleTier BRONZE = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            109 * 5,
            6,
            3,
            15,
            () -> Ingredient.of(MIMaterials.BRONZE.getPart(new PartKey("ingot")))
    );

}
