package dev.saeta.milf.registries;

import com.mojang.serialization.Codec;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.networking.data.MultiFluidContents;
import dev.saeta.milf.networking.data.StoredItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MILostFavor.MOD_ID);

    public static DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID = DATA_COMPONENTS.register(
            "fluid", () -> DataComponentType.<SimpleFluidContent>builder()
                    .persistent(SimpleFluidContent.CODEC)
                    .networkSynchronized(SimpleFluidContent.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<MultiFluidContents>> FLUIDS = DATA_COMPONENTS.register(
            "fluids", () -> DataComponentType.<MultiFluidContents>builder()
                    .persistent(MultiFluidContents.CODEC)
                    .networkSynchronized(MultiFluidContents.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<StoredItem>> CAST_RESULT = DATA_COMPONENTS.register(
            "cast_result", () -> DataComponentType.<StoredItem>builder()
                    .persistent(StoredItem.CODEC)
                    .networkSynchronized(StoredItem.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<StoredItem>> SINGLE_STACK = DATA_COMPONENTS.register(
            "single_stack", () -> DataComponentType.<StoredItem>builder()
                    .persistent(StoredItem.CODEC)
                    .networkSynchronized(StoredItem.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> STACKS = DATA_COMPONENTS.register(
            "stacks", () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> IS_HORIZONTAL = DATA_COMPONENTS.register(
            "is_horizontal", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RANDOM_SEED = DATA_COMPONENTS.register(
            "random_seed", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> DEPOSIT_ID = DATA_COMPONENTS.register(
            "deposit_id", () -> DataComponentType.<ResourceLocation>builder()
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FIRING_PROGRESS = DATA_COMPONENTS.register(
            "firing_progress", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> BLOCK_POS = DATA_COMPONENTS.register(
            "block_pos", () -> DataComponentType.<BlockPos>builder()
                    .persistent(BlockPos.CODEC)
                    .networkSynchronized(BlockPos.STREAM_CODEC)
                    .build()
    );

    public static DeferredHolder<DataComponentType<?>, DataComponentType<ResourceKey<Level>>> DIMENSION = DATA_COMPONENTS.register(
            "dimension", () -> DataComponentType.<ResourceKey<Level>>builder()
                    .persistent(ResourceKey.codec(Registries.DIMENSION))
                    .networkSynchronized(ResourceKey.streamCodec(Registries.DIMENSION))
                    .build()
    );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
