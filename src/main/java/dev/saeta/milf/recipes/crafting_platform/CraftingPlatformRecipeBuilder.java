package dev.saeta.milf.recipes.crafting_platform;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipe;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class CraftingPlatformRecipeBuilder implements RecipeBuilder {

    private final List<PlaneBuilder> planes = new ArrayList<>();
    private final ItemStack output;
    private final Ingredient tool;
    private final Map<Character, Ingredient> key = Maps.newLinkedHashMap();

    private CraftingPlatformRecipeBuilder(ItemStack output, Ingredient tool) {
        this.output = output;
        this.tool = tool;
        for (int i = 0; i < 3; i++) {
            planes.add(new PlaneBuilder());
        }
    }

    public static CraftingPlatformRecipeBuilder recipe(ItemLike output){
        return new CraftingPlatformRecipeBuilder(new ItemStack(output), Ingredient.of(MILFItemTags.HAMMERS));
    }

    public static CraftingPlatformRecipeBuilder recipe(ItemLike output, Ingredient tool){
        return new CraftingPlatformRecipeBuilder(new ItemStack(output), tool);
    }


    //from ShapedRecipeBuilder
    public CraftingPlatformRecipeBuilder define(Character symbol, TagKey<Item> tag) {
        return this.define(symbol, Ingredient.of(tag));
    }

    //from ShapedRecipeBuilder
    public CraftingPlatformRecipeBuilder define(Character symbol, ItemLike item) {
        return this.define(symbol, Ingredient.of(item));
    }

    //from ShapedRecipeBuilder
    public CraftingPlatformRecipeBuilder define(Character symbol, Ingredient ingredient) {
        if (this.key.containsKey(symbol)) {
            throw new IllegalArgumentException("Symbol '" + symbol + "' is already defined!");
        } else if (symbol == ' ') {
            throw new IllegalArgumentException("Symbol ' ' (whitespace) is reserved and cannot be defined");
        } else {
            this.key.put(symbol, ingredient);
            return this;
        }
    }

    public CraftingPlatformRecipeBuilder bottom(Consumer<PlaneBuilder> builder) {
        builder.accept(planes.get(0));
        return this;
    }

    public CraftingPlatformRecipeBuilder middle(Consumer<PlaneBuilder> builder) {
        builder.accept(planes.get(1));
        return this;
    }

    public CraftingPlatformRecipeBuilder top(Consumer<PlaneBuilder> builder) {
        builder.accept(planes.get(2));
        return this;
    }


    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String groupName) {
        return this;
    }

    @Override
    public Item getResult() {
        return output.getItem();
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        CraftingPlatformRecipe craftingPlatformRecipe = new CraftingPlatformRecipe(buildPlanes(), output, tool);

        recipeOutput.accept(id, craftingPlatformRecipe, null);
    }

    @Override
    public void save(RecipeOutput recipeOutput) {
        save(recipeOutput, MILostFavor.locate("crafting_platform/" + getDefaultRecipeId(getResult()).getPath()) );
    }

    private List<Ingredient> buildPlanes() {
        List<Ingredient> ingredients = new ArrayList<>();

        for(PlaneBuilder plane : planes) {
            ingredients.addAll(plane.build(key));
        }

        return ingredients;
    }

    private ResourceLocation getDefaultRecipeId(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem());
    }

    public static class PlaneBuilder {
        private final List<String> rows = Lists.newArrayList();

        public enum Row {
            BACK(0), MIDDLE(1), FRONT(2);

            public final int index;

            Row(int index) {
                this.index = index;
            }
        }

        public enum RowPos {
            LEFT(0), MIDDLE(1), RIGHT(2);

            public final int index;

            RowPos(int index) {
                this.index = index;
            }
        }

        public PlaneBuilder() {
            rows.add("   ");
            rows.add("   ");
            rows.add("   ");
        }

        public List<Ingredient> build(Map<Character, Ingredient> key) {
            List<Ingredient> ingredients = Lists.newArrayList();
            for(String row : rows) {
                for(Character character : row.toCharArray() ) {
                    if(character == ' ') {
                        ingredients.add(Ingredient.EMPTY);
                        continue;
                    }
                    ingredients.add(key.get(character));
                }
            }
            return ingredients;
        }

        public PlaneBuilder fill(String letter) {
            String row = letter.repeat(3);
            rows.replaceAll(ignored -> row);
            return this;
        }

        public PlaneBuilder row(String letter, Row row) {
            rows.set(row.index, letter.repeat(3));
            return this;
        }

        public PlaneBuilder backRow(String letter) {
            return row(letter, Row.BACK);
        }

        public PlaneBuilder middleRow(String letter) {
            return row(letter, Row.MIDDLE);
        }

        public PlaneBuilder frontRow(String letter) {
            return row(letter, Row.FRONT);
        }

        public PlaneBuilder one(String letter, Row row, RowPos rowPos) {
            String current = rows.get(row.index);
            rows.set(row.index, current.substring(0, rowPos.index) + letter + current.substring(rowPos.index + 1));
            return this;
        }

        public PlaneBuilder corners(String letter) {
            rows.set(0, letter + rows.get(0).substring(1, 2) + letter);
            rows.set(2, letter + rows.get(2).substring(1, 2) + letter);
            return this;
        }

        public PlaneBuilder sides(String letter) {
            rows.set(0, rows.get(0).substring(0, 1) + letter + rows.get(0).substring(2, 3));
            rows.set(1, letter + rows.get(1).substring(1, 2) + letter);
            rows.set(2, rows.get(2).substring(0, 1) + letter + rows.get(2).substring(2, 3));
            return this;
        }

        public PlaneBuilder center(String letter) {
            return one(letter, Row.MIDDLE, RowPos.MIDDLE);
        }

        public PlaneBuilder front(String letter) {
            return one(letter, Row.FRONT, RowPos.MIDDLE);
        }

        public PlaneBuilder right(String letter) {
            return one(letter, Row.MIDDLE, RowPos.RIGHT);
        }

        public PlaneBuilder left(String letter) {
            return one(letter, Row.MIDDLE, RowPos.LEFT);
        }

        public PlaneBuilder back(String letter) {
            return one(letter, Row.BACK, RowPos.MIDDLE);
        }

        public PlaneBuilder plus(String letter) {
            back(letter);
            row(letter, Row.MIDDLE);
            front(letter);
            return this;
        }

        public PlaneBuilder set(List<String> plane) {
            rows.clear();
            rows.addAll(plane);
            return this;
        }
    }
}
