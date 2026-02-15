package me.salyvn.slenchanterdisable.commands;

import me.salyvn.slenchanterdisable.SlEnchanterDisablePlugin;
import me.salyvn.slenchanterdisable.gui.EdGuiHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles /ed command - opens enchantment toggle GUI or reloads config.
 */
public class MenuCommand implements CommandExecutor, TabCompleter {

    private final SlEnchanterDisablePlugin plugin;

    public MenuCommand(SlEnchanterDisablePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getLabel().equalsIgnoreCase("ed")) {
            return false;
        }

        // Handle /ed reload
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("slenchanterdisable.reload")) {
                sender.sendMessage(Component.text("You do not have permission to reload.", NamedTextColor.RED));
                return true;
            }
            plugin.saveConfigNow();
            plugin.reloadPluginConfig();
            sender.sendMessage(Component.text("SlEnchanterDisable config reloaded.", NamedTextColor.GREEN));
            return true;
        }

        // GUI requires a player
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command is for players only.", NamedTextColor.RED));
            return true;
        }

        if (!player.hasPermission("slenchanterdisable.admin")) {
            player.sendMessage(Component.text("You do not have permission.", NamedTextColor.RED));
            return true;
        }

        openGui(player);
        return true;
    }

    private void openGui(Player player) {
        // Use EdGuiHolder for reliable identification (no fragile title matching)
        Component title = Component.text("Select Enchants", NamedTextColor.GRAY, TextDecoration.BOLD);
        Inventory inv = Bukkit.getServer().createInventory(new EdGuiHolder(), 45, title);

        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);

        for (var entry : plugin.getBlockedEnchants().entrySet()) {
            Enchantment en = entry.getKey();
            boolean blocked = Boolean.TRUE.equals(entry.getValue());

            ItemStack book = new ItemStack(Material.ENCHANTED_BOOK, 1);
            EnchantmentStorageMeta bookMeta = (EnchantmentStorageMeta) book.getItemMeta();

            // Display name from enchantment key
            String displayName = formatEnchantName(en.getKey().getKey());
            bookMeta.displayName(Component.text(displayName, NamedTextColor.WHITE, TextDecoration.BOLD));

            // Lore: status + toggle hint
            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            if (blocked) {
                lore.add(Component.text("DISABLED", NamedTextColor.RED, TextDecoration.BOLD));
                lore.add(Component.text("Click to ", NamedTextColor.GRAY)
                    .append(Component.text("Enable", NamedTextColor.GREEN)));
            } else {
                lore.add(Component.text("ENABLED", NamedTextColor.GREEN, TextDecoration.BOLD));
                lore.add(Component.text("Click to ", NamedTextColor.GRAY)
                    .append(Component.text("Disable", NamedTextColor.RED)));
            }
            bookMeta.lore(lore);
            bookMeta.addStoredEnchant(en, en.getMaxLevel(), true);
            book.setItemMeta(bookMeta);
            inv.addItem(book);
        }

        // Help item in last slot
        ItemStack help = new ItemStack(Material.PAPER, 1);
        var helpMeta = help.getItemMeta();
        helpMeta.displayName(Component.text("-= HELP =-", NamedTextColor.WHITE, TextDecoration.BOLD));
        helpMeta.lore(List.of(
            Component.text("ENABLED = obtainable by survival players", NamedTextColor.GRAY),
            Component.text("DISABLED = not obtainable", NamedTextColor.GRAY)
        ));
        help.setItemMeta(helpMeta);
        inv.setItem(44, help);

        player.openInventory(inv);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 1 && sender.hasPermission("slenchanterdisable.reload")) {
            return List.of("reload");
        }
        return List.of();
    }

    /**
     * Convert key like "bane_of_arthropods" to "Bane Of Arthropods".
     */
    private String formatEnchantName(String key) {
        String[] parts = key.split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }
}
