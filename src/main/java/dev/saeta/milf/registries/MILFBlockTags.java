package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class MILFBlockTags {

    public static final TagKey<Block> FIRE_PITS = milf("fire_pits");
    public static final TagKey<Block> ANVILS = milf("anvils");
    public static final TagKey<Block> UNFIRED_MOLDS = milf("unfired_molds");
    public static final TagKey<Block> FIRE_PIT_CAN_PROCESS = milf("fire_pit_can_process");
    public static final TagKey<Block> POTTERY_CLAYS = milf("pottery_clays");

    public static final TagKey<Block> RECALL_CONCOCTION_BLOCKS = milf("recall_concoction_blocks");
    public static final TagKey<Block> MI_REPLACER_BLOCKS = milf("mi_replacer_blocks");

    public static final TagKey<Block> MINEABLE_WITH_CHISEL = milf("mineable_with_chisel");
    public static final TagKey<Block> MINEABLE_WITH_SAW = milf("mineable_with_saw");

    public static final TagKey<Block> ORE_SAMPLES = milf("ore_samples");

    public static final TagKey<Block> FIBER_PLANTS = milf("fiber_plants");

    private static TagKey<Block> milf(String id) {
        return TagKey.create(Registries.BLOCK, MILostFavor.locate(id));
    }

}
