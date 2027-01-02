package dev.saeta.milf.datagen.models;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFFluids;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class MILFItemModelProvider extends ItemModelProvider {
    public MILFItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MILostFavor.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {

        basicItem(MILFItems.WOODEN_AXE_HEAD.get());
        basicItem(MILFItems.WOODEN_HAMMER_HEAD.get());
        basicItem(MILFItems.WOODEN_HOE_HEAD.get());
        basicItem(MILFItems.WOODEN_PICKAXE_HEAD.get());
        basicItem(MILFItems.WOODEN_SHOVEL_HEAD.get());
        basicItem(MILFItems.WOODEN_SWORD_BLADE.get());

        basicItem(MILFItems.BRONZE_AXE_HEAD.get());
        basicItem(MILFItems.BRONZE_HAMMER_HEAD.get());
        basicItem(MILFItems.BRONZE_HOE_HEAD.get());
        basicItem(MILFItems.BRONZE_PICKAXE_HEAD.get());
        basicItem(MILFItems.BRONZE_SWORD_BLADE.get());
        basicItem(MILFItems.BRONZE_SHOVEL_HEAD.get());

        basicItem(MILFItems.LEAD_AXE_HEAD.get());
        basicItem(MILFItems.LEAD_HAMMER_HEAD.get());
        basicItem(MILFItems.LEAD_HOE_HEAD.get());
        basicItem(MILFItems.LEAD_PICKAXE_HEAD.get());
        basicItem(MILFItems.LEAD_SWORD_BLADE.get());
        basicItem(MILFItems.LEAD_SHOVEL_HEAD.get());

        basicItem(MILFItems.POTTERY_CLAY_BALL.get());
        basicItem(MILFItems.FIRE_CLAY_BALL.get());
        basicItem(MILFItems.UNFIRED_BRICK.get());
        basicItem(MILFItems.UNFIRED_FIRE_CLAY_BRICK.get());

        basicItem(MILFItems.CRUSHED_COPPER.get());
        basicItem(MILFItems.CRUSHED_GOLD.get());
        basicItem(MILFItems.CRUSHED_IRON.get());
        basicItem(MILFItems.CRUSHED_LEAD.get());
        basicItem(MILFItems.CRUSHED_TIN.get());

        basicItem(MILFItems.IRON_BLOOM.get());

        basicItem(MILFItems.STONE_ROD.get());
        basicItem(MILFItems.MI_UPGRADER.get());
        basicItem(MILFItems.MI_REPLACER.get());

        basicItem(MILFItems.VENISON.get());
        basicItem(MILFItems.COOKED_VENISON.get());

        basicItem(MILFItems.RAW_HIDE.get());
        basicItem(MILFItems.PEBBLE.get());
        basicItem(MILFItems.LEATHER_STRIP.get());
        basicItem(MILFItems.NATURAL_TWINE.get());
        basicItem(MILFItems.PLANT_FIBERS.get());
        basicItem(MILFItems.BEESWAX.get());
        basicItem(MILFItems.ANTLER.get());
        basicItem(MILFItems.WOODEN_BOLT.get());
        basicItem(MILFItems.WOODEN_PLATE.get());
        basicItem(MILFItems.TWIG.get());
        basicItem(MILFItems.IRON_SAW_BLADE.get());

        basicItem(MILFItems.BRICK_MOLD.get());
        basicItem(MILFItems.NEEDLE.get());
        basicItem(MILFItems.STONE_MORTAR_AND_PESTLE.get());
        basicItem(MILFItems.BONE_NEEDLE.get());
        basicItem(MILFItems.FIRE_STRIKER.get());
        basicItem(MILFItems.BOUND_SPIRIT.get());
        basicItem(MILFItems.RECALL_CONCOCTION.get());
        basicItem(MILFItems.GRECALL_CONCOCTION_T1.get());
        basicItem(MILFItems.GRECALL_CONCOCTION_T2.get());
        basicItem(MILFItems.STONE_NOSE.get());
        basicItem(MILFItems.NOSEAMINATION.get());
        basicItem(MILFItems.ZIPPED_ZIPLINE.get());


        basicItem(MILFBlocks.UNFIRED_CLAY_MOLD_AXE.get().asItem());
        basicItem(MILFBlocks.UNFIRED_CLAY_MOLD_PICKAXE.get().asItem());
        basicItem(MILFBlocks.UNFIRED_CLAY_MOLD_SWORD.get().asItem());
        basicItem(MILFBlocks.UNFIRED_CLAY_MOLD_SHOVEL.get().asItem());
        basicItem(MILFBlocks.UNFIRED_CLAY_MOLD_HOE.get().asItem());
        basicItem(MILFBlocks.UNFIRED_CLAY_MOLD_HAMMER.get().asItem());
        basicItem(MILFBlocks.UNFIRED_CLAY_PLATE.get().asItem());

        basicItem(MILFBlocks.STONE_BASIN.get().asItem());
        basicItem(MILFBlocks.FIRE_PIT.get().asItem());
        basicItem(MILFBlocks.FIRE_FIRE_PIT.get().asItem());

        basicItem(MILFBlocks.BLOOMERY_BASE.get().asItem());
        basicItem(MILFBlocks.UNFIRED_BLOOMERY_BASE.get().asItem());
        basicItem(MILFBlocks.CLAY_PLATE.get().asItem());
        basicItem(MILFBlocks.ROASTING_CONTRAPTION.get().asItem());
        basicItem(MILFBlocks.UNFIRED_SMALL_POT.get().asItem());
        basicItem(MILFItems.REALITY_DESTABILIZER.get());


        withExistingParent(MILFBlocks.UNFIRED_CLAY_CRUCIBLE.getId().toString(), mcLoc("item/generated")).texture("layer0", MILostFavor.locate("item/unfired_clay_bucket"));
        withExistingParent(MILFBlocks.EVERBURNING_ROOTS_VINE.getId().toString(), mcLoc("item/generated")).texture("layer0", MILostFavor.locate("block/everburning_roots_vine"));

        handheldItem(MILFItems.POTSHERD.get());
        handheldItem(MILFItems.BIG_BULKY_DRILL.get());
        handheldItem(MILFItems.CLUNKY_DRILL.get());
        handheldItem(MILFItems.FIRESTARTER.get());
        handheldItem(MILFItems.GRAPPLING_GUN.get());

        handheldItem(MILFItems.MS_S_SECOND_ORDER.get());

        handheldItem(MILFItems.FLINT_SPEAR.get());

        handheldItem(MILFItems.STONE_HAMMER.get());
        handheldItem(MILFItems.LEAD_HAMMER.get());
        handheldItem(MILFItems.BRONZE_HAMMER.get());

        handheldItem(MILFItems.FLINT_CHISEL.get());
        handheldItem(MILFItems.LEAD_CHISEL.get());
        handheldItem(MILFItems.BRONZE_CHISEL.get());

        handheldItem(MILFItems.SHARP_FLINT.get());
        handheldItem(MILFItems.FLINT_KNIFE.get());
        handheldItem(MILFItems.LEAD_KNIFE.get());
        handheldItem(MILFItems.BRONZE_KNIFE.get());

        handheldItem(MILFItems.FLINT_AXE.get());
        handheldItem(MILFItems.LEAD_AXE.get());
        handheldItem(MILFItems.BRONZE_AXE.get());

        handheldItem(MILFItems.FLINT_PICKAXE.get());
        handheldItem(MILFItems.LEAD_PICKAXE.get());
        handheldItem(MILFItems.BRONZE_PICKAXE.get());

        handheldItem(MILFItems.LEAD_SWORD.get());
        handheldItem(MILFItems.BRONZE_SWORD.get());

        handheldItem(MILFItems.LEAD_HOE.get());
        handheldItem(MILFItems.BRONZE_HOE.get());

        handheldItem(MILFItems.LEAD_SHOVEL.get());
        handheldItem(MILFItems.BRONZE_SHOVEL.get());

        handheldItem(MILFItems.LEAD_SAW.get());
        handheldItem(MILFItems.BRONZE_SAW.get());

        simpleBlockItemModel(MILFBlocks.UNFIRED_BIG_POT);
        simpleBlockItemModel(MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_HALF);
        simpleBlockItemModel(MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_FULL);
        simpleBlockItemModel(MILFBlocks.CLAY_MOLD_ANVIL_FULL);
        simpleBlockItemModel(MILFBlocks.UNFIRED_KILN);
        simpleBlockItemModel(MILFBlocks.POT_BELLOWS);
        simpleBlockItemModel(MILFBlocks.STONE_ANVIL);
        simpleBlockItemModel(MILFBlocks.BRONZE_ANVIL);
        simpleBlockItemModel(MILFBlocks.KILN);
        simpleBlockItemModel(MILFBlocks.SAETA_PLUSH);
        simpleBlockItemModel(MILFBlocks.KISUNY_PLUSH);
        simpleBlockItemModel(MILFBlocks.BRAZEN_BULL);
        simpleBlockItemModel(MILFBlocks.REDACTED_BLOCK);
        simpleBlockItemModel(MILFBlocks.CRAFTING_PLATFORM);
        simpleBlockItemModel(MILFBlocks.CHOPPING_BLOCK);
        simpleBlockItemModel(MILFBlocks.TANNING_RACK);
        simpleBlockItemModel(MILFBlocks.ZIPLINE_POLE);

        moldBlockItem(MILFBlocks.CLAY_MOLD_AXE);
        moldBlockItem(MILFBlocks.CLAY_MOLD_PICKAXE);
        moldBlockItem(MILFBlocks.CLAY_MOLD_SWORD);
        moldBlockItem(MILFBlocks.CLAY_MOLD_SHOVEL);
        moldBlockItem(MILFBlocks.CLAY_MOLD_HOE);
        moldBlockItem(MILFBlocks.CLAY_MOLD_HAMMER);
        moldBlockItem(MILFBlocks.CLAY_CRUCIBLE,
                MILostFavor.locate("item/clay_bucket"),
                MILostFavor.locate("item/bucket_overlay")
        );


        var waterskinFullModel = withExistingParent("item/waterskin_full", "item/handheld").
                texture("layer0", MILostFavor.locate("item/waterskin_full"));

        getBuilder(MILFItems.WATERSKIN.getId().getPath())
                .parent(getExistingFile(mcLoc("item/handheld")))
                .texture("layer0", MILostFavor.locate("item/waterskin"))

                .override()
                .predicate(MILostFavor.locate("fluid"), 1)
                .model(waterskinFullModel)
                .end();

        var basketFilledModel = withExistingParent("item/basket_filled", "item/handheld").
                texture("layer0", MILostFavor.locate("item/basket_filled"));

        getBuilder(MILFItems.BASKET.getId().getPath())
                .parent(getExistingFile(mcLoc("item/handheld")))
                .texture("layer0", MILostFavor.locate("item/basket"))

                .override()
                .predicate(MILostFavor.locate("item"), 1)
                .model(basketFilledModel)
                .end();


    }

    private void simpleBlockItemModel(DeferredBlock<? extends Block> block) {
        String blockId = block.getId().getPath();
        withExistingParent(blockId, MILostFavor.locate("block/" + blockId));
    }

    private void moldBlockItem(
            DeferredBlock<? extends Block> block
    ) {
        moldBlockItem(
                block,
                MILostFavor.locate("item/" + block.getId().getPath()),
                MILostFavor.locate("item/" + block.getId().getPath() + "_overlay")
        );
    }

    private void moldBlockItem(
            DeferredBlock<? extends Block> block,
            ResourceLocation baseTexture,
            ResourceLocation fluidTexture

    ) {
        withExistingParent(block.getId().getPath(), ResourceLocation.fromNamespaceAndPath("neoforge", "default"))
                .customLoader(DynamicFluidContainerModelBuilder::begin)
                .fluid(MILFFluids.DUMMY_FLUID.get())
                .coverIsMask(false)
                .applyTint(true)
                .flipGas(true)
                .end()
                .texture("base", baseTexture)
                .texture("fluid", fluidTexture)
        ;
    }

}
