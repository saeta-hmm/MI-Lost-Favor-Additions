package dev.saeta.milf.items;

import com.b1n_ry.yigd.components.GraveComponent;
import com.b1n_ry.yigd.data.DeathInfoManager;
import com.b1n_ry.yigd.data.GraveStatus;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.util.GraveUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class BoundSpirit {

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if(event.isEndConquered()) return;
        if(event.getEntity().level().isClientSide()) return;

        GraveComponent lastGrave = GraveUtil.getLastGrave(event.getEntity());

        if(lastGrave != null) {
            BlockPos gravePos = lastGrave.getPos();
            var graveDim = lastGrave.getWorldRegistryKey();

            ItemStack boundSpirit = new ItemStack(MILFItems.BOUND_SPIRIT.asItem());

            boundSpirit.set(MILFDataComponents.BLOCK_POS, gravePos);
            boundSpirit.set(MILFDataComponents.DIMENSION, graveDim);

            event.getEntity().getInventory().add(boundSpirit);

        }

    }

}
