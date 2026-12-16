package dev.saeta.milf.recipes.crafting_platform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.saeta.milf.recipes.basin.StoneBasinRecipe;
import dev.saeta.milf.registries.MILFRecipeSerializers;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Map;

public record CraftingPlatformRecipe(
        List<Ingredient> ingredients,
        ItemStack result,
        Ingredient tool
) implements Recipe<CraftingPlatformRecipeInput> {


    @Override
    public boolean matches(CraftingPlatformRecipeInput input, Level level) {

        for (int i = 0; i < 27; i++) {
            if (!ingredients.get(i).test(input.getItem(i))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingPlatformRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MILFRecipeSerializers.CRAFTING_PLATFORM;
    }

    @Override
    public RecipeType<?> getType() {
        return MILFRecipeTypes.CRAFTING_PLATFORM;
    }

    public static class Serializer implements RecipeSerializer<CraftingPlatformRecipe> {


        private static final List<String> EMPTY_LAYER = List.of("   ", "   ", "   ");

        private static final MapCodec<CraftingPlatformRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.unboundedMap(Codec.STRING, Ingredient.CODEC_NONEMPTY).fieldOf("key").forGetter(recipe -> Map.of()),
                Codec.STRING.listOf().optionalFieldOf("bottom", EMPTY_LAYER).forGetter(recipe -> EMPTY_LAYER),
                Codec.STRING.listOf().optionalFieldOf("middle", EMPTY_LAYER).forGetter(recipe -> EMPTY_LAYER),
                Codec.STRING.listOf().optionalFieldOf("top", EMPTY_LAYER).forGetter(recipe -> EMPTY_LAYER),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CraftingPlatformRecipe::result),
                Ingredient.CODEC.fieldOf("tool").forGetter(CraftingPlatformRecipe::tool)
        ).apply(instance, Serializer::fromJson));

        private static final StreamCodec<RegistryFriendlyByteBuf, CraftingPlatformRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork,
                Serializer::fromNetwork
        );

        private static CraftingPlatformRecipe fromJson(
                Map<String, Ingredient> key,
                List<String> bottom,
                List<String> middle,
                List<String> top,
                ItemStack result,
                Ingredient tool
        ) {
            NonNullList<Ingredient> grid = NonNullList.withSize(27, Ingredient.EMPTY);
            List<List<String>> layers = List.of(bottom, middle, top);

            for (int y = 0; y < 3; y++) {
                List<String> layer = layers.get(y);
                for (int z = 0; z < 3; z++) {
                    String row = layer.get(z);
                    for (int x = 0; x < 3; x++) {
                        char symbol = row.charAt(x);
                        if (symbol == ' ') continue;

                        Ingredient ingredient = key.get(String.valueOf(symbol));
                        if (ingredient != null) {
                            grid.set(x + z * 3 + y * 9, ingredient);
                        }
                    }
                }
            }

            return new CraftingPlatformRecipe(grid, result, tool);
        }

        private static CraftingPlatformRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            NonNullList<Ingredient> grid = NonNullList.withSize(27, Ingredient.EMPTY);
            for (int i = 0; i < 27; i++) {
                grid.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            }
            return new CraftingPlatformRecipe(grid, ItemStack.STREAM_CODEC.decode(buffer), Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, CraftingPlatformRecipe recipe) {
            for (int i = 0; i < 27; i++) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredients.get(i));
            }
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.tool);
        }

        @Override
        public MapCodec<CraftingPlatformRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CraftingPlatformRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
