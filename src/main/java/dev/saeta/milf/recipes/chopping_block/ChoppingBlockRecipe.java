package dev.saeta.milf.recipes.chopping_block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.saeta.milf.recipes.SingleInputRecipe;
import dev.saeta.milf.recipes.SingleInputToolRecipe;
import dev.saeta.milf.recipes.SingleRecipeInput;
import dev.saeta.milf.recipes.fire_pit.FirePitCookingRecipe;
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
) implements SingleInputToolRecipe {

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MILFRecipeSerializers.CHOPPING_BLOCK;
    }

    @Override
    public RecipeType<?> getType() {
        return MILFRecipeTypes.CHOPPING_BLOCK;
    }

    public static class Serializer extends SingleInputToolRecipe.Serializer<ChoppingBlockRecipe>{
        public Serializer(){
            super(ChoppingBlockRecipe::new);
        }
    }

}
