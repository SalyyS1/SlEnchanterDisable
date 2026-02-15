package me.salyvn.slenchanterdisable.utils;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utility methods for enchantment operations.
 */
public class EnchantUtils {

    private static final int MAX_REPLACEMENT_ATTEMPTS = 50;

    // Enchantments not obtainable from enchanting table
    private static final List<String> TREASURE_ONLY_KEYS = List.of(
        "vanishing_curse", "binding_curse", "frost_walker",
        "mending", "soul_speed", "swift_sneak",
        "wind_burst", "density", "breach"
    );

    /**
     * Pick a replacement enchantment for a blocked one.
     * Returns null if no valid replacement found (caller must handle).
     */
    public static Enchantment pickReplacement(SlEnchanterDisablePlugin plugin, ItemStack item, long seed) {
        List<Enchantment> allowed = plugin.getAllowedEnchants();
        if (allowed.isEmpty()) {
            return null;
        }

        ThreadLocalRandom rand = ThreadLocalRandom.current();

        for (int attempt = 0; attempt < MAX_REPLACEMENT_ATTEMPTS; attempt++) {
            int index = rand.nextInt(allowed.size());
            Enchantment candidate = allowed.get(index);

            // Skip treasure-only enchants (not obtainable from table)
            if (TREASURE_ONLY_KEYS.contains(candidate.getKey().getKey())) {
                continue;
            }

            // Must be applicable to the item (books accept anything)
            if (item.getType() == Material.BOOK || candidate.canEnchantItem(item)) {
                return candidate;
            }
        }

        return null; // No valid replacement found
    }

    /**
     * Calculate enchantment level based on cost and max level.
     * Fixed integer division: (cost * maxLevel) / 30 instead of (cost / 30) * maxLevel.
     */
    public static int calculateLevel(int cost, int maxLevel) {
        int level = (cost * maxLevel) / 30;
        if (level < 1) {
            return 1;
        }
        return Math.min(level, maxLevel);
    }

    /**
     * Strip disabled enchantments from an item.
     * Handles both regular enchantments and stored enchants on books.
     * Shared utility to avoid code duplication across listeners.
     */
    public static void stripDisabledEnchants(SlEnchanterDisablePlugin plugin, ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        List<Enchantment> allowed = plugin.getAllowedEnchants();

        // Strip regular enchantments
        List<Enchantment> toRemove = new ArrayList<>(item.getEnchantments().keySet());
        for (Enchantment en : toRemove) {
            if (!allowed.contains(en)) {
                item.removeEnchantment(en);
            }
        }

        // Strip stored enchantments on enchanted books
        if (item.getItemMeta() instanceof EnchantmentStorageMeta storageMeta) {
            List<Enchantment> storedToRemove = new ArrayList<>(storageMeta.getStoredEnchants().keySet());
            boolean changed = false;
            for (Enchantment en : storedToRemove) {
                if (!allowed.contains(en)) {
                    storageMeta.removeStoredEnchant(en);
                    changed = true;
                }
            }
            if (changed) {
                item.setItemMeta(storageMeta);
            }
        }
    }

    /**
     * Check if a player has bypass permission (skip enchant stripping).
     */
    public static boolean hasBypass(Player player) {
        return player != null && player.hasPermission("slenchanterdisable.bypass");
    }
}
