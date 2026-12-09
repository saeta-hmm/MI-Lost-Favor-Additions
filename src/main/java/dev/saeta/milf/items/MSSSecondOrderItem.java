package dev.saeta.milf.items;

import dev.saeta.milf.registries.MILFBlocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class MSSSecondOrderItem extends SwordItem {

    private static final SimpleTier TIER = new SimpleTier(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            1009 * 4,
            4,
            4,
            25,
            () -> Ingredient.of(MILFBlocks.SAETA_PLUSH)
    );

    public MSSSecondOrderItem(Properties properties) {
        super(TIER, properties.attributes(
                SwordItem.createAttributes(TIER, 4, -1)
        ));
    }

}
