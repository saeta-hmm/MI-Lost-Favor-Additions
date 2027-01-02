package dev.saeta.milf.datagen.data.tags;

import aztech.modern_industrialization.MIItem;
import com.evandev.connectiblechains.tag.ModTagRegistry;
import dev.saeta.handbaglib.registries.HandbagLibItemTags;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class MILFItemTagsProvider extends ItemTagsProvider {
    public MILFItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, MILostFavor.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        tag(ModTagRegistry.CATENARY_ITEMS)
                .add(
                        MILFItems.NATURAL_TWINE.get()
                );

        tag(ModTagRegistry.ROPES)
                .add(
                        MILFItems.NATURAL_TWINE.get()
                );


        tag(ItemTags.PICKAXES)
                .add(
                        MILFItems.BIG_BULKY_DRILL.get(),
                        MILFItems.CLUNKY_DRILL.get(),

                        MILFItems.FLINT_PICKAXE.get(),
                        MILFItems.LEAD_PICKAXE.get(),
                        MILFItems.BRONZE_PICKAXE.get()

                );

        tag(ItemTags.AXES)
                .add(

                        MILFItems.FLINT_AXE.get(),
                        MILFItems.LEAD_AXE.get(),
                        MILFItems.BRONZE_AXE.get()

                );

        tag(ItemTags.SWORDS)
                .add(

                        MILFItems.LEAD_SWORD.get(),
                        MILFItems.BRONZE_SWORD.get()

                );

        tag(ItemTags.HOES)
                .add(

                        MILFItems.LEAD_HOE.get(),
                        MILFItems.BRONZE_HOE.get()

                );

        tag(ItemTags.SHOVELS)
                .add(
                        MILFItems.BIG_BULKY_DRILL.get(),
                        MILFItems.CLUNKY_DRILL.get(),

                        MILFItems.LEAD_SHOVEL.get(),
                        MILFItems.BRONZE_SHOVEL.get()
                );

        tag(MILFItemTags.C_HAMMERS).add(
                MIItem.IRON_HAMMER.asItem(),
                MIItem.STEEL_HAMMER.asItem(),
                MIItem.DIAMOND_HAMMER.asItem(),
                MIItem.NETHERITE_HAMMER.asItem()
        );

        tag(MILFItemTags.C_KNIVES).addTag(
                MILFItemTags.KNIVES
        );

        tag(MILFItemTags.PLACEABLE_CLAY_BALLS).add(
                MILFItems.POTTERY_CLAY_BALL.get(),
                MILFItems.FIRE_CLAY_BALL.get()
        );

        tag(MILFItemTags.REALITY_DESTABILIZERS).add(
                MILFItems.REALITY_DESTABILIZER.get(),
                MILFItems.MS_S_SECOND_ORDER.get()
        );

        tag(MILFItemTags.GRECALL_CONCOCTIONS).add(
                MILFItems.GRECALL_CONCOCTION_T1.get(),
                MILFItems.GRECALL_CONCOCTION_T2.get()
        );

        tag(HandbagLibItemTags.HIDE_CROSSHAIR_ON_USE).add(
                MILFItems.RECALL_CONCOCTION.get(),
                MILFItems.NOSEAMINATION.get(),
                MILFItems.STONE_NOSE.get()
        );

        tag(MILFItemTags.STONE_NOSES).add(
                MILFItems.NOSEAMINATION.get(),
                MILFItems.STONE_NOSE.get()
        );

        tag(MILFItemTags.HAMMERS)
                .add(
                        MILFItems.STONE_HAMMER.get(),
                        MILFItems.LEAD_HAMMER.get(),
                        MILFItems.BRONZE_HAMMER.get()
                )
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "hammers"));

        tag(MILFItemTags.KNIVES)
                .add(MILFItems.FLINT_KNIFE.get())
                .add(MILFItems.LEAD_KNIFE.get())
                .add(MILFItems.BRONZE_KNIFE.get())
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "knives"));

        tag(MILFItemTags.SHARP_THINGIES)
                .addTag(MILFItemTags.KNIVES)
                .add(MILFItems.SHARP_FLINT.get());


        tag(MILFItemTags.NEEDLES)
                .add(MILFItems.BONE_NEEDLE.get())
                .add(MILFItems.NEEDLE.get());

        tag(MILFItemTags.SAWS)
                .add(MILFItems.BRONZE_SAW.get())
                .add(MILFItems.LEAD_SAW.get());

        tag(MILFItemTags.STICKS)
                .add(Items.STICK)
                .add(MILFItems.TWIG.get());

        tag(MILFItemTags.OFFHAND_SNEAK_IGNORED).add(Items.FLINT);

        tag(MILFItemTags.CHISELS).add(
                MILFItems.FLINT_CHISEL.get(),
                MILFItems.LEAD_CHISEL.get(),
                MILFItems.BRONZE_CHISEL.get()
        );

        tag(MILFItemTags.MOLDS)
                .add(
                        MILFBlocks.CLAY_MOLD_AXE.get().asItem(),
                        MILFBlocks.CLAY_MOLD_PICKAXE.get().asItem(),
                        MILFBlocks.CLAY_MOLD_HAMMER.get().asItem(),
                        MILFBlocks.CLAY_MOLD_HOE.get().asItem(),
                        MILFBlocks.CLAY_MOLD_SWORD.get().asItem(),
                        MILFBlocks.CLAY_MOLD_SHOVEL.get().asItem()
                );

        tag(MILFItemTags.CERAMIC)
                .add(
                        MILFBlocks.CLAY_CRUCIBLE.get().asItem(),
                        MILFBlocks.CLAY_PLATE.get().asItem()
                )
                .addTag(MILFItemTags.MOLDS);

        tag(MILFItemTags.BLOOMERY_COALS)
                .addTag(ItemTags.COALS).remove(Items.CHARCOAL);

        tag(MILFItemTags.FIRE_PIT_PLATE_CAN_HOLD)
                .add(
                        MILFBlocks.CLAY_PLATE.get().asItem(),

                        MILFBlocks.CLAY_MOLD_AXE.get().asItem(),
                        MILFBlocks.CLAY_MOLD_PICKAXE.get().asItem(),
                        MILFBlocks.CLAY_MOLD_HAMMER.get().asItem(),
                        MILFBlocks.CLAY_MOLD_HOE.get().asItem(),
                        MILFBlocks.CLAY_MOLD_SWORD.get().asItem(),
                        MILFBlocks.CLAY_MOLD_SHOVEL.get().asItem(),

                        MILFBlocks.CLAY_CRUCIBLE.get().asItem(),
                        Blocks.FLOWER_POT.asItem(),

                        MILFBlocks.UNFIRED_CLAY_PLATE.get().asItem(),

                        MILFBlocks.UNFIRED_CLAY_MOLD_AXE.get().asItem(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_PICKAXE.get().asItem(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_HAMMER.get().asItem(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_HOE.get().asItem(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_SWORD.get().asItem(),
                        MILFBlocks.UNFIRED_CLAY_MOLD_SHOVEL.get().asItem(),

                        MILFBlocks.UNFIRED_CLAY_CRUCIBLE.get().asItem(),
                        MILFBlocks.UNFIRED_SMALL_POT.get().asItem()

                );
    }
}
