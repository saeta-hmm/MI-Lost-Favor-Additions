package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.Deposit;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class MILFRegistryKeys {

    public static final ResourceKey<Registry<Deposit>> DEPOSITS = of("deposits");

    private static <T> ResourceKey<Registry<T>> of(String name) {
        return ResourceKey.createRegistryKey(MILostFavor.locate(name));
    }
}
