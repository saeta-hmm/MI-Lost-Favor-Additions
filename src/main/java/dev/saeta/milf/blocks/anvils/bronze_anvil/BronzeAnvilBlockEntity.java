package dev.saeta.milf.blocks.anvils.bronze_anvil;

import dev.saeta.milf.blocks.anvils.AbstractAnvilBlockEntity;
import dev.saeta.milf.recipes.anvil.AnvilTier;
import dev.saeta.milf.registries.MILFBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class BronzeAnvilBlockEntity extends AbstractAnvilBlockEntity {

    public BronzeAnvilBlockEntity(BlockPos pos, BlockState blockState) {
        super(MILFBlockEntities.BRONZE_ANVIL.get(), pos, blockState, holder -> {
            var tier = holder.value().tier();

            return tier == AnvilTier.STONE || tier == AnvilTier.BRONZE;
        });
        this.maxSpeedMultiplier = super.maxSpeedMultiplier * 2f;

    }


    public void onHit(float accuracy, float progress, float hitMultiplier) {

        if (level == null) return;

        level.playSound(
                null,
                worldPosition,
                SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,
                SoundSource.BLOCKS,
                0.3f,
                0.3f * hitMultiplier + (float) level.random.nextInt(1, 5) / 10
        );

    }

    @Override
    protected void onInsert(ItemStack toInsert) {
        level.playSound(
                null,
                worldPosition,
                SoundEvents.IRON_GOLEM_STEP,
                SoundSource.BLOCKS,
                1.2f,
                0.8f
        );
    }

    @Override
    protected void onExtract(ItemStack toExtract) {
        super.onExtract(toExtract);
        level.playSound(
                null,
                worldPosition,
                SoundEvents.IRON_GOLEM_STEP,
                SoundSource.BLOCKS,
                1.2f,
                0.8f
        );
    }

}
