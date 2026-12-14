package dev.saeta.milf.networking.payloads;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.workbench.ImprovedWorkbenchScreenHandler;
import dev.saeta.milf.networking.CommonCodecs;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.CommonUtil;
import dev.saeta.milf.util.RecipeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.ArrayList;
import java.util.List;

public record ImprovedWorkbenchCraftPayload(ResourceLocation recipeId, boolean craftStack) implements CustomPacketPayload {
    public final static Type<ImprovedWorkbenchCraftPayload> TYPE = new Type<>(MILostFavor.locate("improved_workbench_craft"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ImprovedWorkbenchCraftPayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, ImprovedWorkbenchCraftPayload::recipeId,
            ByteBufCodecs.BOOL, ImprovedWorkbenchCraftPayload::craftStack,
            ImprovedWorkbenchCraftPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<ImprovedWorkbenchCraftPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();

            if(!(player.containerMenu instanceof ImprovedWorkbenchScreenHandler screenHandler)) return;

            ServerLevel level = (ServerLevel) player.level();

            var holder = level.getRecipeManager().byKey(payload.recipeId);

            if(holder.isPresent() && holder.get().value() instanceof BlueprintCraftingRecipe recipe){

                List<SizedIngredient> recipeInputs = new ArrayList<>();
                for (IngredientWithSize input : recipe.inputs) {
                    recipeInputs.add(new SizedIngredient(input.getBaseIngredient(), input.getCount()));
                }

                ItemStack carried = screenHandler.getCarried();
                Item outputItem = recipe.output.get().getItem();
                int outputCount = recipe.output.get().getCount();

                int craftCount = 1;

                if(payload.craftStack){
                    craftCount = 64 / outputCount;
                }


                for (int i = 0; i < craftCount; i++) {
                    if(RecipeUtil.checkIngredients(player.getInventory(), recipeInputs)
                            && (carried.isEmpty() || (carried.is(outputItem) && carried.getCount() + outputCount <= outputItem.getDefaultMaxStackSize()))
                    ){

                        CommonUtil.removeSizedIngredients(player, recipeInputs);
                        if(carried.is(outputItem)) {
                            carried.shrink(-recipe.output.get().getCount());
                        } else {
                            screenHandler.setCarried(new ItemStack(outputItem, outputCount));
                            carried = screenHandler.getCarried();
                        }

                    }
                }




            }


        };
    }
}
