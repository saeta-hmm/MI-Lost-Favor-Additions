package dev.saeta.milf.items.tools;

import dev.saeta.milf.registries.MILFBlockTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;


public class MILFChiselItem extends DiggerItem {

    public MILFChiselItem(Tier tier, Properties properties, float attackDamage) {
        super(tier, MILFBlockTags.MINEABLE_WITH_CHISEL, properties.attributes(
                DiggerItem.createAttributes(tier, attackDamage, -1.4f)
        ));
    }
}
