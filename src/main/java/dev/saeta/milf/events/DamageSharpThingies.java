package dev.saeta.milf.events;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.ItemHandlingBlock;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class DamageSharpThingies {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if(!(event.getPlayer() instanceof ServerPlayer player) ) return;
        if(player.isCreative()) return;

        BlockState blockState = event.getState();
        if(!blockState.is(MILFBlockTags.FIBER_PLANTS)) return;

        ItemStack stack = player.getMainHandItem();
        if(stack.is(MILFItemTags.SHARP_THINGIES) && stack.isDamageableItem()){
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }

    }
}
