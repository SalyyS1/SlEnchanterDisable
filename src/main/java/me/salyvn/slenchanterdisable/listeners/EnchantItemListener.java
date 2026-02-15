package me.salyvn.slenchanterdisable.listeners;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.utils.EnchantUtils;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles the actual enchantment event - removes blocked enchants from results,
 * ensures the hint enchantment is included, and resolves conflicts.
 */
public class EnchantItemListener implements Listener {

    private final SlEnchanterDisablePlugin plugin;

    public EnchantItemListener(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onItemEnchant(EnchantItemEvent e) {
        // Ensure hint enchantment is in the results
        if (!e.getEnchantsToAdd().containsKey(e.getEnchantmentHint())) {
            int level = EnchantUtils.calculateLevel(e.getExpLevelCost(), e.getEnchantmentHint().getMaxLevel());
            e.getEnchantsToAdd().put(e.getEnchantmentHint(), level);
        }

        // Collect blocked enchants to remove (avoid ConcurrentModificationException)
        List<Enchantment> toRemove = new ArrayList<>();
        for (Map.Entry<Enchantment, Integer> entry : e.getEnchantsToAdd().entrySet()) {
            if (entry.getKey() != null && Boolean.TRUE.equals(plugin.getBlockedEnchants().get(entry.getKey()))) {
                toRemove.add(entry.getKey());
            }
        }

        for (Enchantment en : toRemove) {
            e.getEnchantsToAdd().remove(en);
        }

        // Remove enchants that conflict with the hint
        Enchantment conflicted = null;
        for (Enchantment ent : e.getEnchantsToAdd().keySet()) {
            if (ent != e.getEnchantmentHint() && ent.conflictsWith(e.getEnchantmentHint())) {
                conflicted = ent;
                break;
            }
        }
        if (conflicted != null) {
            e.getEnchantsToAdd().remove(conflicted);
        }
    }
}
