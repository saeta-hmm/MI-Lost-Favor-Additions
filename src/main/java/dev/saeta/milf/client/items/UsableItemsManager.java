package dev.saeta.milf.client.items;

import com.mojang.blaze3d.platform.InputConstants;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.items.fire_striker.FireStrikerUseHandler;
import dev.saeta.milf.client.items.ms_s_second_order.MSSSecondOrderUseHandler;
import dev.saeta.milf.client.items.potsherd.PotsherdUseHandler;
import dev.saeta.milf.client.items.stone_nose.StoneNoseUseHandler;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class UsableItemsManager {

    private static AbstractUsableItemHandler currentItemHandler;

    private static Map<Item, Supplier<AbstractUsableItemHandler>> itemToHandlerMap;
    private static Map<TagKey<Item>, Supplier<AbstractUsableItemHandler>> tagToHandlerMap;

    private static void init() {

        if(itemToHandlerMap!= null) return;

        itemToHandlerMap = new HashMap<>();
        itemToHandlerMap.put(MILFItems.POTSHERD.get(), PotsherdUseHandler::new);
        itemToHandlerMap.put(MILFItems.FIRE_STRIKER.get(), FireStrikerUseHandler::new);


        tagToHandlerMap = new HashMap<>();
        tagToHandlerMap.put(MILFItemTags.REALITY_DESTABILIZERS, MSSSecondOrderUseHandler::new);
        tagToHandlerMap.put(MILFItemTags.STONE_NOSES, StoneNoseUseHandler::new);

    }

    @SubscribeEvent
    public static void handleClick(InputEvent.MouseButton.Pre event){

        Player player = Minecraft.getInstance().player;

        if(player == null){return;}
        if(currentItemHandler == null){
            if(Minecraft.getInstance().screen == null && event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT && event.getAction() == InputConstants.PRESS){
                currentItemHandler = getCurrentItemHandler(player);
                if(currentItemHandler != null){
                    currentItemHandler.onStart();
                }
            }
        } else {
            if(event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT ){

                if(currentItemHandler.onRightClick(event.getAction() == InputConstants.PRESS))event.setCanceled(true);

            }else if(event.getButton() == InputConstants.MOUSE_BUTTON_LEFT){

                if(currentItemHandler.onLeftClick(event.getAction() == InputConstants.PRESS))event.setCanceled(true);

            }
        }


    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event){
        if(currentItemHandler != null){
            currentItemHandler.onTick();
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if(currentItemHandler != null){
            currentItemHandler.onRenderHand(event);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if(currentItemHandler != null){
            currentItemHandler.onRenderLevelStage(event);
        }
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Post event) {
        if(currentItemHandler != null){
            currentItemHandler.onRenderFrame(event);
        }
    }

    @SubscribeEvent
    public static void handleInteractions(InputEvent.MouseButton.InteractionKeyMappingTriggered event){
        if(currentItemHandler != null){
            currentItemHandler.handleInteractions(event);
        }
    }


    public static void explodeCurrentHandler(){
        currentItemHandler = null;
    }

    private static AbstractUsableItemHandler getCurrentItemHandler(Player player){
        init();
        ItemStack stack = player.getMainHandItem();
        if(itemToHandlerMap.get(stack.getItem()) != null){
            return itemToHandlerMap.get(stack.getItem()).get();
        }

        for (var entry : tagToHandlerMap.entrySet()) {
            if (stack.is(entry.getKey())) {
                return entry.getValue().get();
            }
        }

        return null;
    }

}
