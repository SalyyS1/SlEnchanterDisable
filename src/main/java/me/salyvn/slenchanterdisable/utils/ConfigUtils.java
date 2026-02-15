package me.salyvn.slenchanterdisable.utils;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;

/**
 * Handles loading/saving enchantment blocked states from config.yml.
 * Uses NamespacedKey-based lookup (1.21+ compatible).
 */
public class ConfigUtils {

    /**
     * Save current blockedEnchants map to config.
     */
    public static void syncToConfig(SlEnchanterDisablePlugin plugin) {
        plugin.getBlockedEnchants().forEach((enchant, blocked) ->
            plugin.getConfig().set("enchants." + enchant.getKey().getKey(), blocked)
        );
        plugin.saveConfig();
    }

    /**
     * Load enchantment states from config into blockedEnchants map.
     * Auto-populates missing enchantments with false (allowed).
     * Supports old legacy key format migration.
     */
    public static void loadFromConfig(SlEnchanterDisablePlugin plugin) {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("enchants");
        if (section == null) {
            section = plugin.getConfig().createSection("enchants");
        }

        // Load configured enchants
        for (String key : section.getKeys(false)) {
            Enchantment ench = resolveEnchantment(key);
            if (ench != null) {
                plugin.getBlockedEnchants().put(ench, plugin.getConfig().getBoolean("enchants." + key));
            }
        }

        // Auto-populate any missing enchantments
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        for (Enchantment ench : registry) {
            if (!plugin.getBlockedEnchants().containsKey(ench)) {
                plugin.getBlockedEnchants().put(ench, false);
                plugin.getConfig().set("enchants." + ench.getKey().getKey(), false);
            }
        }

        plugin.saveConfig();
    }

    /**
     * Resolve enchantment by key name. Supports both new format (sharpness)
     * and legacy format (DAMAGE_ALL) for config migration.
     */
    private static Enchantment resolveEnchantment(String key) {
        // Try modern key first (e.g., "sharpness")
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        Enchantment ench = registry.get(NamespacedKey.minecraft(key.toLowerCase()));
        if (ench != null) {
            return ench;
        }

        // Try legacy name mapping for old configs
        return resolveLegacyName(key);
    }

    /**
     * Map legacy Bukkit enchantment names to modern keys.
     */
    @SuppressWarnings("deprecation")
    private static Enchantment resolveLegacyName(String legacyName) {
        // Fallback: try Bukkit's deprecated getByName for old config compatibility
        return Enchantment.getByName(legacyName);
    }
}
