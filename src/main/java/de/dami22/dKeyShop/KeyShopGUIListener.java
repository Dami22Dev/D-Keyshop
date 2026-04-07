package de.dami22.dKeyShop;

import java.util.Iterator;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.Listener;

public class KeyShopGUIListener implements Listener
{
    private final DKeyShop plugin;
    
    public KeyShopGUIListener(final DKeyShop plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onInventoryClick(final InventoryClickEvent event) {
        if (event.getClickedInventory() == null) {
            return;
        }
        final String shopTitle = ChatColor.translateAlternateColorCodes('&', this.plugin.getConfig().getString("gui_title", "&8KeyShop"));
        if (event.getView().getTitle().equals(shopTitle)) {
            event.setCancelled(true);
            if (event.getClickedInventory().equals((Object)event.getView().getTopInventory()) && event.getWhoClicked() instanceof Player && event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                this.handleKeyPurchase((Player)event.getWhoClicked(), event.getSlot());
            }
        }
    }
    
    private void handleKeyPurchase(final Player player, final int clickedSlot) {
        final ConfigurationSection keysSection = this.plugin.getConfig().getConfigurationSection("keys");
        if (keysSection == null) {
            return;
        }
        final String successColor = this.plugin.getConfig().getString("messages.success_color", "&a");
        final String errorColor = this.plugin.getConfig().getString("messages.error_color", "&c");
        final String successSoundName = this.plugin.getConfig().getString("sounds.success_sound", "ENTITY_EXPERIENCE_ORB_PICKUP");
        final float successVolume = (float)this.plugin.getConfig().getDouble("sounds.success_volume", 1.0);
        final float successPitch = (float)this.plugin.getConfig().getDouble("sounds.success_pitch", 1.5);
        final String errorSoundName = this.plugin.getConfig().getString("sounds.error_sound", "BLOCK_NOTE_BLOCK_DIDGERIDOO");
        final float errorVolume = (float)this.plugin.getConfig().getDouble("sounds.error_volume", 1.0);
        final float errorPitch = (float)this.plugin.getConfig().getDouble("sounds.error_pitch", 0.5);
        for (String keyId : keysSection.getKeys(false)) {
            final ConfigurationSection keyConfig = keysSection.getConfigurationSection(keyId);
            final int slot = keyConfig.getInt("slot");
            if (slot == clickedSlot) {
                final double price = keyConfig.getDouble("price");
                final String command = keyConfig.getString("command");
                final String keyName = keyConfig.getString("item.name", "Unknown Key");
                final double playerBalance = this.plugin.getEconomy().getBalance((OfflinePlayer)player);
                final String formattedPrice = this.plugin.formatPriceShort(price);
                final String formattedBalance = this.plugin.formatPriceShort(playerBalance);
                if (playerBalance >= price) {
                    this.plugin.getEconomy().withdrawPlayer((OfflinePlayer)player, price);
                    final String executedCommand = command.replace("%player%", player.getName());
                    Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), executedCommand);
                    final String successMsgTemplate = this.plugin.getConfig().getString("messages.purchase_success");
                    final String finalMessage = successMsgTemplate.replace("%success_color%", successColor).replace("%key_name%", keyName).replace("%price%", formattedPrice);
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', finalMessage));
                    try {
                        player.playSound(player.getLocation(), Sound.valueOf(successSoundName.toUpperCase()), successVolume, successPitch);
                    }
                    catch (final IllegalArgumentException e) {
                        this.plugin.getLogger().warning("Ung\u00fcltiger Erfolgs-Sound: " + successSoundName);
                    }
                    player.closeInventory();
                }
                else {
                    final String errorMsgTemplate = this.plugin.getConfig().getString("messages.no_money");
                    final String finalMessage2 = errorMsgTemplate.replace("%error_color%", errorColor).replace("%price%", formattedPrice).replace("%balance%", formattedBalance);
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', finalMessage2));
                    try {
                        player.playSound(player.getLocation(), Sound.valueOf(errorSoundName.toUpperCase()), errorVolume, errorPitch);
                    }
                    catch (final IllegalArgumentException e2) {
                        this.plugin.getLogger().warning("Ung\u00fcltiger Fehler-Sound: " + errorSoundName);
                    }
                }
            }
        }
    }
}
