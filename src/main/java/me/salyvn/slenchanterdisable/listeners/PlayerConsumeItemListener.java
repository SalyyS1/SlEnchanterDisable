package me.salyvn.slenchanterdisable.listeners;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.utils.EnchantUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Strips disabled enchantments from player inventory when consuming an item.
 * Skips players with bypass permission.
 */
public class PlayerConsumeItemListener implements Listener {

    private final SlEnchanterDisablePlugin plugin;

    public PlayerConsumeItemListener(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerEat(PlayerItemConsumeEvent e) {
        Player p = e.getPlayer();
        if (EnchantUtils.hasBypass(p)) {
            return;
        }

        for (ItemStack item : p.getInventory().getContents()) {
            EnchantUtils.stripDisabledEnchants(plugin, item);
        }
    }
}
