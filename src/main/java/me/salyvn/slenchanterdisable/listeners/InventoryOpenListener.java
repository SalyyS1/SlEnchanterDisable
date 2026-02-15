package me.salyvn.slenchanterdisable.listeners;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.gui.EdGuiHolder;
import me.salyvn.slenchanterdisable.utils.EnchantUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Strips disabled enchantments when any inventory is opened.
 * Skips the plugin's own GUI and players with bypass permission.
 */
public class InventoryOpenListener implements Listener {

    private final SlEnchanterDisablePlugin plugin;

    public InventoryOpenListener(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerOpenAnInventory(InventoryOpenEvent e) {
        // Skip our own GUI
        if (e.getInventory().getHolder() instanceof EdGuiHolder) {
            return;
        }

        // Bypass permission check
        if (e.getPlayer() instanceof Player player && EnchantUtils.hasBypass(player)) {
            return;
        }

        for (ItemStack item : e.getInventory().getContents()) {
            EnchantUtils.stripDisabledEnchants(plugin, item);
        }
    }
}
