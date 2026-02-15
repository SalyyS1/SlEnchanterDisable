package me.salyvn.slenchanterdisable;

import me.salyvn.slenchanterdisable.commands.MenuCommand;
import me.salyvn.slenchanterdisable.listeners.*;
import me.salyvn.slenchanterdisable.utils.ConfigUtils;
import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;

/**
 * SlEnchanterDisable - Disable specific enchantments on your server.
 * Supports Paper 1.21.x, Folia, and their forks.
 *
 * @author SalyVn
 */
public final class SlEnchanterDisablePlugin extends JavaPlugin {

    // Thread-safe collections for Folia compatibility
    private final ConcurrentHashMap<Enchantment, Boolean> blockedEnchants = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<Enchantment> allowedEnchants = new CopyOnWriteArrayList<>();

    private boolean foliaDetected = false;
    private volatile boolean configDirty = false;

    @Override
    public void onEnable() {
        // Detect Folia runtime
        foliaDetected = detectFolia();
        if (foliaDetected) {
            getLogger().info("Folia detected - using thread-safe mode");
        }

        // Initialize config BEFORE registering listeners (fixes C1 race condition)
        getConfig().options().copyDefaults(true);
        saveConfig();
        ConfigUtils.loadFromConfig(this);
        rebuildAllowedEnchants();

        // Register listeners AFTER state is initialized
        var pm = Bukkit.getServer().getPluginManager();
        pm.registerEvents(new PrepareItemEnchantListener(this), this);
        pm.registerEvents(new ItemClickListener(this), this);
        pm.registerEvents(new EnchantItemListener(this), this);

        if (getConfig().getBoolean("PurgeExistingDisabledEnchantedItemsToo")) {
            pm.registerEvents(new InventoryOpenListener(this), this);
            pm.registerEvents(new PlayerJoinListener(this), this);
            pm.registerEvents(new EntityPickupItemListener(this), this);
            pm.registerEvents(new PlayerConsumeItemListener(this), this);
        }

        // Register command
        var cmd = Bukkit.getServer().getPluginCommand("ed");
        if (cmd != null) {
            var menuCmd = new MenuCommand(this);
            cmd.setExecutor(menuCmd);
            cmd.setTabCompleter(menuCmd);
        }

        getLogger().info("SlEnchanterDisable v" + getDescription().getVersion() + " enabled");
    }

    @Override
    public void onDisable() {
        // Save only if changes were made (reduces unnecessary I/O)
        if (configDirty) {
            ConfigUtils.syncToConfig(this);
            configDirty = false;
        }
        getLogger().info("SlEnchanterDisable disabled");
    }

    /**
     * Reload config and rebuild caches.
     */
    public void reloadPluginConfig() {
        reloadConfig();
        blockedEnchants.clear();
        allowedEnchants.clear();
        ConfigUtils.loadFromConfig(this);
        rebuildAllowedEnchants();
        configDirty = false;
    }

    /**
     * Rebuild the allowed enchantments list from blockedEnchants map.
     */
    public void rebuildAllowedEnchants() {
        allowedEnchants.clear();
        blockedEnchants.forEach((enchant, blocked) -> {
            if (Boolean.FALSE.equals(blocked)) {
                allowedEnchants.addIfAbsent(enchant);
            }
        });
    }

    /**
     * Mark config as dirty (needs saving). Actual save happens on disable or reload.
     * This prevents console spam from saving on every GUI click.
     */
    public void markConfigDirty() {
        configDirty = true;
    }

    /**
     * Force save config now (used by reload command).
     */
    public void saveConfigNow() {
        ConfigUtils.syncToConfig(this);
        configDirty = false;
    }

    public ConcurrentHashMap<Enchantment, Boolean> getBlockedEnchants() {
        return blockedEnchants;
    }

    public CopyOnWriteArrayList<Enchantment> getAllowedEnchants() {
        return allowedEnchants;
    }

    public boolean isFolia() {
        return foliaDetected;
    }

    private static boolean detectFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
