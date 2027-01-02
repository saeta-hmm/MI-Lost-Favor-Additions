package dev.saeta.milf.datagen.data.recipes;

import aztech.modern_industrialization.materials.MIMaterials;
import aztech.modern_industrialization.materials.part.PartKey;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipeBuilder;
import dev.saeta.milf.recipes.crafting.ToolDamageShapedRecipeBuilder;
import dev.saeta.milf.recipes.crafting.ToolDamageShapelessRecipeBuilder;
import dev.saeta.milf.recipes.crafting_platform.CraftingPlatformRecipeBuilder;
import dev.saeta.milf.recipes.fire_pit.PitFiringRecipeBuilder;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.FalseCondition;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MILFRecipeProvider extends RecipeProvider {
    public MILFRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {

        //#region chopping_block

        ChoppingBlockRecipeBuilder
                .recipe(Ingredient.of(Tags.Items.BONES), MILFItems.BONE_NEEDLE, Ingredient.of(MILFItemTags.KNIVES))
                .save(recipeOutput);

        //#endregion

        //#region pit firing

        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_BLOOMERY_BASE), MILFBlocks.BLOOMERY_BASE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_CRUCIBLE), MILFBlocks.CLAY_CRUCIBLE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_KILN), MILFBlocks.KILN, recipeOutput);

        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_PLATE), MILFBlocks.CLAY_PLATE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_BASE), MILFBlocks.CLAY_MOLD_BASE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_INGOT), MILFBlocks.CLAY_MOLD_INGOT, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_ROD), MILFBlocks.CLAY_MOLD_ROD, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_FULL), MILFBlocks.CLAY_MOLD_ANVIL_FULL, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_AXE), MILFBlocks.CLAY_MOLD_AXE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_HAMMER), MILFBlocks.CLAY_MOLD_HAMMER, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_HOE), MILFBlocks.CLAY_MOLD_HOE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_PICKAXE), MILFBlocks.CLAY_MOLD_PICKAXE, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_SHOVEL), MILFBlocks.CLAY_MOLD_SHOVEL, recipeOutput);
        pitFiringRecipe(Ingredient.of(MILFBlocks.UNFIRED_CLAY_MOLD_SWORD), MILFBlocks.CLAY_MOLD_SWORD, recipeOutput);

        PitFiringRecipeBuilder
                .recipe(Ingredient.of(MILFBlocks.UNFIRED_SMALL_POT), Blocks.FLOWER_POT)
                .save(recipeOutput);

        PitFiringRecipeBuilder
                .recipe(Ingredient.of(MILFBlocks.UNFIRED_BIG_POT), Blocks.DECORATED_POT)
                .save(recipeOutput, "decorated_pot_simple");

        //#endregion

        //#region crafting platform

        //#region vanilla
        CraftingPlatformRecipeBuilder.recipe(Blocks.COMPOSTER)
                .top(plane -> plane.sides("S"))
                .middle(plane -> plane.sides("S"))
                .bottom(plane -> plane.plus("P"))
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.STONECUTTER)
                .middle(plane -> plane.center("B"))
                .bottom(plane -> plane.plus("S").sides("L"))
                .define('S', Blocks.STONE)
                .define('B', MILFItems.IRON_SAW_BLADE)
                .define('L', ItemTags.LOGS)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.GRINDSTONE)
                .top(plane -> plane.back("S").center("S").front("S"))
                .middle(plane -> plane.left("s").right("s").center("S").back("S").front("S"))
                .bottom(plane -> plane.left("s").right("s"))
                .define('S', Blocks.STONE)
                .define('s', Items.STICK)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.FURNACE)
                .top(plane -> plane.corners("T").sides("P"))
                .middle(plane -> plane.corners("T").sides("P").front(" "))
                .bottom(plane -> plane.fill("C").center("F"))
                .define('P', MILFItems.PEBBLE)
                .define('T', MILFItems.NATURAL_TWINE)
                .define('F', MILFBlocks.FIRE_PIT)
                .define('C', Tags.Items.COBBLESTONES_NORMAL)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.SMOKER)
                .top(plane -> plane.corners("T").sides("P"))
                .middle(plane -> plane.corners("T").sides("S").front(" "))
                .bottom(plane -> plane.fill("C").center("F").corners("L"))
                .define('P', MILFItems.PEBBLE)
                .define('T', MILFItems.NATURAL_TWINE)
                .define('F', MILFBlocks.FIRE_PIT)
                .define('C', Tags.Items.COBBLESTONES_NORMAL)
                .define('S', Items.STICK)
                .define('L', ItemTags.LOGS)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.SMITHING_TABLE)
                .top(plane -> plane.fill("D"))
                .middle(plane -> plane.corners("I").plus("P"))
                .bottom(plane -> plane.corners("I").plus("P"))
                .define('D', Items.IRON_NUGGET)
                .define('I', Tags.Items.COBBLESTONES_DEEPSLATE)
                .define('P', ItemTags.PLANKS)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.ANVIL)
                .top(plane -> plane.back("B").center("B").front("B"))
                .middle(plane -> plane.center("I"))
                .bottom(plane -> plane.center("I").corners("b").sides("R"))
                .define('B', MIMaterials.IRON.getPart(new PartKey("double_ingot")))
                .define('I', Tags.Items.INGOTS_IRON)
                .define('b', MIMaterials.IRON.getPart(new PartKey("bolt")))
                .define('R', MIMaterials.IRON.getPart(new PartKey("rod")))
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.CRAFTING_TABLE, Ingredient.of(MILFItemTags.NEEDLES))
                .top(plane -> plane.center("L"))
                .middle(plane -> plane.sides("S").center("P"))
                .bottom(plane -> plane.plus("P"))
                .define('L', Items.LEATHER)
                .define('S', MILFItems.LEATHER_STRIP)
                .define('P', ItemTags.PLANKS)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.LOOM)
                .top(plane -> plane.backRow("s").middleRow("S"))
                .middle(plane -> plane.corners("P").front("S"))
                .bottom(plane -> plane.corners("P").front("s"))
                .define('S', Items.STRING)
                .define('s', ItemTags.WOODEN_SLABS)
                .define('P', ItemTags.PLANKS)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.CARTOGRAPHY_TABLE)
                .top(plane -> plane.corners("S").sides("S").center("M"))
                .middle(plane -> plane.corners("S"))
                .bottom(plane -> plane.corners("S").plus("s"))
                .define('S', Items.STICK)
                .define('s', ItemTags.WOODEN_SLABS)
                .define('M', Items.MAP)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(Blocks.FLETCHING_TABLE)
                .top(plane -> plane.corners("S").sides("S"))
                .middle(plane -> plane.corners("S").center("T"))
                .bottom(plane -> plane.corners("S").sides("S"))
                .define('S', Items.STICK)
                .define('T', Blocks.TARGET)
                .save(recipeOutput);

        //#endregion

        CraftingPlatformRecipeBuilder.recipe(MILFBlocks.CHOPPING_BLOCK)
                .top(plane -> plane.center("L").sides("T"))
                .middle(plane -> plane.center("L").sides("T"))
                .bottom(plane -> plane.fill("P").corners("T"))
                .define('P', Tags.Items.COBBLESTONES_NORMAL)
                .define('L', ItemTags.LOGS)
                .define('T', MILFItems.NATURAL_TWINE)
                .save(recipeOutput);

        CraftingPlatformRecipeBuilder.recipe(MILFBlocks.TANNING_RACK, Ingredient.of(ItemTags.AXES))
                .top(plane -> plane.set(List.of("   ", "LGL", "   ")))
                .middle(plane -> plane.set(List.of("LLL", "L L", "   ")))
                .bottom(plane -> plane.set(List.of("L L", "GGG", "   ")))
                .define('L', ItemTags.LOGS)
                .define('G', MILFItems.NATURAL_TWINE)
                .save(recipeOutput);

        //#endregion

        //#region smelting

        SimpleCookingRecipeBuilder.smelting(
                Ingredient.of(Items.HONEYCOMB),
                RecipeCategory.MISC,
                MILFItems.BEESWAX,
                0.1f,
                200
        ).unlockedBy(getHasString(Items.HONEYCOMB), has(Items.HONEYCOMB)).save(recipeOutput);

        //#endregion

        //#region shaped

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MILFItems.PEBBLE, 3)
                .pattern(" G")
                .pattern("G ")
                .define('G', Blocks.GRAVEL)
                .unlockedBy(getHasString(Blocks.GRAVEL), has(Blocks.GRAVEL))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MILFItems.STONE_MORTAR_AND_PESTLE)
                .pattern("R ")
                .pattern("B ")
                .define('R', MILFItems.STONE_ROD)
                .define('B', MILFBlocks.STONE_BASIN)
                .unlockedBy(getHasString(MILFItems.STONE_ROD), has(MILFItems.STONE_ROD))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MILFItems.NATURAL_TWINE)
                .pattern("FF")
                .pattern("F ")
                .define('F', MILFItems.PLANT_FIBERS)
                .unlockedBy(getHasString(MILFItems.PLANT_FIBERS), has(MILFItems.PLANT_FIBERS))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MILFItems.ZIPPED_ZIPLINE)
                .pattern("PTP")
                .pattern("P P")
                .pattern("P P")
                .define('T', MILFItems.NATURAL_TWINE)
                .define('P', MILFBlocks.ZIPLINE_POLE)
                .unlockedBy(getHasString(MILFItems.GRAPPLING_GUN), has(MILFItems.GRAPPLING_GUN))
                .save(recipeOutput);

        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.MISC, MILFBlocks.ZIPLINE_POLE, 12)
                .pattern(" L ")
                .pattern(" A ")
                .pattern(" L ")
                .define('L', ItemTags.LOGS)
                .define('A', ItemTags.AXES)
                .unlockedBy(getHasString(MILFItems.GRAPPLING_GUN), has(MILFItems.GRAPPLING_GUN))
                .save(recipeOutput);

        //#region tools

        toolRecipe(MILFItems.BRONZE_HAMMER_HEAD, MILFItems.BRONZE_HAMMER, recipeOutput);
        toolRecipe(MILFItems.LEAD_HAMMER_HEAD, MILFItems.LEAD_HAMMER, recipeOutput);

        toolRecipe(MILFItems.BRONZE_AXE_HEAD, MILFItems.BRONZE_AXE, recipeOutput);
        toolRecipe(MILFItems.LEAD_AXE_HEAD, MILFItems.LEAD_AXE, recipeOutput);

        toolRecipe(MILFItems.BRONZE_HOE_HEAD, MILFItems.BRONZE_HOE, recipeOutput);
        toolRecipe(MILFItems.LEAD_HOE_HEAD, MILFItems.LEAD_HOE, recipeOutput);

        toolRecipe(MILFItems.BRONZE_PICKAXE_HEAD, MILFItems.BRONZE_PICKAXE, recipeOutput);
        toolRecipe(MILFItems.LEAD_PICKAXE_HEAD, MILFItems.LEAD_PICKAXE, recipeOutput);

        toolRecipe(MILFItems.BRONZE_SHOVEL_HEAD, MILFItems.BRONZE_SHOVEL, recipeOutput);
        toolRecipe(MILFItems.LEAD_SHOVEL_HEAD, MILFItems.LEAD_SHOVEL, recipeOutput);

        toolRecipe(MILFItems.BRONZE_SWORD_BLADE, MILFItems.BRONZE_SWORD, recipeOutput);
        toolRecipe(MILFItems.LEAD_SWORD_BLADE, MILFItems.LEAD_SWORD, recipeOutput);

        //#endregion

        //#region beds

        bedRecipe(Items.WHITE_WOOL, Items.WHITE_BED, recipeOutput);
        bedRecipe(Items.LIGHT_GRAY_WOOL, Items.LIGHT_GRAY_BED, recipeOutput);
        bedRecipe(Items.GRAY_WOOL, Items.GRAY_BED, recipeOutput);
        bedRecipe(Items.BLACK_WOOL, Items.BLACK_BED, recipeOutput);
        bedRecipe(Items.BROWN_WOOL, Items.BROWN_BED, recipeOutput);
        bedRecipe(Items.RED_WOOL, Items.RED_BED, recipeOutput);
        bedRecipe(Items.ORANGE_WOOL, Items.ORANGE_BED, recipeOutput);
        bedRecipe(Items.YELLOW_WOOL, Items.YELLOW_BED, recipeOutput);
        bedRecipe(Items.LIME_WOOL, Items.LIME_BED, recipeOutput);
        bedRecipe(Items.GREEN_WOOL, Items.GREEN_BED, recipeOutput);
        bedRecipe(Items.CYAN_WOOL, Items.CYAN_BED, recipeOutput);
        bedRecipe(Items.LIGHT_BLUE_WOOL, Items.LIGHT_BLUE_BED, recipeOutput);
        bedRecipe(Items.BLUE_WOOL, Items.BLUE_BED, recipeOutput);
        bedRecipe(Items.PURPLE_WOOL, Items.PURPLE_BED, recipeOutput);
        bedRecipe(Items.MAGENTA_WOOL, Items.MAGENTA_BED, recipeOutput);
        bedRecipe(Items.PINK_WOOL, Items.PINK_BED, recipeOutput);

        //#endregion

        //#region doors

        doorRecipe(Items.OAK_PLANKS, Items.OAK_DOOR, recipeOutput);
        doorRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_DOOR, recipeOutput);
        doorRecipe(Items.BIRCH_PLANKS, Items.BIRCH_DOOR, recipeOutput);
        doorRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_DOOR, recipeOutput);
        doorRecipe(Items.ACACIA_PLANKS, Items.ACACIA_DOOR, recipeOutput);
        doorRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_DOOR, recipeOutput);
        doorRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_DOOR, recipeOutput);
        doorRecipe(Items.CHERRY_PLANKS, Items.CHERRY_DOOR, recipeOutput);
        doorRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_DOOR, recipeOutput);
        doorRecipe(Items.WARPED_PLANKS, Items.WARPED_DOOR, recipeOutput);
        doorRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_DOOR, recipeOutput);

        //#endregion

        //#region stairs

        stairsRecipe(Items.OAK_PLANKS, Items.OAK_STAIRS, recipeOutput);
        stairsRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_STAIRS, recipeOutput);
        stairsRecipe(Items.BIRCH_PLANKS, Items.BIRCH_STAIRS, recipeOutput);
        stairsRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_STAIRS, recipeOutput);
        stairsRecipe(Items.ACACIA_PLANKS, Items.ACACIA_STAIRS, recipeOutput);
        stairsRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_STAIRS, recipeOutput);
        stairsRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_STAIRS, recipeOutput);
        stairsRecipe(Items.CHERRY_PLANKS, Items.CHERRY_STAIRS, recipeOutput);
        stairsRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_STAIRS, recipeOutput);
        stairsRecipe(Items.WARPED_PLANKS, Items.WARPED_STAIRS, recipeOutput);
        stairsRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_STAIRS, recipeOutput);

        //#endregion

        //#region pressure plates

        ppRecipe(Items.OAK_PLANKS, Items.OAK_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.BIRCH_PLANKS, Items.BIRCH_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.ACACIA_PLANKS, Items.ACACIA_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.CHERRY_PLANKS, Items.CHERRY_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.WARPED_PLANKS, Items.WARPED_PRESSURE_PLATE, recipeOutput);
        ppRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_PRESSURE_PLATE, recipeOutput);

        //#endregion

        //#region trapdoors

        trapdoorRecipe(Items.OAK_PLANKS, Items.OAK_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.BIRCH_PLANKS, Items.BIRCH_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.ACACIA_PLANKS, Items.ACACIA_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.CHERRY_PLANKS, Items.CHERRY_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.WARPED_PLANKS, Items.WARPED_TRAPDOOR, recipeOutput);
        trapdoorRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_TRAPDOOR, recipeOutput);

        //#endregion

        //region fences

        fenceRecipe(Items.OAK_PLANKS, Items.OAK_FENCE, recipeOutput);
        fenceRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_FENCE, recipeOutput);
        fenceRecipe(Items.BIRCH_PLANKS, Items.BIRCH_FENCE, recipeOutput);
        fenceRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_FENCE, recipeOutput);
        fenceRecipe(Items.ACACIA_PLANKS, Items.ACACIA_FENCE, recipeOutput);
        fenceRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_FENCE, recipeOutput);
        fenceRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_FENCE, recipeOutput);
        fenceRecipe(Items.CHERRY_PLANKS, Items.CHERRY_FENCE, recipeOutput);
        fenceRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_FENCE, recipeOutput);
        fenceRecipe(Items.WARPED_PLANKS, Items.WARPED_FENCE, recipeOutput);
        fenceRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_FENCE, recipeOutput);

        //#endregion

        //#region fenceGates

        fenceGateRecipe(Items.OAK_PLANKS, Items.OAK_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.BIRCH_PLANKS, Items.BIRCH_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.ACACIA_PLANKS, Items.ACACIA_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.CHERRY_PLANKS, Items.CHERRY_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.WARPED_PLANKS, Items.WARPED_FENCE_GATE, recipeOutput);
        fenceGateRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_FENCE_GATE, recipeOutput);

        //#endregion

        //#region buttons

        buttonRecipe(Items.OAK_PLANKS, Items.OAK_BUTTON, recipeOutput);
        buttonRecipe(Items.SPRUCE_PLANKS, Items.SPRUCE_BUTTON, recipeOutput);
        buttonRecipe(Items.BIRCH_PLANKS, Items.BIRCH_BUTTON, recipeOutput);
        buttonRecipe(Items.JUNGLE_PLANKS, Items.JUNGLE_BUTTON, recipeOutput);
        buttonRecipe(Items.ACACIA_PLANKS, Items.ACACIA_BUTTON, recipeOutput);
        buttonRecipe(Items.DARK_OAK_PLANKS, Items.DARK_OAK_BUTTON, recipeOutput);
        buttonRecipe(Items.MANGROVE_PLANKS, Items.MANGROVE_BUTTON, recipeOutput);
        buttonRecipe(Items.CHERRY_PLANKS, Items.CHERRY_BUTTON, recipeOutput);
        buttonRecipe(Items.CRIMSON_PLANKS, Items.CRIMSON_BUTTON, recipeOutput);
        buttonRecipe(Items.WARPED_PLANKS, Items.WARPED_BUTTON, recipeOutput);
        buttonRecipe(Items.BAMBOO_PLANKS, Items.BAMBOO_BUTTON, recipeOutput);

        //#endregion

        //#endregion

        //region shapeless

        ToolDamageShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MILFItems.LEATHER_STRIP, 2)
                .requires(Tags.Items.LEATHERS)
                .requires(MILFItemTags.KNIVES)
                .requires(MILFItemTags.NEEDLES)
                .unlockedBy(getHasString(MILFItems.BONE_NEEDLE), has(MILFItems.BONE_NEEDLE))
                .save(recipeOutput);

        //#endregion

        //#region slabs

        allTheSlabsRecipes(Items.OAK_PLANKS, Items.OAK_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.SPRUCE_PLANKS, Items.SPRUCE_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.BIRCH_PLANKS, Items.BIRCH_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.JUNGLE_PLANKS, Items.JUNGLE_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.ACACIA_PLANKS, Items.ACACIA_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.DARK_OAK_PLANKS, Items.DARK_OAK_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.MANGROVE_PLANKS, Items.MANGROVE_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.CHERRY_PLANKS, Items.CHERRY_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.CRIMSON_PLANKS, Items.CRIMSON_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.WARPED_PLANKS, Items.WARPED_SLAB, recipeOutput);
        allTheSlabsRecipes(Items.BAMBOO_PLANKS, Items.BAMBOO_SLAB, recipeOutput);

        //#endregion

        //#region planks

        allThePlanksRecipes(ItemTags.OAK_LOGS, Items.OAK_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.SPRUCE_LOGS, Items.SPRUCE_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.BIRCH_LOGS, Items.BIRCH_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.JUNGLE_LOGS, Items.JUNGLE_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.ACACIA_LOGS, Items.ACACIA_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.DARK_OAK_LOGS, Items.DARK_OAK_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.MANGROVE_LOGS, Items.MANGROVE_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.CHERRY_LOGS, Items.CHERRY_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.CRIMSON_STEMS, Items.CRIMSON_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.WARPED_STEMS, Items.WARPED_PLANKS, recipeOutput);
        allThePlanksRecipes(ItemTags.BAMBOO_BLOCKS, Items.BAMBOO_PLANKS, recipeOutput);

        //#endregion

        //#region disable vanilla stuff

        disableVanillaRecipe(recipeOutput, "wooden_axe");
        disableVanillaRecipe(recipeOutput, "wooden_hoe");
        disableVanillaRecipe(recipeOutput, "wooden_pickaxe");
        disableVanillaRecipe(recipeOutput, "wooden_sword");

        disableVanillaRecipe(recipeOutput, "stone_axe");
        disableVanillaRecipe(recipeOutput, "stone_pickaxe");
        disableVanillaRecipe(recipeOutput, "stone_shovel");
        disableVanillaRecipe(recipeOutput, "stone_sword");

        disableVanillaRecipe(recipeOutput, "copper_ingot_from_smelting_raw_copper");
        disableVanillaRecipe(recipeOutput, "copper_ingot_from_blasting_raw_copper");
        disableVanillaRecipe(recipeOutput, "copper_ingot_from_smelting_copper_ore");
        disableVanillaRecipe(recipeOutput, "copper_ingot_from_blasting_copper_ore");
        disableVanillaRecipe(recipeOutput, "copper_ingot_from_smelting_deepslate_copper_ore");
        disableVanillaRecipe(recipeOutput, "copper_ingot_from_blasting_deepslate_copper_ore");

        disableVanillaRecipe(recipeOutput, "gold_ingot_from_smelting_raw_gold");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_blasting_raw_gold");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_smelting_gold_ore");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_blasting_gold_ore");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_smelting_deepslate_gold_ore");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_blasting_deepslate_gold_ore");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_smelting_nether_gold_ore");
        disableVanillaRecipe(recipeOutput, "gold_ingot_from_blasting_nether_gold_ore");

        disableVanillaRecipe(recipeOutput, "iron_ingot_from_smelting_raw_iron");
        disableVanillaRecipe(recipeOutput, "iron_ingot_from_blasting_raw_iron");
        disableVanillaRecipe(recipeOutput, "iron_ingot_from_smelting_iron_ore");
        disableVanillaRecipe(recipeOutput, "iron_ingot_from_blasting_iron_ore");
        disableVanillaRecipe(recipeOutput, "iron_ingot_from_smelting_deepslate_iron_ore");
        disableVanillaRecipe(recipeOutput, "iron_ingot_from_blasting_deepslate_iron_ore");

        disableVanillaRecipe(recipeOutput, "stone_from_smelting_cobblestone");
        disableVanillaRecipe(recipeOutput, "stone_from_blasting_cobblestone");

        disableVanillaRecipe(recipeOutput, "crafting_table");
        disableVanillaRecipe(recipeOutput, "furnace");
        disableVanillaRecipe(recipeOutput, "smoker");
        disableVanillaRecipe(recipeOutput, "fletching_table");
        disableVanillaRecipe(recipeOutput, "cartography_table");
        disableVanillaRecipe(recipeOutput, "stonecutter");
        disableVanillaRecipe(recipeOutput, "smithing_table");
        disableVanillaRecipe(recipeOutput, "grindstone");
        disableVanillaRecipe(recipeOutput, "loom");
        disableVanillaRecipe(recipeOutput, "chest");
        disableVanillaRecipe(recipeOutput, "barrel");
        disableVanillaRecipe(recipeOutput, "composter");

        //#endregion

    }

    private void disableVanillaRecipe(
            RecipeOutput recipeOutput,
            String recipeId
    ){
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MILFBlocks.SAETA_PLUSH)
                .requires(MILFBlocks.SAETA_PLUSH)
                .unlockedBy("practical_guide_to_evil_tv_adaptation", has(MILFBlocks.MOLDED_BLOCK))
                .save(recipeOutput.withConditions(FalseCondition.INSTANCE), ResourceLocation.withDefaultNamespace(recipeId));
    }

    private String getHasString(DeferredItem<? extends Item> holder){
        return "has_" + holder.unwrapKey().get().location().getPath();
    }

    private String getHasString(ItemLike item){
        return "has_" + BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }

    private void pitFiringRecipe(Ingredient input, ItemLike output, RecipeOutput recipeOutput){
        PitFiringRecipeBuilder.recipe(input, output).save(recipeOutput);
    }

    private void bedRecipe(Item wool, Item bed, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, bed)
                .pattern(" S ")
                .pattern("WWW")
                .pattern("BPB")
                .define('W', wool)
                .define('B', ItemTags.PLANKS)
                .define('P', MILFItems.WOODEN_PLATE)
                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(wool), has(wool))
                .save(recipeOutput);
    }

    private void doorRecipe(Item planks, Item door, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, door, 2)
                .pattern(" PP")
                .pattern(" BP")
                .pattern(" PP")
                .define('P', planks)
                .define('B', MILFItems.WOODEN_BOLT)
                .unlockedBy(getHasString(MILFItems.WOODEN_BOLT), has(MILFItems.WOODEN_BOLT))
                .save(recipeOutput);
    }

    private void buttonRecipe(Item planks, Item button, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, button, 4)
                .pattern(" S ")
                .pattern(" B ")
                .pattern(" P ")
                .define('P', planks)
                .define('B', MILFItems.WOODEN_BOLT)
                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(MILFItems.WOODEN_BOLT), has(MILFItems.WOODEN_BOLT))
                .save(recipeOutput);
    }

    private void stairsRecipe(Item planks, Item stairs, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, stairs, 4)
                .pattern("PS")
                .pattern("PP")
                .define('P', planks)
                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(planks), has(planks))
                .save(recipeOutput);
    }

    private void ppRecipe(Item planks, Item pressurePlate, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, pressurePlate)
                .pattern(" S ")
                .pattern("BPB")
                .define('P', planks)
                .define('B', MILFItems.WOODEN_BOLT)
                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(MILFItems.WOODEN_BOLT), has(MILFItems.WOODEN_BOLT))
                .save(recipeOutput);
    }

    private void trapdoorRecipe(Item planks, Item trapdoor, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, trapdoor, 2)
                .pattern(" S ")
                .pattern("BsB")
                .pattern("PpP")

                .define('P', planks)
                .define('B', MILFItems.WOODEN_BOLT)
                .define('s', Items.STICK)
                .define('p', MILFItems.WOODEN_PLATE)
                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(MILFItems.WOODEN_BOLT), has(MILFItems.WOODEN_BOLT))
                .save(recipeOutput);
    }

    private void fenceRecipe(Item planks, Item fence, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, fence, 2)
                .pattern(" S ")
                .pattern("BsB")
                .pattern("PsP")

                .define('P', planks)
                .define('B', MILFItems.WOODEN_BOLT)
                .define('s', Items.STICK)

                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(MILFItems.WOODEN_BOLT), has(MILFItems.WOODEN_BOLT))
                .save(recipeOutput);
    }

    private void fenceGateRecipe(Item planks, Item fenceGate, RecipeOutput recipeOutput){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, fenceGate, 1)
                .pattern(" S ")
                .pattern("BPB")
                .pattern("sPs")

                .define('P', planks)
                .define('B', MILFItems.WOODEN_BOLT)
                .define('s', Items.STICK)

                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(MILFItems.WOODEN_BOLT), has(MILFItems.WOODEN_BOLT))
                .save(recipeOutput);
    }

    private void allTheSlabsRecipes(Item planks, Item slab, RecipeOutput recipeOutput){

        String slabId = BuiltInRegistries.ITEM.getKey(slab.asItem()).getPath();


        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, slab)
                .pattern("   ")
                .pattern(" S ")
                .pattern(" P ")
                .define('P', planks)
                .define('S', ItemTags.AXES)
                .unlockedBy(getHasString(planks), has(planks))
                .save(recipeOutput);

        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, slab, 2)
                .pattern("   ")
                .pattern(" S ")
                .pattern(" P ")
                .define('P', planks)
                .define('S', MILFItemTags.SAWS)
                .unlockedBy(getHasString(planks), has(planks))
                .save(recipeOutput, MILostFavor.locate(slabId + "_saw"));

        ChoppingBlockRecipeBuilder
                .recipe(Ingredient.of(planks), slab, Ingredient.of(ItemTags.AXES), 2)
                .save(recipeOutput);
    }

    private void allThePlanksRecipes(
            TagKey<Item> log,
            ItemLike planks,
            RecipeOutput recipeOutput
    ){

        String planksId = BuiltInRegistries.ITEM.getKey(planks.asItem()).getPath();

        ChoppingBlockRecipeBuilder
                .recipe(Ingredient.of(log), planks, Ingredient.of(ItemTags.AXES), 2)
                .save(recipeOutput);

        ToolDamageShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, planks, 1)
                .requires(log)
                .requires(ItemTags.AXES)
                .unlockedBy("has_" + planksId + "_log", has(log))
                .save(recipeOutput);

        ToolDamageShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, planks, 3)
                .requires(log)
                .requires(MILFItems.LEAD_SAW)
                .unlockedBy("has_" + planksId + "_log", has(log))
                .save(recipeOutput, MILostFavor.locate(planksId + "_lead_saw_shapeless"));

        ToolDamageShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, planks, 4)
                .requires(log)
                .requires(MILFItems.BRONZE_SAW)
                .unlockedBy("has_" + planksId + "_log", has(log))
                .save(recipeOutput, MILostFavor.locate(planksId + "_bronze_saw_shapeless"));
    }

    private void toolRecipe(
            DeferredItem<? extends Item> part,
            DeferredItem<? extends Item> tool,
            RecipeOutput recipeOutput
    ){
        ToolDamageShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, tool)
                .pattern(" H")
                .pattern("Sh")
                .define('H', part)
                .define('h', MILFItemTags.HAMMERS)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasString(part), has(part))
                .save(recipeOutput);
    }
}
