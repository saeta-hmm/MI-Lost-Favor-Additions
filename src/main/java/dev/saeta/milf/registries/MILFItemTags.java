package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class MILFItemTags {

    public static final TagKey<Item> HAMMERS = milf("hammers");
    public static final TagKey<Item> CHISELS = milf("chisels");
    public static final TagKey<Item> KNIVES = milf("knives");
    public static final TagKey<Item> NEEDLES = milf("needles");
    public static final TagKey<Item> SAWS = milf("saws");

    public static final TagKey<Item> SHARP_THINGIES = milf("sharp_thingies");

    public static final TagKey<Item> FIRE_PIT_PLATE_CAN_HOLD = milf("fire_pit_plate_can_hold");
    public static final TagKey<Item> CERAMIC = milf("ceramic");
    public static final TagKey<Item> MOLDS = milf("molds");
    public static final TagKey<Item> PLACEABLE_CLAY_BALLS = milf("placeable_clay_balls");
    public static final TagKey<Item> OFFHAND_SNEAK_IGNORED = milf("offhand_sneak_ignored");
    public static final TagKey<Item> GRECALL_CONCOCTIONS = milf("grecall_concoctions");
    public static final TagKey<Item> STONE_NOSES = milf("stone_noses");
    public static final TagKey<Item> REALITY_DESTABILIZERS = milf("reality_destabilizers");

    public static final TagKey<Item> BLOOMERY_COALS = milf("bloomery_coals");
    public static final TagKey<Item> STICKS = milf("sticks");

    public static final TagKey<Item> C_LIGNITE_COALS = c("gems/lignite_coal");
    public static final TagKey<Item> C_HAMMERS = c("hammers");
    public static final TagKey<Item> C_KNIVES = c("knives");


    private static TagKey<Item> milf(String id) {
        return TagKey.create(Registries.ITEM, MILostFavor.locate(id));
    }

    private static TagKey<Item> c(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", id));
    }
}
