package dev.saeta.milf.registries;

import dev.saeta.milf.data.Deposit;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class MILFRegistries {



    private static <T> Registry<T> register(ResourceKey<? extends Registry<T>> key, boolean synced) {
        return new RegistryBuilder<>(key).sync(synced).create();
    }

    public static void registerDynamicRegistries(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(MILFRegistryKeys.DEPOSITS, Deposit.CODEC, Deposit.CODEC);
    }
}
