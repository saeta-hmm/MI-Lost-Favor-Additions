package dev.saeta.milf.networking.payloads;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public record SetCraftingPlatformItemPayload(BlockPos pos, int index, float rotation) implements CustomPacketPayload {

    public final static Type<SetCraftingPlatformItemPayload> TYPE = new Type<>(MILostFavor.locate("set_crafting_platform_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetCraftingPlatformItemPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SetCraftingPlatformItemPayload::pos,
            ByteBufCodecs.INT, SetCraftingPlatformItemPayload::index,
            ByteBufCodecs.FLOAT, SetCraftingPlatformItemPayload::rotation,
            SetCraftingPlatformItemPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static IPayloadHandler<SetCraftingPlatformItemPayload> getPayloadHandler() {
        return (payload, context) -> {

            ServerPlayer player = (ServerPlayer) context.player();
            ServerLevel level = (ServerLevel) player.level();
            BlockEntity blockEntity = level.getBlockEntity(payload.pos);

            if (!(blockEntity instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity)) return;

            int index = payload.index;
            if (index < 0 || index >= craftingPlatformBlockEntity.getContainerSize()) return;

            ItemStack carried = player.containerMenu.getCarried();


            if (carried.isEmpty()) {
                if (craftingPlatformBlockEntity.getItem(index).isEmpty()) return;

                ItemStack toMove = craftingPlatformBlockEntity.getItem(index).copy();
                boolean movedAny = player.getInventory().add(toMove);

                if (movedAny) {
                    craftingPlatformBlockEntity.setItem(index, toMove.isEmpty() ? ItemStack.EMPTY : toMove);
                    craftingPlatformBlockEntity.setChanged();
                    player.containerMenu.broadcastChanges();
                    level.playSound(
                            null,
                            payload.pos,
                            SoundEvents.CHISELED_BOOKSHELF_INSERT,
                            SoundSource.BLOCKS,
                            1f,
                            1f
                    );
                }
                return;
            }

            if (craftingPlatformBlockEntity.getItem(index).isEmpty()) {
                craftingPlatformBlockEntity.setItem(index, carried.copyWithCount(1));
                craftingPlatformBlockEntity.setItemRotation(index, payload.rotation);

                SoundEvent soundEvent = SoundEvents.CHISELED_BOOKSHELF_PICKUP;

                if (carried.getItem() instanceof BlockItem blockItem) {
                    soundEvent = blockItem.getBlock().defaultBlockState().getSoundType(level, payload.pos, null).getPlaceSound();
                }
                carried.shrink(1);

                player.containerMenu.broadcastChanges();
                craftingPlatformBlockEntity.setChanged();


                level.playSound(
                        null,
                        payload.pos,
                        soundEvent,
                        SoundSource.BLOCKS,
                        1f,
                        1f
                );
            }

        };
    }
}