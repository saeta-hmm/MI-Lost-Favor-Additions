package dev.saeta.milf.items.tools;

import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

public class MILFHoeItem extends HoeItem {
    public MILFHoeItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, properties.attributes(
                HoeItem.createAttributes(tier, attackDamage, -2f)
        ));
    }
}
