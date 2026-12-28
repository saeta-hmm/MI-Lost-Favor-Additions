package dev.saeta.milf.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Optional;

public record HighlightColorGroup(
        int color,
        HolderSet<Item> items,
        Optional<String> stage,
        Optional<String> tooltipLangKey,
        Optional<StateRequirement> state,
        boolean requiresShift
) {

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
                    Codec.STRING.optionalFieldOf("tooltip").forGetter(HighlightColorGroup::tooltipLangKey),
                    StateRequirement.CODEC.optionalFieldOf("state").forGetter(HighlightColorGroup::state),
                    Codec.BOOL.optionalFieldOf("requires_shift", false).forGetter(HighlightColorGroup::requiresShift)
            ).apply(instance, HighlightColorGroup::new)
    );

    public static final Codec<List<HighlightColorGroup>> LIST_CODEC = Codec.withAlternative(
            CODEC.listOf(),
            CODEC.xmap(List::of, List::getFirst)
    );

    public boolean requiresItem() {
        return items.size() > 0;
    }

    public boolean checkItem(ItemStack itemStack) {
        return !itemStack.isEmpty() && items.contains(itemStack.getItemHolder());
    }

    public boolean checkState(BlockState blockState) {
        return state.map(stateRequirement -> stateRequirement.matches(blockState)).orElse(true);
    }

    public record StateRequirement(String property, Optional<String> value) {
        public static final Codec<StateRequirement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("property").forGetter(StateRequirement::property),
                Codec.STRING.optionalFieldOf("value").forGetter(StateRequirement::value)
        ).apply(instance, StateRequirement::new));

        public boolean matches(BlockState blockState) {
            Property<?> stateProperty = blockState.getBlock().getStateDefinition().getProperty(property);
            if (stateProperty == null) {
                return false;
            }
            return value.map(value -> stateProperty.getValue(value)
                    .map(expected -> blockState.getValue(stateProperty).equals(expected))
                    .orElse(false)).orElse(true);
        }
    }
}
