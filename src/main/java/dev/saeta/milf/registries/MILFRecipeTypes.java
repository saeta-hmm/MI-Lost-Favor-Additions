package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.recipes.anvil.AnvilRecipe;
import dev.saeta.milf.recipes.basin.StoneBasinRecipe;
import dev.saeta.milf.recipes.bloomery.BloomeryRecipe;
import dev.saeta.milf.recipes.casting.CastingRecipe;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipe;
import dev.saeta.milf.recipes.clay_crucible.ClayCrucibleKilnRecipe;
import dev.saeta.milf.recipes.clay_crucible.ClayCrucibleRecipe;
import dev.saeta.milf.recipes.crafting_platform.CraftingPlatformRecipe;
import dev.saeta.milf.recipes.fire_pit.FirePitCookingRecipe;
import dev.saeta.milf.recipes.fire_pit.PitFiringRecipe;
import dev.saeta.milf.recipes.kiln.KilnSmeltingRecipe;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipe;
import dev.saeta.milf.recipes.molding.ImpressionMoldingRecipe;
import dev.saeta.milf.recipes.shaping.ChiselRecipe;
import dev.saeta.milf.recipes.shaping.PotteryRecipe;
import dev.saeta.milf.recipes.tanning_rack.TanningRackRecipe;
import dev.saeta.milf.recipes.world.ChiselHitRecipe;
import dev.saeta.milf.recipes.world.WorldPlacementRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MILostFavor.MOD_ID);

    public static final RecipeType<ClayCrucibleRecipe> CLAY_CRUCIBLE = register("clay_crucible");
    public static final RecipeType<ClayCrucibleKilnRecipe> CLAY_CRUCIBLE_KILN = register("clay_crucible_kiln");

    public static final RecipeType<FirePitCookingRecipe> FIRE_PIT_COOKING = register("fire_pit_cooking");

    public static final RecipeType<KilnSmeltingRecipe> KILN_SMELTING = register("kiln_smelting");

    public static final RecipeType<AnvilRecipe> ANVIL = register("anvil");

    public static final RecipeType<BloomeryRecipe> BLOOMERY = register("bloomery");

    public static final RecipeType<ChiselRecipe> CHISEL = register("chisel");

    public static final RecipeType<PotteryRecipe> POTTERY = register("pottery");

    public static final RecipeType<ImpressionMoldingRecipe> IMPRESSION_MOLDING = register("impression_molding");

    public static final RecipeType<PitFiringRecipe> PIT_FIRING = register("pit_firing");

    public static final RecipeType<CastingRecipe> CASTING = register("casting");

    public static final RecipeType<StoneBasinRecipe> STONE_BASIN = register("stone_basin");

    public static final RecipeType<WorldPlacementRecipe> WORLD_PLACEMENT = register("world_placement");

    public static final RecipeType<ChiselHitRecipe> CHISEL_HIT = register("chisel_hit");

    public static final RecipeType<MIUpgraderRecipe> MI_UPGRADER = register("mi_upgrader");

    public static final RecipeType<CraftingPlatformRecipe> CRAFTING_PLATFORM = register("crafting_platform");

    public static final RecipeType<ChoppingBlockRecipe> CHOPPING_BLOCK = register("chopping_block");

    public static final RecipeType<TanningRackRecipe> TANNING_RACK = register("tanning_rack");

    private static <T extends Recipe<?>> RecipeType<T> register(String id) {
        RecipeType<T> type = new RecipeType<>() {
            @Override
            public String toString() {
                return "milf:" + id;
            }
        };
        RECIPE_TYPES.register(id, () -> type);
        return type;
    }

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
    }
}
