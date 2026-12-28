package dev.saeta.milf.client;

import dev.saeta.handbaglib.client.UsableItemsManager;
import dev.saeta.milf.client.blocks.basin.StoneBasinUseHandler;
import dev.saeta.milf.client.items.chisel.ChiselUseHandler;
import dev.saeta.milf.client.items.fire_striker.FireStrikerUseHandler;
import dev.saeta.milf.client.items.grappling_gun.GrapplingGunUseHandler;
import dev.saeta.milf.client.items.ms_s_second_order.MSSSecondOrderUseHandler;
import dev.saeta.milf.client.items.potsherd.PotsherdUseHandler;
import dev.saeta.milf.client.items.stone_nose.StoneNoseUseHandler;
import dev.saeta.milf.client.pottery.PotteryUseHandler;
import dev.saeta.milf.recipes.shaping.PotteryRecipe;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public class MILFClientUseHandlers {

    public static void register(FMLClientSetupEvent event) {

        UsableItemsManager.registerItem(event, MILFItems.POTSHERD, PotsherdUseHandler::new);
        UsableItemsManager.registerItem(event, MILFItems.FIRE_STRIKER, FireStrikerUseHandler::new);
        UsableItemsManager.registerItem(event, MILFItems.GRAPPLING_GUN, GrapplingGunUseHandler::new);


        UsableItemsManager.registerItemTag(event, MILFItemTags.REALITY_DESTABILIZERS, MSSSecondOrderUseHandler::new);
        UsableItemsManager.registerItemTag(event, MILFItemTags.STONE_NOSES, StoneNoseUseHandler::new);
        UsableItemsManager.registerItemTag(event, MILFItemTags.CHISELS, ChiselUseHandler::new);


        UsableItemsManager.registerBlock(event, MILFBlocks.MOLDED_BLOCK, PotteryUseHandler::new);
        UsableItemsManager.registerBlock(event, MILFBlocks.STONE_BASIN, StoneBasinUseHandler::getNewInstance);

        UsableItemsManager.registerRecipeBlockHandler(event, ((recipeManager, blockSupplierMap) -> {

            for (RecipeHolder<PotteryRecipe> holder : recipeManager.getAllRecipesFor(MILFRecipeTypes.POTTERY)) {

                for (ItemStack itemStack : holder.value().input().getItems()) {
                    if (itemStack.getItem() instanceof BlockItem blockItem) {
                        blockSupplierMap.put(blockItem.getBlock(), PotteryUseHandler::new);
                    }
                }

            }

        }));


    }

}
