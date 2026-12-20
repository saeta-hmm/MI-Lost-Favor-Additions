package dev.saeta.milf.items.tools;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;


public class MilfKnifeItem extends SwordItem {

    public MilfKnifeItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, properties.attributes(
                SwordItem.createAttributes(tier, attackDamage, -1.2f)
        ));
    }
}
