package dev.saeta.milf.items.tools;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

public class MILFPickaxeItem extends PickaxeItem {
    public MILFPickaxeItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, properties.attributes(
                PickaxeItem.createAttributes(tier, attackDamage, -2.8f)
        ));
    }
}
