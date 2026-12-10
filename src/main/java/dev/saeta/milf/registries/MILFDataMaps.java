package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.HighlightColorGroup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public class MILFDataMaps {

    public static final DataMapType<Block, HighlightColorGroup> HIGHLIGHT_COLOR_GROUPS = DataMapType.builder(
            MILostFavor.locate("highlight_color_groups"),
            Registries.BLOCK,
            HighlightColorGroup.CODEC
    ).synced(HighlightColorGroup.CODEC, false).build();

    public static void register(RegisterDataMapTypesEvent event) {
         event.register(HIGHLIGHT_COLOR_GROUPS);
    }

}
