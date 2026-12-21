package dev.saeta.milf.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public record HighlightColorGroup(int color, HolderSet<Item> items, Optional<String> stage, Optional<String> tooltipLangKey) {
    public final static Codec<HighlightColorGroup> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(

                    Codec.STRING.comapFlatMap(
                            string -> DataResult.success(Integer.decode(string)),
                            integer -> String.format("#%06X", integer & 0xFFFFFF)

                    ).fieldOf("color").forGetter(HighlightColorGroup::color),

                    RegistryCodecs.homogeneousList(Registries.ITEM)
                            .optionalFieldOf("items", HolderSet.empty())
                            .forGetter(HighlightColorGroup::items),

                    Codec.STRING.optionalFieldOf("stage").forGetter(HighlightColorGroup::stage),
                    Codec.STRING.optionalFieldOf("tooltip").forGetter(HighlightColorGroup::tooltipLangKey)
            ).apply(instance, HighlightColorGroup::new)
    );

    public boolean requiresItem(){
        return items.size() > 0;
    }

    public boolean checkItem(ItemStack itemStack){
        return !itemStack.isEmpty() && items.contains(itemStack.getItemHolder());
    }
}
