package me.salyvn.slenchanterdisable.listeners;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.utils.EnchantUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

/**
 * Strips disabled enchantments from items when picked up.
 * Skips players with bypass permission.
 */
public class EntityPickupItemListener implements Listener {

    private final SlEnchanterDisablePlugin plugin;

    public EntityPickupItemListener(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onItemPickUp(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player player && EnchantUtils.hasBypass(player)) {
            return;
        }

        EnchantUtils.stripDisabledEnchants(plugin, e.getItem().getItemStack());
    }
}
