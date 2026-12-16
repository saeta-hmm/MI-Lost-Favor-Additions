package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import dev.saeta.milf.recipes.crafting_platform.CraftingPlatformRecipe;
import dev.saeta.milf.util.ServerScheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.List;

public record FillCraftingPlatformPayload(BlockPos pos, ResourceLocation recipeId) implements CustomPacketPayload {

    public final static Type<FillCraftingPlatformPayload> TYPE = new Type<>(MILostFavor.locate("fill_crafting_platform"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FillCraftingPlatformPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, FillCraftingPlatformPayload::pos,
            ResourceLocation.STREAM_CODEC, FillCraftingPlatformPayload::recipeId,
            FillCraftingPlatformPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<FillCraftingPlatformPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();
            BlockPos blockPos = payload.pos;
            ResourceLocation recipeId = payload.recipeId;

            Runnable[] runnables = new Runnable[5];

            for (int i = 0; i < 5; i++) {
                int finalI = i;
                runnables[i] = () -> {
                    level.playSound(
                            null,
                            blockPos,
                            SoundEvents.CHISELED_BOOKSHELF_INSERT,
                            SoundSource.BLOCKS,
                            0.6f + 0.1f* finalI,
                            0.4f+0.3f* finalI
                    );
                };
            }

            ServerScheduler.scheduleTaskBundle(2, runnables);

            ServerScheduler.scheduleTask(10, ()-> {
                BlockEntity blockEntity = level.getBlockEntity(blockPos);

                if(!(blockEntity instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity)) return;

                var holder = level.getRecipeManager().byKey(recipeId);
                if (holder.isEmpty() || !(holder.get().value() instanceof CraftingPlatformRecipe craftingPlatformRecipe)) {
                    return;
                }



                for (int i = 0; i < 27; i++) {
                    ItemStack existing = craftingPlatformBlockEntity.getItem(i);
                    if (!existing.isEmpty()) {
                        if (!player.getInventory().add(existing)) {
                            return;
                        }
                        craftingPlatformBlockEntity.setItem(i, ItemStack.EMPTY);
                    }
                }

                List<Ingredient> recipeIngredients = craftingPlatformRecipe.ingredients();

                Direction direction = player.getDirection().getOpposite();

                for (int slot = 0; slot < 27; slot++) {
                    Ingredient ingredient = recipeIngredients.get(slot);
                    if (ingredient.isEmpty()) continue;

                    ItemStack foundStack = ItemStack.EMPTY;
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack inventoryStack = player.getInventory().getItem(i);
                        if (inventoryStack.isEmpty() || !ingredient.test(inventoryStack)) continue;

                        foundStack = inventoryStack.split(1);

                        break;
                    }

                    if (!foundStack.isEmpty()) {
                        craftingPlatformBlockEntity.setItem(CraftingPlatformBlockEntity.rotateSlotIndex(slot, direction), foundStack);
                    }
                }

                craftingPlatformBlockEntity.setChanged();
                player.containerMenu.broadcastChanges();
            });


        };
    }
}
