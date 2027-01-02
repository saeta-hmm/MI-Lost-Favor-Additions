package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.items.*;
import dev.saeta.milf.items.grecall_concoction.GrecallConcoctionT1Item;
import dev.saeta.milf.items.grecall_concoction.GrecallConcoctionT2Item;
import dev.saeta.milf.items.mi.BigBulkyDrillItem;
import dev.saeta.milf.items.mi.ClunkyDrillItem;
import dev.saeta.milf.items.recall_concoction.RecallConcoctionItem;
import dev.saeta.milf.items.tools.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MILostFavor.MOD_ID);

    public static final DeferredItem<Item> WOODEN_BOLT = ITEMS.register("wooden_bolt", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WOODEN_PLATE = ITEMS.register("wooden_plate", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> RAW_HIDE = ITEMS.register("raw_hide", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PEBBLE = ITEMS.register("pebble", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> LEATHER_STRIP = ITEMS.register("leather_strip", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> NATURAL_TWINE = ITEMS.register("natural_twine", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PLANT_FIBERS = ITEMS.register("plant_fibers", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> BEESWAX = ITEMS.register("beeswax", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ANTLER = ITEMS.register("antler", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> TWIG = ITEMS.register("twig", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> IRON_SAW_BLADE = ITEMS.register("iron_saw_blade", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> VENISON = ITEMS.register("venison", () -> new Item(
            new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).effect(() -> new MobEffectInstance(MobEffects.HUNGER, 109*2, 0), 0.28f).build()
            )
    ));

    public static final DeferredItem<Item> COOKED_VENISON = ITEMS.register("cooked_venison", () -> new Item(
            new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(9).saturationModifier(0.7f).build()
            )
    ));

    public static final DeferredItem<Item> BASKET = ITEMS.register("basket", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> BONE_NEEDLE = ITEMS.register("bone_needle", () -> new Item(new Item.Properties().stacksTo(1).durability(35)));
    public static final DeferredItem<Item> NEEDLE = ITEMS.register("needle", () -> new Item(new Item.Properties().stacksTo(1).durability(109)));

    public static final DeferredItem<Item> STONE_MORTAR_AND_PESTLE = ITEMS.register("stone_mortar_and_pestle", () -> new Item(new Item.Properties().stacksTo(1).durability(109*2)));
    public static final DeferredItem<Item> BRICK_MOLD = ITEMS.register("brick_mold", () -> new Item(new Item.Properties().stacksTo(1).durability(109*3)));

    public static final DeferredItem<Item> FIRE_CLAY_BALL = ITEMS.register("fire_clay_ball", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> POTTERY_CLAY_BALL = ITEMS.register("pottery_clay_ball", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> UNFIRED_BRICK = ITEMS.register("unfired_brick", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> UNFIRED_FIRE_CLAY_BRICK = ITEMS.register("unfired_fire_clay_brick", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> WOODEN_AXE_HEAD = ITEMS.register("wooden_axe_head", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WOODEN_HAMMER_HEAD = ITEMS.register("wooden_hammer_head", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WOODEN_HOE_HEAD = ITEMS.register("wooden_hoe_head", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WOODEN_PICKAXE_HEAD = ITEMS.register("wooden_pickaxe_head", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WOODEN_SHOVEL_HEAD = ITEMS.register("wooden_shovel_head", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WOODEN_SWORD_BLADE = ITEMS.register("wooden_sword_blade", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> STONE_ROD = ITEMS.register("stone_rod", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> IRON_BLOOM = ITEMS.register("iron_bloom", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CRUSHED_COPPER = ITEMS.register("crushed_copper", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CRUSHED_GOLD = ITEMS.register("crushed_gold", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CRUSHED_IRON = ITEMS.register("crushed_iron", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CRUSHED_LEAD = ITEMS.register("crushed_lead", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CRUSHED_TIN = ITEMS.register("crushed_tin", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> BRONZE_AXE_HEAD = ITEMS.register("bronze_axe_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BRONZE_HAMMER_HEAD = ITEMS.register("bronze_hammer_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BRONZE_HOE_HEAD = ITEMS.register("bronze_hoe_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BRONZE_PICKAXE_HEAD = ITEMS.register("bronze_pickaxe_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BRONZE_SHOVEL_HEAD = ITEMS.register("bronze_shovel_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BRONZE_SWORD_BLADE = ITEMS.register("bronze_sword_blade", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> LEAD_AXE_HEAD = ITEMS.register("lead_axe_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LEAD_HAMMER_HEAD = ITEMS.register("lead_hammer_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LEAD_HOE_HEAD = ITEMS.register("lead_hoe_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LEAD_PICKAXE_HEAD = ITEMS.register("lead_pickaxe_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LEAD_SHOVEL_HEAD = ITEMS.register("lead_shovel_head", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LEAD_SWORD_BLADE = ITEMS.register("lead_sword_blade", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> POTSHERD = ITEMS.register("potsherd", () -> new PotsherdItem(new Item.Properties().stacksTo(39)));

    public static final DeferredItem<WaterskinItem> WATERSKIN = ITEMS.register("waterskin", () -> new WaterskinItem(new Item.Properties().stacksTo(1)));


    public static final DeferredItem<Item> FIRESTARTER = ITEMS.register("firestarter", () -> new FirestarterItem(new Item.Properties().stacksTo(1).durability(8)));
    public static final DeferredItem<Item> FIRE_STRIKER = ITEMS.register("fire_striker", () -> new FireStrikerItem(new Item.Properties().stacksTo(1).durability(32)));

    public static final DeferredItem<Item> FLINT_SPEAR = ITEMS.register("flint_spear", () -> new MILFSpearItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1), 0.5f));

    public static final DeferredItem<Item> FLINT_CHISEL = ITEMS.register("flint_chisel", () -> new MILFChiselItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1), -2));
    public static final DeferredItem<Item> LEAD_CHISEL = ITEMS.register("lead_chisel", () -> new MILFChiselItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -1.5f));
    public static final DeferredItem<Item> BRONZE_CHISEL = ITEMS.register("bronze_chisel", () -> new MILFChiselItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -1f));

    public static final DeferredItem<Item> STONE_HAMMER = ITEMS.register("stone_hammer", () -> new MILFHammerItem(MILFToolTiers.STONE, new Item.Properties().stacksTo(1), 0));
    public static final DeferredItem<Item> LEAD_HAMMER = ITEMS.register("lead_hammer", () -> new MILFHammerItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), 0.5f));
    public static final DeferredItem<Item> BRONZE_HAMMER = ITEMS.register("bronze_hammer", () -> new MILFHammerItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), 1.5f));

    public static final DeferredItem<Item> SHARP_FLINT = ITEMS.register("sharp_flint", () -> new MilfKnifeItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1).durability(68), -2));
    public static final DeferredItem<Item> FLINT_KNIFE = ITEMS.register("flint_knife", () -> new MilfKnifeItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1), -1));
    public static final DeferredItem<Item> LEAD_KNIFE = ITEMS.register("lead_knife", () -> new MilfKnifeItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -0.5f));
    public static final DeferredItem<Item> BRONZE_KNIFE = ITEMS.register("bronze_knife", () -> new MilfKnifeItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -0.5f));

    public static final DeferredItem<Item> FLINT_AXE = ITEMS.register("flint_axe", () -> new MILFAxeItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1), 1.5f));
    public static final DeferredItem<Item> LEAD_AXE = ITEMS.register("lead_axe", () -> new MILFAxeItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), 2f));
    public static final DeferredItem<Item> BRONZE_AXE = ITEMS.register("bronze_axe", () -> new MILFAxeItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), 2f));

    public static final DeferredItem<Item> FLINT_PICKAXE = ITEMS.register("flint_pickaxe", () -> new MILFPickaxeItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1), -1));
    public static final DeferredItem<Item> LEAD_PICKAXE = ITEMS.register("lead_pickaxe", () -> new MILFPickaxeItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -0.5f));
    public static final DeferredItem<Item> BRONZE_PICKAXE = ITEMS.register("bronze_pickaxe", () -> new MILFPickaxeItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -0.5f));

    public static final DeferredItem<Item> LEAD_SWORD = ITEMS.register("lead_sword", () -> new MILFSwordItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), 1f));
    public static final DeferredItem<Item> BRONZE_SWORD = ITEMS.register("bronze_sword", () -> new MILFSwordItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), 1.5f));

    public static final DeferredItem<Item> LEAD_HOE = ITEMS.register("lead_hoe", () -> new MILFHoeItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -0.5f));
    public static final DeferredItem<Item> BRONZE_HOE = ITEMS.register("bronze_hoe", () -> new MILFHoeItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -0.5f));

    public static final DeferredItem<Item> LEAD_SHOVEL = ITEMS.register("lead_shovel", () -> new MILFShovelItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -0.5f));
    public static final DeferredItem<Item> BRONZE_SHOVEL = ITEMS.register("bronze_shovel", () -> new MILFShovelItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -0.5f));

    public static final DeferredItem<Item> LEAD_SAW = ITEMS.register("lead_saw", () -> new MILFSawItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -0.5f));
    public static final DeferredItem<Item> BRONZE_SAW = ITEMS.register("bronze_saw", () -> new MILFSawItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -0.5f));

    public static final DeferredItem<Item> STONE_NOSE = ITEMS.register("stone_nose", () -> new StoneNoseItem(new Item.Properties().stacksTo(7 + 1)));
    public static final DeferredItem<Item> NOSEAMINATION = ITEMS.register("noseamination", () -> new NoseaminationItem(new Item.Properties().stacksTo(7 + 1)));

    public static final DeferredItem<Item> CLUNKY_DRILL = ITEMS.register("clunky_drill", () -> new ClunkyDrillItem(new Item.Properties().stacksTo(1).component(MILFDataComponents.IS_HORIZONTAL, true)));
    public static final DeferredItem<Item> BIG_BULKY_DRILL = ITEMS.register("big_bulky_drill", () -> new BigBulkyDrillItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> MI_UPGRADER = ITEMS.register("mi_upgrader", () -> new MIUpgraderItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> MI_REPLACER = ITEMS.register("mi_replacer", () -> new MIReplacerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BOUND_SPIRIT = ITEMS.register("bound_spirit", () -> new Item(new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(6).saturationModifier(1f).alwaysEdible().build())));
    public static final DeferredItem<Item> RECALL_CONCOCTION = ITEMS.register("recall_concoction", () -> new RecallConcoctionItem(new Item.Properties().stacksTo(17)));
    public static final DeferredItem<Item> GRECALL_CONCOCTION_T1 = ITEMS.register("grecall_concoction_t1", () -> new GrecallConcoctionT1Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> GRECALL_CONCOCTION_T2 = ITEMS.register("grecall_concoction_t2", () -> new GrecallConcoctionT2Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> MS_S_SECOND_ORDER = ITEMS.register("ms_s_second_order", () -> new MSSSecondOrderItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> REALITY_DESTABILIZER = ITEMS.register("reality_destabilizer", () -> new Item(new Item.Properties().stacksTo(1).durability(109)));
    public static final DeferredItem<Item> GRAPPLING_GUN = ITEMS.register("grappling_gun", () -> new GrapplingGunItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> ZIPPED_ZIPLINE = ITEMS.register("zipped_zipline", () -> new Item(new Item.Properties().stacksTo(19)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

}
