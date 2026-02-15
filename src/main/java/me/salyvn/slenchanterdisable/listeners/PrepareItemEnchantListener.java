package me.salyvn.slenchanterdisable.listeners;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.utils.EnchantUtils;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;

/**
 * Replaces blocked enchantment offers in the enchanting table with allowed ones.
 */
public class PrepareItemEnchantListener implements Listener {

    private final SlEnchanterDisablePlugin plugin;

    public PrepareItemEnchantListener(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerPrepEnchant(PrepareItemEnchantEvent e) {
        for (EnchantmentOffer offer : e.getOffers()) {
            if (offer == null) {
                continue;
            }

            if (!Boolean.TRUE.equals(plugin.getBlockedEnchants().get(offer.getEnchantment()))) {
                continue;
            }

            // This enchantment is blocked - find a replacement
            Enchantment replacement = EnchantUtils.pickReplacement(plugin, e.getItem(), offer.getCost());
            if (replacement == null) {
                continue; // No valid replacement, leave as-is
            }

            int level = EnchantUtils.calculateLevel(offer.getCost(), replacement.getMaxLevel());
            offer.setEnchantment(replacement);
            offer.setEnchantmentLevel(level);
        }

        e.getEnchanter().updateInventory();
    }
}
