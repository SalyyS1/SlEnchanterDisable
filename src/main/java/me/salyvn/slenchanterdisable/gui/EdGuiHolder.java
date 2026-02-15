package me.salyvn.slenchanterdisable.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Custom InventoryHolder for the enchantment selection GUI.
 * Used to identify plugin GUI without fragile title string matching.
 */
public class EdGuiHolder implements InventoryHolder {

    @Override
    public Inventory getInventory() {
        return null;
    }
}
