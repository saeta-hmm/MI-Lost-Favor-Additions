package dev.saeta.milf.recipes.chopping_block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.saeta.milf.recipes.SingleRecipeInput;
import dev.saeta.milf.recipes.kiln.KilnSmeltingRecipe;
import dev.saeta.milf.registries.MILFRecipeSerializers;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public record ChoppingBlockRecipe(
        SizedIngredient input,
        ItemStack output,
        Ingredient tool
) implements Recipe<SingleRecipeInput> {


    public boolean matches(SingleRecipeInput input, Level level) {
        return input().test(input.input());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return output().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MILFRecipeSerializers.CHOPPING_BLOCK;
    }

    @Override
    public RecipeType<?> getType() {
        return MILFRecipeTypes.CHOPPING_BLOCK;
    }

    public static class Serializer implements RecipeSerializer<ChoppingBlockRecipe>{

        private final static MapCodec<ChoppingBlockRecipe> CODEC = RecordCodecBuilder.mapCodec(choppingBlockRecipeInstance -> choppingBlockRecipeInstance.group(
                SizedIngredient.FLAT_CODEC.fieldOf("input").forGetter(ChoppingBlockRecipe::input),
                ItemStack.CODEC.fieldOf("output").forGetter(ChoppingBlockRecipe::output),
                Ingredient.CODEC_NONEMPTY.fieldOf("tool").forGetter(ChoppingBlockRecipe::tool)
        ).apply(choppingBlockRecipeInstance, ChoppingBlockRecipe::new));

        private final static StreamCodec<RegistryFriendlyByteBuf, ChoppingBlockRecipe> STREAM_CODEC = StreamCodec.of(
                (buf, recipe) -> {
                    SizedIngredient.STREAM_CODEC.encode(buf, recipe.input);
                    ItemStack.STREAM_CODEC.encode(buf, recipe.output);
                    Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.tool);
                },
                buf -> new ChoppingBlockRecipe(
                        SizedIngredient.STREAM_CODEC.decode(buf),
                        ItemStack.STREAM_CODEC.decode(buf),
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buf)
                )
        );

        @Override
        public MapCodec<ChoppingBlockRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChoppingBlockRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }



}
