package dev.saeta.milf.datagen.data.tags;

import aztech.modern_industrialization.MI;
import com.evandev.connectiblechains.tag.ModTagRegistry;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class MILFBlockTagsProvider extends BlockTagsProvider {
    public MILFBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, MILostFavor.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        tag(ModTagRegistry.CHAIN_CONNECTIBLE)
                .add(
                        MILFBlocks.ZIPLINE_POLE.get()
                );


        tag(MILFBlockTags.MI_REPLACER_BLOCKS)
                .add(
                        TagEntry.element(ResourceLocation.fromNamespaceAndPath(MI.ID, "cupronickel_coil"))
                ).add(
                        TagEntry.element(ResourceLocation.fromNamespaceAndPath(MI.ID, "kanthal_coil"))
                ).add(
                        TagEntry.element(ResourceLocation.fromNamespaceAndPath(MI.ID, "superconductor_coil"))
                );


        tag(MILFBlockTags.RECALL_CONCOCTION_BLOCKS).addTag(BlockTags.BEDS).addTag(BlockTags.CAMPFIRES);

        tag(MILFBlockTags.FIBER_PLANTS).add(
                Blocks.SHORT_GRASS,
                Blocks.TALL_GRASS,
                Blocks.FERN,
                Blocks.LARGE_FERN
        ).addTag(BlockTags.LEAVES);

        tag(MILFBlockTags.MINEABLE_WITH_SAW)
                .addTag(BlockTags.PLANKS)
                .addTag(BlockTags.WOODEN_BUTTONS)
                .addTag(BlockTags.WOODEN_FENCES)
                .addTag(BlockTags.WOODEN_STAIRS)
                .addTag(BlockTags.WOODEN_TRAPDOORS)
                .addTag(BlockTags.WOODEN_SLABS)
                .addTag(BlockTags.WOODEN_DOORS)
                .addTag(BlockTags.WOODEN_PRESSURE_PLATES);

        tag(MILFBlockTags.ANVILS)
                .add(
                        MILFBlocks.STONE_ANVIL.get(),
                        MILFBlocks.BRONZE_ANVIL.get()
                );

        tag(MILFBlockTags.FIRE_PIT_CAN_PROCESS)
                .add(
                        MILFBlocks.FIRE_PIT_PLATE.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_FULL.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_BASE.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_INGOT.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_ROD.get(),
                        MILFBlocks.UNFIRED_KILN.get(),
                        MILFBlocks.UNFIRED_BLOOMERY_BASE.get(),
                        MILFBlocks.UNFIRED_BIG_POT.get()

                );

        tag(MILFBlockTags.POTTERY_CLAYS)
                .add(
                        MILFBlocks.POTTERY_CLAY.get(),
                        MILFBlocks.FIRE_CLAY.get()
                );

        tag(MILFBlockTags.FIRE_PITS)
                .add(
                        MILFBlocks.FIRE_PIT.get(),
                        MILFBlocks.FIRE_FIRE_PIT.get()
                );

        tag(MILFBlockTags.UNFIRED_MOLDS)
                .add(
                        MILFBlocks.UNFIRED_CLAY_PLATE.get(),

                        MILFBlocks.UNFIRED_CLAY_MOLD_SHOVEL.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_SWORD.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_HOE.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_PICKAXE.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_AXE.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_HAMMER.get(),

                        MILFBlocks.UNFIRED_CLAY_MOLD_ROD.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_INGOT.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_BASE.get(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_HALF.get()

                );
    }
}
