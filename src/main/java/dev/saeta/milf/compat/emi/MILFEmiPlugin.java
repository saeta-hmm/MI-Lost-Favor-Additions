package dev.saeta.milf.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformScreen;
import dev.saeta.milf.compat.emi.handlers.CraftingPlatformEmiRecipeHandler;
import dev.saeta.milf.compat.emi.items.StoneNoseEmiItem;
import dev.saeta.milf.compat.emi.recipes.*;
import dev.saeta.milf.recipes.anvil.AnvilTier;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipe;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFMenuTypes;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.function.Function;
import java.util.function.Predicate;

@EmiEntrypoint
public class MILFEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registerCategories(registry);
        registerRecipes(registry);
        registerDataDrivenItems(registry);
        registerExclusionAreas(registry);
        registerRecipeHandlers(registry);
    }

    private void registerCategories(EmiRegistry registry){

        registry.addCategory(MILFEmiRecipeCategories.PIT_FIRING);
        registry.addCategory(MILFEmiRecipeCategories.FIRE_PIT_COOKING);
        registry.addCategory(MILFEmiRecipeCategories.WORLD_PLACEMENT);

        registry.addCategory(MILFEmiRecipeCategories.CRAFTING_PLATFORM);
        registry.addCategory(MILFEmiRecipeCategories.CHOPPING_BLOCK);
        registry.addCategory(MILFEmiRecipeCategories.TANNING_RACK);

        registry.addCategory(MILFEmiRecipeCategories.POTTERY);
        registry.addCategory(MILFEmiRecipeCategories.CHISEL);
        registry.addCategory(MILFEmiRecipeCategories.CHISEL_HIT);

        registry.addCategory(MILFEmiRecipeCategories.STONE_BASIN);

        registry.addCategory(MILFEmiRecipeCategories.IMPRESSION_MOLDING);
        registry.addCategory(MILFEmiRecipeCategories.STONE_ANVIL);
        registry.addCategory(MILFEmiRecipeCategories.BRONZE_ANVIL);

        registry.addCategory(MILFEmiRecipeCategories.CASTING);
        registry.addCategory(MILFEmiRecipeCategories.CLAY_CRUCIBLE);
        registry.addCategory(MILFEmiRecipeCategories.CLAY_CRUCIBLE_KILN);
        registry.addCategory(MILFEmiRecipeCategories.KILN_SMELTING);
        registry.addCategory(MILFEmiRecipeCategories.BLOOMERY);


        registry.addCategory(MILFEmiRecipeCategories.MI_UPGRADER);



        registry.addWorkstation(MILFEmiRecipeCategories.CLAY_CRUCIBLE, EmiStack.of(MILFBlocks.CLAY_CRUCIBLE));
        //registry.addWorkstation(MILFEmiRecipeCategories.CLAY_CRUCIBLE, EmiStack.of(MILFItems.CLAY_BUCKET));

        registry.addWorkstation(MILFEmiRecipeCategories.CLAY_CRUCIBLE_KILN, EmiStack.of(MILFBlocks.KILN));
        registry.addWorkstation(MILFEmiRecipeCategories.CLAY_CRUCIBLE_KILN, EmiStack.of(MILFBlocks.CLAY_CRUCIBLE));
        registry.addWorkstation(MILFEmiRecipeCategories.CLAY_CRUCIBLE_KILN, EmiStack.of(MILFBlocks.FIRE_PIT));
        registry.addWorkstation(MILFEmiRecipeCategories.CLAY_CRUCIBLE_KILN, EmiStack.of(MILFItems.FIRESTARTER));

        registry.addWorkstation(MILFEmiRecipeCategories.PIT_FIRING, EmiStack.of(MILFBlocks.FIRE_PIT));
        registry.addWorkstation(MILFEmiRecipeCategories.PIT_FIRING, EmiStack.of(MILFItems.FIRESTARTER));


        registry.addWorkstation(MILFEmiRecipeCategories.FIRE_PIT_COOKING, EmiStack.of(MILFBlocks.FIRE_PIT));
        registry.addWorkstation(MILFEmiRecipeCategories.FIRE_PIT_COOKING, EmiStack.of(MILFBlocks.ROASTING_CONTRAPTION));
        registry.addWorkstation(MILFEmiRecipeCategories.FIRE_PIT_COOKING, EmiStack.of(MILFItems.FIRESTARTER));

        registry.addWorkstation(MILFEmiRecipeCategories.KILN_SMELTING, EmiStack.of(MILFBlocks.KILN));
        registry.addWorkstation(MILFEmiRecipeCategories.KILN_SMELTING, EmiStack.of(MILFBlocks.FIRE_PIT));
        registry.addWorkstation(MILFEmiRecipeCategories.KILN_SMELTING, EmiStack.of(MILFItems.FIRESTARTER));

        registry.addWorkstation(MILFEmiRecipeCategories.BRONZE_ANVIL, EmiStack.of(MILFBlocks.BRONZE_ANVIL));
        registry.addWorkstation(MILFEmiRecipeCategories.STONE_ANVIL, EmiStack.of(MILFBlocks.STONE_ANVIL));
        registry.addWorkstation(MILFEmiRecipeCategories.STONE_ANVIL, EmiStack.of(MILFBlocks.BRONZE_ANVIL));

        registry.addWorkstation(MILFEmiRecipeCategories.BLOOMERY, EmiStack.of(MILFBlocks.BLOOMERY_BASE));
        registry.addWorkstation(MILFEmiRecipeCategories.BLOOMERY, EmiStack.of(MILFBlocks.KILN));
        registry.addWorkstation(MILFEmiRecipeCategories.BLOOMERY, EmiStack.of(MILFItems.FIRESTARTER));

        registry.addWorkstation(MILFEmiRecipeCategories.STONE_BASIN, EmiStack.of(MILFBlocks.STONE_BASIN));

        registry.addWorkstation(MILFEmiRecipeCategories.MI_UPGRADER, EmiStack.of(MILFItems.MI_UPGRADER));
        registry.addWorkstation(MILFEmiRecipeCategories.CRAFTING_PLATFORM, EmiStack.of(MILFBlocks.CRAFTING_PLATFORM));
        registry.addWorkstation(MILFEmiRecipeCategories.CHOPPING_BLOCK, EmiStack.of(MILFBlocks.CHOPPING_BLOCK));
        registry.addWorkstation(MILFEmiRecipeCategories.TANNING_RACK, EmiStack.of(MILFBlocks.TANNING_RACK));


    }

    private void registerRecipes(EmiRegistry registry){
        addAll(registry, MILFRecipeTypes.CLAY_CRUCIBLE, ClayCrucibleEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.CLAY_CRUCIBLE_KILN, ClayCrucibleKilnEmiRecipe::new);

        addAll(registry, MILFRecipeTypes.FIRE_PIT_COOKING, FirePitCookingEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.KILN_SMELTING, KilnSmeltingEmiRecipe::new);

        addAll(registry, MILFRecipeTypes.PIT_FIRING, PitFiringEmiRecipe::new);

        addAll(registry, MILFRecipeTypes.BLOOMERY, BloomeryEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.CHISEL, ChiselEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.POTTERY, PotteryEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.IMPRESSION_MOLDING, ImpressionMoldingEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.CASTING, CastingEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.STONE_BASIN, StoneBasinEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.WORLD_PLACEMENT, WorldPlacementEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.CHISEL_HIT, ChiselHitEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.MI_UPGRADER, MIUpgraderEmiRecipe::new);

        addAll(registry, MILFRecipeTypes.CRAFTING_PLATFORM, CraftingPlatformEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.CHOPPING_BLOCK, ChoppingBlockEmiRecipe::new);
        addAll(registry, MILFRecipeTypes.TANNING_RACK, TanningRackEmiRecipe::new);

        FirePitCookingEmiRecipe.parseCampfireRecipes(registry);
        KilnSmeltingEmiRecipe.parseFurnaceRecipes(registry);

        addWithPredicate(registry, MILFRecipeTypes.ANVIL, StoneAnvilEmiRecipe::new, holder -> holder.value().tier() == AnvilTier.STONE);
        addWithPredicate(registry, MILFRecipeTypes.ANVIL, BronzeAnvilEmiRecipe::new, holder -> {

            var tier = holder.value().tier();

            return tier == AnvilTier.BRONZE;

        });

    }

    private void registerDataDrivenItems(EmiRegistry registry){
        StoneNoseEmiItem.register(registry);
    }

    private void registerRecipeHandlers(EmiRegistry registry){
        registry.addRecipeHandler(MILFMenuTypes.CRAFTING_PLATFORM, new CraftingPlatformEmiRecipeHandler());
    }

    private void registerExclusionAreas(EmiRegistry registry){
        registry.addExclusionArea(CraftingPlatformScreen.class, ((screen, consumer) -> {

            if(!screen.shouldShowRightEmiPanel()){
                consumer.accept(new Bounds((int) (screen.width - screen.width*0.3), 0, screen.width, screen.height));
            }
            if(!screen.shouldShowLeftEmiPanel()){
                consumer.accept(new Bounds(0, 0, (int) (screen.width*0.3), screen.height));
            }

        }));

    }

    public <C extends RecipeInput, T extends Recipe<C>> void addAll(EmiRegistry registry, RecipeType<T> type, Function<RecipeHolder<T>, EmiRecipe> constructor) {
        for (RecipeHolder<T> entry : registry.getRecipeManager().getAllRecipesFor(type)) {
            registry.addRecipe(constructor.apply(entry));
        }
    }

    public <C extends RecipeInput, T extends Recipe<C>> void addWithPredicate(
            EmiRegistry registry, RecipeType<T> type, Function<RecipeHolder<T>, EmiRecipe> constructor,
            Predicate<RecipeHolder<T>> predicate) {
        for (RecipeHolder<T> entry : registry.getRecipeManager().getAllRecipesFor(type)) {
            if(predicate.test(entry)) registry.addRecipe(constructor.apply(entry));

        }
    }
}
