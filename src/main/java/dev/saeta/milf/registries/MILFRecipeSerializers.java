package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.recipes.anvil.AnvilRecipe;
import dev.saeta.milf.recipes.basin.StoneBasinRecipe;
import dev.saeta.milf.recipes.bloomery.BloomeryRecipe;
import dev.saeta.milf.recipes.casting.CastingRecipe;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipe;
import dev.saeta.milf.recipes.clay_crucible.ClayCrucibleKilnRecipe;
import dev.saeta.milf.recipes.clay_crucible.ClayCrucibleRecipe;
import dev.saeta.milf.recipes.crafting.ToolDamageShapedRecipe;
import dev.saeta.milf.recipes.crafting.ToolDamageShapelessRecipe;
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
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MILostFavor.MOD_ID);

    public static final RecipeSerializer<ClayCrucibleRecipe> CLAY_CRUCIBLE = register("clay_crucible", new ClayCrucibleRecipe.Serializer());
    public static final RecipeSerializer<ClayCrucibleKilnRecipe> CLAY_CRUCIBLE_KILN = register("clay_crucible_kiln", new ClayCrucibleKilnRecipe.Serializer());

    public static final RecipeSerializer<FirePitCookingRecipe> FIRE_PIT_COOKING = register("fire_pit_cooking", new FirePitCookingRecipe.Serializer());

    public static final RecipeSerializer<KilnSmeltingRecipe> KILN_SMELTING = register("kiln_smelting", new KilnSmeltingRecipe.Serializer());


    public static final RecipeSerializer<AnvilRecipe> ANVIL = register("anvil", new AnvilRecipe.Serializer());

    public static final RecipeSerializer<BloomeryRecipe> BLOOMERY = register("bloomery", new BloomeryRecipe.Serializer());

    public static final RecipeSerializer<ChiselRecipe> CHISEL = register("chisel", new ChiselRecipe.Serializer());

    public static final RecipeSerializer<PotteryRecipe> POTTERY = register("pottery", new PotteryRecipe.Serializer());

    public static final RecipeSerializer<ImpressionMoldingRecipe> IMPRESSION_MOLDING = register("impression_molding", new ImpressionMoldingRecipe.Serializer());

    public static final RecipeSerializer<PitFiringRecipe> PIT_FIRING = register("pit_firing", new PitFiringRecipe.Serializer());

    public static final RecipeSerializer<CastingRecipe> CASTING = register("casting", new CastingRecipe.Serializer());

    public static final RecipeSerializer<StoneBasinRecipe> STONE_BASIN = register("stone_basin", new StoneBasinRecipe.Serializer());

    public static final RecipeSerializer<WorldPlacementRecipe> WORLD_PLACEMENT = register("world_placement", new WorldPlacementRecipe.Serializer());

    public static final RecipeSerializer<ChiselHitRecipe> CHISEL_HIT = register("chisel_hit", new ChiselHitRecipe.Serializer());

    public static final RecipeSerializer<MIUpgraderRecipe> MI_UPGRADER = register("mi_upgrader", new MIUpgraderRecipe.Serializer());

    public static final RecipeSerializer<CraftingPlatformRecipe> CRAFTING_PLATFORM = register("crafting_platform", new CraftingPlatformRecipe.Serializer());

    public static final RecipeSerializer<ChoppingBlockRecipe> CHOPPING_BLOCK = register("chopping_block", new ChoppingBlockRecipe.Serializer());

    public static final RecipeSerializer<TanningRackRecipe> TANNING_RACK = register("tanning_rack", new TanningRackRecipe.Serializer());

    public static final RecipeSerializer<ToolDamageShapedRecipe> TOOL_DAMAGE_SHAPED = register("tool_damage_shaped", new ToolDamageShapedRecipe.Serializer());

    public static final RecipeSerializer<ToolDamageShapelessRecipe> TOOL_DAMAGE_SHAPELESS = register("tool_damage_shapeless", new ToolDamageShapelessRecipe.Serializer());

    private static <S extends RecipeSerializer<T>, T extends Recipe<?>> S register(String id, S serializer) {
        RECIPE_SERIALIZERS.register(id, () -> serializer);
        return serializer;
    }

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
    }


}
