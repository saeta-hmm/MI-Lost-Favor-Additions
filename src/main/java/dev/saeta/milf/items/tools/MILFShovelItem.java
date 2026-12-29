package dev.saeta.milf.items.tools;

import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;

public class MILFShovelItem extends ShovelItem {
    public MILFShovelItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, properties.attributes(
                ShovelItem.createAttributes(tier, attackDamage, -2f)
        ));
    }
}
