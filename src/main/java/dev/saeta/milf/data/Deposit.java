package dev.saeta.milf.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.saeta.milf.registries.MILFRegistryKeys;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;

public record Deposit(String name, int color, Item oreItem, int oreTier, Optional<String> stageName) {

    public static final Codec<Deposit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(Deposit::name),
            Codec.STRING.comapFlatMap(
                    string -> DataResult.success(Integer.decode(string)),
                    integer -> String.format("#%06X", integer & 0xFFFFFF)

            ).fieldOf("color").forGetter(Deposit::color),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("display_item").forGetter(Deposit::oreItem),
            Codec.INT.fieldOf("ore_tier").forGetter(Deposit::oreTier),
            Codec.STRING.optionalFieldOf("stage_name").forGetter(Deposit::stageName)

    ).apply(instance, Deposit::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Deposit> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Deposit::name,
            ByteBufCodecs.INT, Deposit::color,
            ByteBufCodecs.registry(Registries.ITEM), Deposit::oreItem,
            ByteBufCodecs.VAR_INT, Deposit::oreTier,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), Deposit::stageName,
            Deposit::new
    );

    public String[] getDepositNames() {
        return new String[]{name, name + "_vertical"};
    }

    public static HashMap<String, Deposit> getStageToDepositMap(RegistryAccess registryAccess) {

        HashMap<String, Deposit> map = new HashMap<>();

        Registry<Deposit> deposits = registryAccess.registryOrThrow(MILFRegistryKeys.DEPOSITS);

        for (Deposit deposit : deposits) {
            deposit.stageName.ifPresent(stageName -> map.put(stageName, deposit));
        }

        return map;
    }

    public static HashSet<Deposit> getAllDeposits(RegistryAccess registryAccess) {

        Registry<Deposit> depositRegistry = registryAccess.registryOrThrow(MILFRegistryKeys.DEPOSITS);

        HashSet<Deposit> deposits = new HashSet<>();

        for (Deposit deposit : depositRegistry) {
            deposits.add(deposit);
        }

        return deposits;
    }


}
