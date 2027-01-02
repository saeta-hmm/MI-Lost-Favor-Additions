package dev.saeta.milf.loot.modifier;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class AddItemToBlockLootModifier extends LootModifier {

    public static final MapCodec<AddItemToBlockLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            LootModifier.codecStart(instance).and(instance.group(
                    ItemStack.CODEC.fieldOf("item").forGetter(AddItemToBlockLootModifier::getItemStack),
                    TagKey.hashedCodec(Registries.BLOCK).fieldOf("block_tag").forGetter(AddItemToBlockLootModifier::getBlockTAg)

                    )).apply(instance, AddItemToBlockLootModifier::new)
    );

    private final ItemStack itemStack;
    private final TagKey<Block> blockTag;

    public AddItemToBlockLootModifier(LootItemCondition[] conditionsIn, ItemStack itemStack, TagKey<Block> block) {
        super(conditionsIn);
        this.itemStack = itemStack;
        this.blockTag = block;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public TagKey<Block> getBlockTAg() {
        return blockTag;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        BlockState blockState = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if(blockState != null && blockState.is(blockTag)) {
            generatedLoot.add(itemStack.copy());
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
