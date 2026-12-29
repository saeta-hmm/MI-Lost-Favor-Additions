package dev.saeta.milf.items.tools;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class MILFSwordItem extends SwordItem {
    public MILFSwordItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, properties.attributes(
                SwordItem.createAttributes(tier, attackDamage, -2.4f)
        ));
    }
}
