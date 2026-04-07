package de.dami22.dKeyShop;

import org.bukkit.inventory.meta.ItemMeta;
import java.util.Iterator;
import org.bukkit.configuration.ConfigurationSection;
import java.util.List;
import java.util.ArrayList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.inventory.Inventory;
import org.bukkit.entity.Player;

public class KeyShopGUI
{
    private final DKeyShop plugin;
    private final Player player;
    private final Inventory inv;
    
    public KeyShopGUI(final DKeyShop plugin, final Player player) {
        this.plugin = plugin;
        this.player = player;
        final int size = plugin.getConfig().getInt("gui_size", 27);
        final String title = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("gui_title", "&8KeyShop"));
        this.inv = Bukkit.createInventory((InventoryHolder)null, size, title);
        this.setupItems();
    }
    
    private void setupItems() {
        final ConfigurationSection keysSection = this.plugin.getConfig().getConfigurationSection("keys");
        if (keysSection == null) {
            return;
        }
        for (final String keyId : keysSection.getKeys(false)) {
            final ConfigurationSection keyConfig = keysSection.getConfigurationSection(keyId);
            final int slot = keyConfig.getInt("slot");
            final String materialName = keyConfig.getString("item.material", "STONE");
            Material material = Material.getMaterial(materialName.toUpperCase());
            if (material == null) {
                material = Material.STONE;
            }
            final ItemStack keyItem = new ItemStack(material);
            final ItemMeta meta = keyItem.getItemMeta();
            final String displayName = keyConfig.getString("item.name");
            if (displayName != null) {
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));
            }
            final List<String> rawLore = keyConfig.getStringList("item.lore");
            final List<String> coloredLore = new ArrayList<String>();
            for (final String line : rawLore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore((List)coloredLore);
            keyItem.setItemMeta(meta);
            this.inv.setItem(slot, keyItem);
        }
    }
    
    public Inventory getInventory() {
        return this.inv;
    }
    
    public void openInventory() {
        this.player.openInventory(this.inv);
    }
}
