package dev.saeta.milf.recipes.mi_upgrader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.saeta.milf.recipes.shaping.PotteryRecipe;
import dev.saeta.milf.registries.MILFRecipeSerializers;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;

public record MIUpgraderRecipe(
        Ingredient inputBlock,
        ItemStack outputBlock,
        List<SizedIngredient> upgradeMaterials
) implements Recipe<MIUpgraderRecipeInput> {


    @Override
    public boolean matches(MIUpgraderRecipeInput miUpgraderRecipeInput, Level level) {
        if (!inputBlock().test(miUpgraderRecipeInput.inputBlock())) return false;

        return true;

    }

    @Override
    public ItemStack assemble(MIUpgraderRecipeInput miUpgraderRecipeInput, HolderLookup.Provider provider) {
        return outputBlock.copy();
    }

    @Override
    public boolean canCraftInDimensions(int i, int i1) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return outputBlock;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MILFRecipeSerializers.MI_UPGRADER;
    }

    @Override
    public RecipeType<?> getType() {
        return MILFRecipeTypes.MI_UPGRADER;
    }

    public static class Serializer implements RecipeSerializer<MIUpgraderRecipe>{


        private final static MapCodec<MIUpgraderRecipe> CODEC = RecordCodecBuilder.mapCodec(miUpgraderRecipeInstance -> miUpgraderRecipeInstance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("input_block").forGetter(MIUpgraderRecipe::inputBlock),
                ItemStack.CODEC.fieldOf("output_block").forGetter(MIUpgraderRecipe::outputBlock),
                SizedIngredient.FLAT_CODEC.listOf().fieldOf("upgrade_materials").forGetter(MIUpgraderRecipe::upgradeMaterials)
        ).apply(miUpgraderRecipeInstance, MIUpgraderRecipe::new));

        private final static StreamCodec<RegistryFriendlyByteBuf, MIUpgraderRecipe> STREAM_CODEC = StreamCodec.of(
                (buf, recipe) -> {
                    Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.inputBlock);
                    ItemStack.STREAM_CODEC.encode(buf, recipe.outputBlock);
                    SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.upgradeMaterials);
                },
                buf -> new MIUpgraderRecipe(
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                        ItemStack.STREAM_CODEC.decode(buf),
                        SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf)
                )
        );

        @Override
        public MapCodec<MIUpgraderRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MIUpgraderRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
