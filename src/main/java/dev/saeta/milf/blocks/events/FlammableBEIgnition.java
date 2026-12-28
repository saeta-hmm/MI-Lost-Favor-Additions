package dev.saeta.milf.blocks.events;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.FlammableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)

public class FlammableBEIgnition {

    @SubscribeEvent
    public static void onBlockToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() == ItemAbilities.FIRESTARTER_LIGHT) {
            BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
            if (blockEntity instanceof FlammableBlockEntity flammableBlockEntity) {

                if (flammableBlockEntity.canBeIgnited() && !flammableBlockEntity.isLit()) {

                    if (!event.isSimulated()) {
                        flammableBlockEntity.ignite();
                    }

                    event.setFinalState(event.getLevel().getBlockState(event.getPos()));
                }


            }
        }
    }
}
