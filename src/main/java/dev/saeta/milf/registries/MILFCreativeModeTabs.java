package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MILostFavor.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MILF_TAB = CREATIVE_MODE_TAB.register("mi_lost_favor_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(MILFBlocks.CLAY_CRUCIBLE.get()))
                    .title(Component.translatable("itemGroup.milf"))
                    .displayItems(((itemDisplayParameters, output) -> {

                        output.accept(MILFItems.WOODEN_AXE_HEAD);
                        output.accept(MILFItems.WOODEN_HAMMER_HEAD);
                        output.accept(MILFItems.WOODEN_HOE_HEAD);
                        output.accept(MILFItems.WOODEN_PICKAXE_HEAD);
                        output.accept(MILFItems.WOODEN_SWORD_BLADE);
                        output.accept(MILFItems.WOODEN_SHOVEL_HEAD);

                        output.accept(MILFBlocks.UNFIRED_CLAY_CRUCIBLE);
                        output.accept(MILFBlocks.UNFIRED_SMALL_POT);

                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_AXE);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_HAMMER);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_HOE);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_PICKAXE);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_SWORD);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_SHOVEL);

                        output.accept(MILFBlocks.UNFIRED_CLAY_PLATE);

                        output.accept(MILFItems.POTTERY_CLAY_BALL);
                        output.accept(MILFItems.UNFIRED_BRICK);

                        output.accept(MILFItems.FIRE_CLAY_BALL);
                        output.accept(MILFItems.UNFIRED_FIRE_CLAY_BRICK);

                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_BASE);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_INGOT);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_ROD);

                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_HALF);
                        output.accept(MILFBlocks.UNFIRED_CLAY_MOLD_ANVIL_FULL);

                        output.accept(MILFBlocks.UNFIRED_BIG_POT);

                        output.accept(MILFBlocks.POTTERY_CLAY);
                        output.accept(MILFBlocks.FIRE_CLAY);


                        output.accept(MILFBlocks.CLAY_CRUCIBLE.get());

                        output.accept(MILFBlocks.CLAY_MOLD_AXE);
                        output.accept(MILFBlocks.CLAY_MOLD_HAMMER);
                        output.accept(MILFBlocks.CLAY_MOLD_HOE);
                        output.accept(MILFBlocks.CLAY_MOLD_PICKAXE);
                        output.accept(MILFBlocks.CLAY_MOLD_SWORD);
                        output.accept(MILFBlocks.CLAY_MOLD_SHOVEL);

                        output.accept(MILFBlocks.CLAY_PLATE);

                        output.accept(MILFBlocks.CLAY_MOLD_BASE);
                        output.accept(MILFBlocks.CLAY_MOLD_INGOT);
                        output.accept(MILFBlocks.CLAY_MOLD_ROD);

                        output.accept(MILFBlocks.CLAY_MOLD_ANVIL_FULL);

                        output.accept(MILFItems.IRON_BLOOM);

                        output.accept(MILFItems.CRUSHED_COPPER);
                        output.accept(MILFItems.CRUSHED_GOLD);
                        output.accept(MILFItems.CRUSHED_IRON);
                        output.accept(MILFItems.CRUSHED_LEAD);
                        output.accept(MILFItems.CRUSHED_TIN);

                        output.accept(MILFItems.STONE_ROD);

                        output.accept(MILFItems.BRONZE_AXE_HEAD);
                        output.accept(MILFItems.BRONZE_HAMMER_HEAD);
                        output.accept(MILFItems.BRONZE_HOE_HEAD);
                        output.accept(MILFItems.BRONZE_PICKAXE_HEAD);
                        output.accept(MILFItems.BRONZE_SWORD_BLADE);
                        output.accept(MILFItems.BRONZE_SHOVEL_HEAD);

                        output.accept(MILFItems.LEAD_AXE_HEAD);
                        output.accept(MILFItems.LEAD_HAMMER_HEAD);
                        output.accept(MILFItems.LEAD_HOE_HEAD);
                        output.accept(MILFItems.LEAD_PICKAXE_HEAD);
                        output.accept(MILFItems.LEAD_SWORD_BLADE);
                        output.accept(MILFItems.LEAD_SHOVEL_HEAD);

                        output.accept(MILFItems.VENISON);
                        output.accept(MILFItems.COOKED_VENISON);
                        output.accept(MILFItems.ANTLER);


                        output.accept(MILFItems.POTSHERD);
                        output.accept(MILFItems.WATERSKIN);
                        output.accept(MILFItems.RAW_HIDE);
                        output.accept(MILFItems.PEBBLE);
                        output.accept(MILFItems.LEATHER_STRIP);
                        output.accept(MILFItems.NATURAL_TWINE);
                        output.accept(MILFItems.PLANT_FIBERS);
                        output.accept(MILFItems.BEESWAX);
                        output.accept(MILFItems.WOODEN_BOLT);
                        output.accept(MILFItems.WOODEN_PLATE);
                        output.accept(MILFItems.TWIG);
                        output.accept(MILFItems.IRON_SAW_BLADE);

                        output.accept(MILFItems.BASKET);
                        output.accept(MILFItems.BRICK_MOLD);

                        output.accept(MILFItems.NEEDLE);
                        output.accept(MILFItems.BONE_NEEDLE);
                        output.accept(MILFItems.FIRESTARTER);
                        output.accept(MILFItems.FIRE_STRIKER);

                        output.accept(MILFItems.STONE_MORTAR_AND_PESTLE);
                        output.accept(MILFItems.STONE_HAMMER);

                        output.accept(MILFItems.SHARP_FLINT);
                        output.accept(MILFItems.FLINT_CHISEL);
                        output.accept(MILFItems.FLINT_KNIFE);
                        output.accept(MILFItems.FLINT_AXE);
                        output.accept(MILFItems.FLINT_PICKAXE);
                        output.accept(MILFItems.FLINT_SPEAR);

                        output.accept(MILFItems.LEAD_HAMMER);
                        output.accept(MILFItems.LEAD_CHISEL);
                        output.accept(MILFItems.LEAD_KNIFE);
                        output.accept(MILFItems.LEAD_AXE);
                        output.accept(MILFItems.LEAD_PICKAXE);
                        output.accept(MILFItems.LEAD_SWORD);
                        output.accept(MILFItems.LEAD_HOE);
                        output.accept(MILFItems.LEAD_SHOVEL);
                        output.accept(MILFItems.LEAD_SAW);

                        output.accept(MILFItems.BRONZE_HAMMER);
                        output.accept(MILFItems.BRONZE_CHISEL);
                        output.accept(MILFItems.BRONZE_KNIFE);
                        output.accept(MILFItems.BRONZE_AXE);
                        output.accept(MILFItems.BRONZE_PICKAXE);
                        output.accept(MILFItems.BRONZE_SWORD);
                        output.accept(MILFItems.BRONZE_HOE);
                        output.accept(MILFItems.BRONZE_SHOVEL);
                        output.accept(MILFItems.BRONZE_SAW);

                        output.accept(MILFBlocks.UNFIRED_KILN);

                        output.accept(MILFBlocks.KILN);
                        output.accept(MILFBlocks.CRAFTING_PLATFORM);
                        output.accept(MILFBlocks.CHOPPING_BLOCK);
                        output.accept(MILFBlocks.TANNING_RACK);

                        output.accept(MILFBlocks.UNFIRED_BLOOMERY_BASE);
                        output.accept(MILFBlocks.BLOOMERY_BASE);
                        output.accept(MILFBlocks.FIRE_FIRE_PIT);


                        output.accept(MILFBlocks.FIRE_PIT);
                        output.accept(MILFBlocks.POT_BELLOWS);
                        output.accept(MILFBlocks.ROASTING_CONTRAPTION);
                        output.accept(MILFBlocks.BRONZE_ANVIL);
                        output.accept(MILFBlocks.STONE_ANVIL);
                        output.accept(MILFBlocks.STONE_BASIN);
                        output.accept(MILFBlocks.STONE_POLE);

                        output.accept(MILFBlocks.EVERBURNING_ROOTS);
                        output.accept(MILFBlocks.EVERBURNING_ROOTS_VINE_BLOCK);
                        output.accept(MILFBlocks.EVERBURNING_ROOTS_HEART);
                        output.accept(MILFBlocks.EVERBURNING_ROOTS_VEINS);
                        output.accept(MILFBlocks.EVERBURNING_ROOTS_VINE);

                        output.accept(MILFBlocks.REDACTED_BLOCK);

                        output.accept(MILFItems.CLUNKY_DRILL);
                        output.accept(MILFItems.BIG_BULKY_DRILL);
                        output.accept(MILFItems.MI_UPGRADER);
                        output.accept(MILFItems.MI_REPLACER);

                        output.accept(MILFItems.STONE_NOSE);
                        output.accept(MILFItems.NOSEAMINATION);

                        output.accept(MILFItems.BOUND_SPIRIT);
                        output.accept(MILFItems.RECALL_CONCOCTION);
                        output.accept(MILFItems.GRECALL_CONCOCTION_T1);
                        output.accept(MILFItems.GRECALL_CONCOCTION_T2);
                        output.accept(MILFItems.MS_S_SECOND_ORDER);
                        output.accept(MILFItems.REALITY_DESTABILIZER);

                        output.accept(MILFItems.GRAPPLING_GUN);
                        output.accept(MILFItems.ZIPPED_ZIPLINE);


                        output.accept(MILFBlocks.SAETA_PLUSH);
                        output.accept(MILFBlocks.KISUNY_PLUSH);
                        output.accept(MILFBlocks.BRAZEN_BULL);
                        output.accept(MILFBlocks.ZIPLINE_POLE);


                    })).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
