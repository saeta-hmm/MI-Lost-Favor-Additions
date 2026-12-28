package dev.saeta.milf.blocks.events;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.ItemHandlingBlock;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class ItemHandlerBlockOffhandIgnore {

    @SubscribeEvent
    public static void onRIghtClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();

        if (player.isShiftKeyDown()
                && event.getHand() == InteractionHand.MAIN_HAND
                && player.getMainHandItem().isEmpty()
                && player.getOffhandItem().is(MILFItemTags.OFFHAND_SNEAK_IGNORED)
                && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof ItemHandlingBlock
        ) {
            event.setUseBlock(TriState.TRUE);
        }
    }

}
