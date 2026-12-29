package dev.saeta.milf.items.tools;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;


public class MILFHammerItem extends DiggerItem {

    public MILFHammerItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, BlockTags.MINEABLE_WITH_PICKAXE, properties.attributes(
                DiggerItem.createAttributes(tier, attackDamage, -3.2f)
        ));
    }
}
