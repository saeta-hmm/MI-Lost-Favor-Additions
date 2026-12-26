package dev.saeta.milf.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.blocks.basin.StoneBasinUseHandler;
import dev.saeta.milf.client.items.chisel.ChiselUseHandler;
import dev.saeta.milf.client.items.fire_striker.FireStrikerUseHandler;
import dev.saeta.milf.client.items.grappling_gun.GrapplingGunUseHandler;
import dev.saeta.milf.client.items.ms_s_second_order.MSSSecondOrderUseHandler;
import dev.saeta.milf.client.items.potsherd.PotsherdUseHandler;
import dev.saeta.milf.client.items.stone_nose.StoneNoseUseHandler;
import dev.saeta.milf.client.pottery.PotteryUseHandler;
import dev.saeta.milf.recipes.shaping.PotteryRecipe;
import dev.saeta.milf.registries.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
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

    private static Map<Block, Supplier<AbstractUsableItemHandler>> blockToHandlerMap;
    private static Map<TagKey<Block>, Supplier<AbstractUsableItemHandler>> blockTagToHandlerMap;

    private static void initItems() {

        if(itemToHandlerMap!= null) return;

        itemToHandlerMap = new HashMap<>();
        itemToHandlerMap.put(MILFItems.POTSHERD.get(), PotsherdUseHandler::new);
        itemToHandlerMap.put(MILFItems.FIRE_STRIKER.get(), FireStrikerUseHandler::new);
        itemToHandlerMap.put(MILFItems.GRAPPLING_GUN.get(), GrapplingGunUseHandler::new);


        tagToHandlerMap = new HashMap<>();
        tagToHandlerMap.put(MILFItemTags.REALITY_DESTABILIZERS, MSSSecondOrderUseHandler::new);
        tagToHandlerMap.put(MILFItemTags.STONE_NOSES, StoneNoseUseHandler::new);
        tagToHandlerMap.put(MILFItemTags.CHISELS, ChiselUseHandler::new);

    }

    private static void initBlocks() {

        if(blockToHandlerMap!= null) return;


        blockToHandlerMap = new HashMap<>();
        blockToHandlerMap.put(MILFBlocks.MOLDED_BLOCK.get(), PotteryUseHandler::new);
        blockToHandlerMap.put(MILFBlocks.STONE_BASIN.get(), StoneBasinUseHandler::getNewInstance);

        blockTagToHandlerMap = new HashMap<>();

        initRecipeBlocks();

    }

    private static void initRecipeBlocks(){
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();

        for(RecipeHolder<PotteryRecipe> holder : recipeManager.getAllRecipesFor(MILFRecipeTypes.POTTERY)){

            for(ItemStack itemStack : holder.value().input().getItems()){
                if(itemStack.getItem() instanceof BlockItem blockItem){
                    blockToHandlerMap.put(blockItem.getBlock(), PotteryUseHandler::new);
                }
            }

        }
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event){
        blockToHandlerMap = null;
        blockTagToHandlerMap = null;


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
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Post event) {
        if(currentItemHandler != null){
            currentItemHandler.onRenderGuiLayer(event);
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
        initItems();
        ItemStack stack = player.getMainHandItem();
        if(stack.isEmpty()){
            return getEmptyHandHandler(player);
        }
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

    private static AbstractUsableItemHandler getEmptyHandHandler(Player player){
        Minecraft minecraft = Minecraft.getInstance();
        HitResult hitResult = minecraft.hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState blockState = level.getBlockState(pos);

            return getHandlerFromBlockState(blockState);
        }

        return null;
    }

    private static AbstractUsableItemHandler getHandlerFromBlockState(BlockState blockState){
        initBlocks();

        if(blockToHandlerMap.get(blockState.getBlock()) != null){
            return blockToHandlerMap.get(blockState.getBlock()).get();
        }

        for (var entry : blockTagToHandlerMap.entrySet()) {
            if (blockState.is(entry.getKey())) {
                return entry.getValue().get();
            }
        }

        return null;
    }

}
