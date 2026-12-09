package dev.saeta.milf.compat.emi.items;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.saeta.milf.data.Deposit;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFRegistryKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public class StoneNoseEmiItem {

    public static void register(EmiRegistry registry){

        Item baseStoneNose = MILFItems.STONE_NOSE.get();


        registry.setDefaultComparison(
                baseStoneNose,
                Comparison.compareData(emiStack -> emiStack.get(MILFDataComponents.DEPOSIT_ID.get()))
        );

        ClientLevel level = Minecraft.getInstance().level;
        if(level == null){return;}

        Registry<Deposit> depositRegistry = level.registryAccess().registry(MILFRegistryKeys.DEPOSITS).orElse(null);
        if(depositRegistry == null){return;}


        for (Map.Entry<ResourceKey<Deposit>, Deposit> entry : depositRegistry.entrySet()) {
            ItemStack stoneNose = new ItemStack(MILFItems.STONE_NOSE.get());
            stoneNose.set(MILFDataComponents.DEPOSIT_ID.get(), entry.getKey().location());

            registry.addEmiStackAfter(EmiStack.of(stoneNose), emiStack -> emiStack.isEqual(EmiStack.of(baseStoneNose)));

        }
    }

}
