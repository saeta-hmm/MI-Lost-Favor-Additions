package dev.saeta.milf.items.tools;

import dev.saeta.milf.registries.MILFBlockTags;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;


public class MILFSawItem extends DiggerItem {

    public MILFSawItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, MILFBlockTags.MINEABLE_WITH_SAW, properties.attributes(
                DiggerItem.createAttributes(tier, attackDamage, -2.7f)
        ));
    }
}
