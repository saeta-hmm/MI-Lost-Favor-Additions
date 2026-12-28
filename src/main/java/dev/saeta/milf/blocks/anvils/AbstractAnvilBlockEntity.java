package dev.saeta.milf.blocks.anvils;

import dev.saeta.milf.blocks.WorldInteractionBlockEntity;
import dev.saeta.milf.recipes.SingleRecipeInput;
import dev.saeta.milf.recipes.anvil.AnvilRecipe;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public abstract class AbstractAnvilBlockEntity extends WorldInteractionBlockEntity {

    private final Predicate<RecipeHolder<AnvilRecipe>> recipePredicate;
    private float hitMultiplier = 1f;
    private float recipeProgress = 0;

    protected float maxSpeedMultiplier = 3f;

    public AbstractAnvilBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, Predicate<RecipeHolder<AnvilRecipe>> recipePredicate) {
        super(type, pos, blockState);
        this.recipePredicate = recipePredicate;
    }

    @Override
    protected ItemStack modifyInsertStack(ItemStack toInsert) {
        if (level == null) return super.modifyInsertStack(toInsert);

        ItemStack modified = toInsert.copy();
        int seed = level.random.nextInt(109, 109109);

        modified.set(MILFDataComponents.RANDOM_SEED, seed);

        return modified;
    }

    @Override
    protected void onExtract(ItemStack toExtract) {
        toExtract.remove(MILFDataComponents.RANDOM_SEED);

    }

    @Override
    protected void updateCurrentRecipeId() {
        var holder = getValidRecipe(new SingleRecipeInput(getItem(0)));
        currentRecipeId = holder.map(RecipeHolder::id).orElse(null);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        var holder = getValidRecipe(new SingleRecipeInput(stack.copyWithCount(64)));
        return holder.isPresent();
    }

    @Override
    public boolean tryInsert(ItemStack toInsert) {
        if (item.getFirst().isEmpty() && !toInsert.isEmpty() && canPlaceItem(0, toInsert)) {
            if (!level.isClientSide) {
                ItemStack itemToSet = modifyInsertStack(toInsert);
                setItem(0, itemToSet);
                onInsert(itemToSet);
            }

            return true;
        } else if (item.getFirst().is(toInsert.getItem()) && canPlaceItem(0, toInsert) && item.getFirst().getCount() < getMaxStackSize()) {
            if (!level.isClientSide) {
                item.getFirst().shrink(-1);
                onInsert(toInsert);
                setChanged();
            }

            return true;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putFloat("hitMultiplier", hitMultiplier);

        tag.putFloat("recipeProgress", recipeProgress);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MILFAnvilScreenHandler(containerId, inventory, this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("hitMultiplier")) {
            hitMultiplier = tag.getFloat("hitMultiplier");
        }

        if (tag.contains("recipeProgress")) {
            recipeProgress = tag.getFloat("recipeProgress");
        }
    }

    @Override
    public boolean canOpen(Player player) {
        if (currentRecipeId == null) {
            return false;
        }

        var currentRecipe = level.getRecipeManager().byKey(currentRecipeId);
        if (currentRecipe.isEmpty()) return false;

        var recipe = currentRecipe.get().value();

        if (!(recipe instanceof AnvilRecipe anvilRecipe)) {
            return false;
        }

        ItemStack tool = player.getMainHandItem();

        return worldPosition.distToCenterSqr(player.position()) < 2 && anvilRecipe.tool().test(tool);
    }

    public float getHitMultiplier() {
        return hitMultiplier;
    }

    public float getRecipeProgress() {
        return recipeProgress;
    }

    public float getBaseHit() {
        var holder = getValidRecipe(new SingleRecipeInput(getItem(0)));
        return holder.map(anvilRecipeRecipeHolder -> anvilRecipeRecipeHolder.value().baseHit()).orElse(0f);
    }

    public abstract void onHit(float accuracy, float progress, float volume);

    private Stream<RecipeHolder<AnvilRecipe>> getAllRecipes() {
        if (level == null) return Stream.empty();

        RecipeManager recipeManager = level.getRecipeManager();

        return recipeManager.getAllRecipesFor(MILFRecipeTypes.ANVIL).stream().filter(recipePredicate);
    }

    public Optional<RecipeHolder<AnvilRecipe>> getValidRecipe(SingleRecipeInput input) {
        if (level == null) return Optional.empty();

        return getAllRecipes().filter(holder -> holder.value().matches(input, level)).findFirst();
    }

    public float getHitProgress(float accuracy) {
        return Mth.clamp(getBaseHit() * hitMultiplier, getBaseHit(), 1f);
    }

    public boolean canNextHitCraft(float accuracy) {
        return recipeProgress + getHitProgress(accuracy) >= 1;
    }

    public void handleHit(float accuracy, float volume) {
        if (level == null) return;

        if (accuracy < 0) {
            if (hitMultiplier != 1f) {
                hitMultiplier = 1;
                setChanged();
            }

            return;
        }

        recipeProgress = Mth.approach(recipeProgress, 1, getHitProgress(accuracy));

        if (accuracy == 1) {
            hitMultiplier = Mth.approach(hitMultiplier, maxSpeedMultiplier, 0.5f);
        } else {
            hitMultiplier = 1;
        }

        if (recipeProgress == 1) {
            recipeProgress = 0;
            onHit(accuracy, recipeProgress, hitMultiplier);
            craft();

        } else {
            regenerateSeed();
            onHit(accuracy, recipeProgress, hitMultiplier);

        }
        setChanged();
    }

    public void craft() {
        if (currentRecipeId == null) {
            return;
        }

        var currentRecipe = level.getRecipeManager().byKey(currentRecipeId);
        if (currentRecipe.isEmpty()) return;

        var recipe = currentRecipe.get().value();

        if (!(recipe instanceof AnvilRecipe anvilRecipe)) {
            return;
        }

        ItemStack output = anvilRecipe.output().copy();

        for (int i = 0; i < output.getCount(); ++i) {
            Block.popResourceFromFace(level, worldPosition, Direction.UP, output.copyWithCount(1));
        }


        setItem(0, ItemStack.EMPTY);

    }

    public void regenerateSeed() {

        if (level == null) return;

        for (int i = getContainerSize() - 1; i >= 0; i--) {
            ItemStack stack = getItem(i);

            if (!stack.isEmpty()) {
                Integer seed = stack.get(MILFDataComponents.RANDOM_SEED);
                if (seed != null) {
                    stack.set(MILFDataComponents.RANDOM_SEED, seed + level.random.nextInt(-26, 26));

                } else {
                    stack.set(MILFDataComponents.RANDOM_SEED, level.random.nextInt(109, 109109));

                }
            }

        }


    }

    @Override
    public int getMaxStackSize() {
        if (currentRecipeId == null) return super.getMaxStackSize();
        var holder = getValidRecipe(new SingleRecipeInput(getItem(0).copyWithCount(64)));
        return holder.map(anvilRecipeRecipeHolder -> anvilRecipeRecipeHolder.value().input().count()).orElseGet(super::getMaxStackSize);
    }

    @Override
    public void setChanged() {
        super.setChanged();

    }

}
