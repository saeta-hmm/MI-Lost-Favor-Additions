package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.items.*;
import dev.saeta.milf.items.grecall_concoction.GrecallConcoctionT1Item;
import dev.saeta.milf.items.grecall_concoction.GrecallConcoctionT2Item;
import dev.saeta.milf.items.mi.BigBulkyDrillItem;
import dev.saeta.milf.items.mi.ClunkyDrillItem;
import dev.saeta.milf.items.recall_concoction.RecallConcoctionItem;
import dev.saeta.milf.items.tools.MILFToolTiers;
import dev.saeta.milf.items.tools.MilfKnifeItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MILostFavor.MOD_ID);

    public static final DeferredItem<Item> RAW_HIDE = ITEMS.register("raw_hide", () -> new Item(new Item.Properties()));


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

    public static final DeferredItem<Item> STONE_HAMMER = ITEMS.register("stone_hammer", () -> new Item(new Item.Properties().stacksTo(1).durability(109)));
    public static final DeferredItem<Item> FLINT_CHISEL = ITEMS.register("flint_chisel", () -> new ChiselItem(new Item.Properties().stacksTo(1).durability(64)));

    public static final DeferredItem<Item> FLINT_KNIFE = ITEMS.register("flint_knife", () -> new MilfKnifeItem(MILFToolTiers.FLINT, new Item.Properties().stacksTo(1), -1));
    public static final DeferredItem<Item> LEAD_KNIFE = ITEMS.register("lead_knife", () -> new MilfKnifeItem(MILFToolTiers.LEAD, new Item.Properties().stacksTo(1), -0.5f));
    public static final DeferredItem<Item> BRONZE_KNIFE = ITEMS.register("bronze_knife", () -> new MilfKnifeItem(MILFToolTiers.BRONZE, new Item.Properties().stacksTo(1), -0.5f));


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
