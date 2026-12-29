package dev.saeta.milf.items.tools;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class MILFAxeItem extends AxeItem {
    public MILFAxeItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, properties.attributes(
                AxeItem.createAttributes(tier, attackDamage, -3.2f)
        ));
    }
}
