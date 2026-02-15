package me.salyvn.slenchanterdisable.listeners;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.gui.EdGuiHolder;
import me.salyvn.slenchanterdisable.utils.EnchantUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles clicks in the enchantment toggle GUI and merchant inventory blocking.
 */
public class ItemClickListener implements Listener {

    private final SlEnchanterDisablePlugin plugin;

    public ItemClickListener(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerClickItem(InventoryClickEvent e) {
        // Handle our custom GUI via InventoryHolder (no fragile title matching)
        if (e.getInventory().getHolder() instanceof EdGuiHolder) {
            handleGuiClick(e);
            return;
        }

        // Handle merchant inventory - block disabled enchants from villager trades
        handleMerchantClick(e);
    }

    private void handleGuiClick(InventoryClickEvent e) {
        e.setCancelled(true);

        ItemStack item = e.getCurrentItem();
        if (item == null || item.getType() != Material.ENCHANTED_BOOK) {
            return;
        }

        if (!(item.getItemMeta() instanceof EnchantmentStorageMeta itemMeta)) {
            return;
        }

        var storedEnchants = itemMeta.getStoredEnchants();
        if (storedEnchants.isEmpty()) {
            return;
        }

        Enchantment enchant = storedEnchants.keySet().iterator().next();
        boolean currentlyBlocked = Boolean.TRUE.equals(plugin.getBlockedEnchants().get(enchant));

        // Toggle state
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());

        if (currentlyBlocked) {
            // Enable it
            lore.add(Component.text("ENABLED", NamedTextColor.GREEN, TextDecoration.BOLD));
            lore.add(Component.text("Click to ", NamedTextColor.GRAY)
                .append(Component.text("Disable", NamedTextColor.RED)));
            plugin.getBlockedEnchants().put(enchant, false);
            plugin.getAllowedEnchants().addIfAbsent(enchant);
        } else {
            // Disable it
            lore.add(Component.text("DISABLED", NamedTextColor.RED, TextDecoration.BOLD));
            lore.add(Component.text("Click to ", NamedTextColor.GRAY)
                .append(Component.text("Enable", NamedTextColor.GREEN)));
            plugin.getBlockedEnchants().put(enchant, true);
            plugin.getAllowedEnchants().remove(enchant);
        }

        itemMeta.lore(lore);
        item.setItemMeta(itemMeta);

        Player p = (Player) e.getWhoClicked();
        p.updateInventory();
        p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);

        // Mark dirty instead of saving immediately (fixes console spam)
        plugin.markConfigDirty();
    }

    private void handleMerchantClick(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) {
            return;
        }
        if (e.getClickedInventory().getType() != InventoryType.MERCHANT) {
            return;
        }

        ItemStack item = e.getCurrentItem();
        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        Player p = (Player) e.getWhoClicked();

        // Bypass permission skips merchant restrictions too
        if (EnchantUtils.hasBypass(p)) {
            return;
        }

        // Check stored enchants on books
        if (item.getItemMeta() instanceof EnchantmentStorageMeta storageMeta) {
            for (Enchantment en : storageMeta.getStoredEnchants().keySet()) {
                if (!plugin.getAllowedEnchants().contains(en)) {
                    p.sendMessage(Component.text("That enchantment is disabled.", NamedTextColor.RED));
                    e.setCancelled(true);
                    return;
                }
            }
        }

        // Check regular enchants
        for (Enchantment en : item.getEnchantments().keySet()) {
            if (!plugin.getAllowedEnchants().contains(en)) {
                p.sendMessage(Component.text("That enchantment is disabled.", NamedTextColor.RED));
                e.setCancelled(true);
                return;
            }
        }
    }
}
