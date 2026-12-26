package dev.saeta.milf.util;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Materials {

    public record Withdrawal(List<ItemStack> missing, List<Taken> taken) {

        public boolean isComplete() {
            return missing.isEmpty();
        }

        public void refund() {
            for (Taken part : taken) {
                part.source().giveBack(part.stack());
            }

            taken.clear();
        }
    }

    public record Taken(MaterialSource source, ItemStack stack) {}

    public static List<MaterialSource> sources(Player player, int keptInOffhand) {
        return List.of(new InventorySource(player, keptInOffhand));
    }

    public static List<ItemStack> missing(Player player, List<SizedIngredient> required, int keptInOffhand) {
        if (player.isCreative()) return new ArrayList<>();

        return missing(orderedSources(player, keptInOffhand), totals(required));
    }

    public static Withdrawal withdraw(Player player, List<SizedIngredient> required, int keptInOffhand) {
        if (player.isCreative()) return new Withdrawal(new ArrayList<>(), new ArrayList<>());

        List<MaterialSource> sources = orderedSources(player, keptInOffhand);
        List<SizedIngredient> totals = totals(required);
        Withdrawal withdrawal = new Withdrawal(missing(sources, totals), new ArrayList<>());

        if (!withdrawal.isComplete()) return withdrawal;

        for (SizedIngredient wanted : totals) {
            int left = wanted.count();

            for (MaterialSource source : sources) {
                if (left <= 0) break;

                for (ItemStack stack : source.take(wanted.ingredient(), left)) {
                    left -= stack.getCount();
                    withdrawal.taken().add(new Taken(source, stack));
                }
            }

            if (left > 0) withdrawal.missing().add(display(wanted.ingredient(), left));
        }

        if (!withdrawal.isComplete()) withdrawal.refund();

        return withdrawal;
    }

    public static Withdrawal withdrawStacks(Player player, List<ItemStack> required) {
        List<SizedIngredient> requiredIngredients = new ArrayList<>();
        for (ItemStack stack : required) {
            requiredIngredients.add(new SizedIngredient(Ingredient.of(stack), stack.getCount()));
        }
        return withdraw(player, requiredIngredients, 0);
    }

    private static List<MaterialSource> orderedSources(Player player, int keptInOffhand) {
        List<MaterialSource> sources = new ArrayList<>(sources(player, keptInOffhand));

        if (keptInOffhand > 0) sources.add(new KeptOffhandSource(player, keptInOffhand));

        return sources;
    }

    private static List<ItemStack> missing(List<MaterialSource> sources, List<SizedIngredient> totals) {
        List<ItemStack> missing = new ArrayList<>();

        for (SizedIngredient wanted : totals) {
            int left = wanted.count();

            for (MaterialSource source : sources) {
                if (left <= 0) break;

                left -= source.count(wanted.ingredient(), left);
            }

            if (left > 0) missing.add(display(wanted.ingredient(), left));
        }

        return missing;
    }

    private static List<SizedIngredient> totals(List<SizedIngredient> required) {
        Map<Ingredient, Integer> totals = new LinkedHashMap<>();

        for (SizedIngredient wanted : required) {
            totals.merge(wanted.ingredient(), wanted.count(), Integer::sum);
        }

        return totals.entrySet().stream()
                .sorted(Comparator.comparingInt(entry -> entry.getKey().getItems().length))
                .map(entry -> new SizedIngredient(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static ItemStack display(Ingredient ingredient, int count) {
        return ingredient.getItems()[0].copyWithCount(count);
    }

    private static void addOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private record InventorySource(Player player, int keptInOffhand) implements MaterialSource {

        private int available(int slot, Ingredient wanted) {
            ItemStack stack = player.getInventory().getItem(slot);

            if (stack.isEmpty() || !wanted.test(stack)) return 0;

            return slot == Inventory.SLOT_OFFHAND ? Math.max(0, stack.getCount() - keptInOffhand) : stack.getCount();
        }

        @Override
        public int count(Ingredient wanted, int limit) {
            int found = 0;

            for (int slot = 0; slot < player.getInventory().getContainerSize() && found < limit; slot++) {
                found += available(slot, wanted);
            }

            return Math.min(found, limit);
        }

        @Override
        public List<ItemStack> take(Ingredient wanted, int amount) {
            List<ItemStack> taken = new ArrayList<>();
            int left = amount;

            for (int slot = 0; slot < player.getInventory().getContainerSize() && left > 0; slot++) {
                int fromSlot = Math.min(available(slot, wanted), left);

                if (fromSlot <= 0) continue;

                taken.add(player.getInventory().removeItem(slot, fromSlot));
                left -= fromSlot;
            }

            player.containerMenu.broadcastChanges();

            return taken;
        }

        @Override
        public void giveBack(ItemStack stack) {
            addOrDrop(player, stack);
        }
    }

    private record KeptOffhandSource(Player player, int kept) implements MaterialSource {

        @Override
        public int count(Ingredient wanted, int limit) {
            ItemStack offhand = player.getOffhandItem();

            return wanted.test(offhand) ? Math.min(Math.min(offhand.getCount(), kept), limit) : 0;
        }

        @Override
        public List<ItemStack> take(Ingredient wanted, int amount) {
            int fromOffhand = count(wanted, amount);

            if (fromOffhand <= 0) return List.of();

            ItemStack taken = player.getInventory().removeItem(Inventory.SLOT_OFFHAND, fromOffhand);
            player.containerMenu.broadcastChanges();

            return List.of(taken);
        }

        @Override
        public void giveBack(ItemStack stack) {
            if (player.getOffhandItem().isEmpty()) {
                player.getInventory().setItem(Inventory.SLOT_OFFHAND, stack);
            } else {
                addOrDrop(player, stack);
            }
        }
    }
}
