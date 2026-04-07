package de.dami22.dKeyShop;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;

public class KeyShopCommand implements CommandExecutor
{
    private final DKeyShop plugin;
    
    public KeyShopCommand(final DKeyShop plugin) {
        this.plugin = plugin;
    }
    
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf(ChatColor.RED) + "Dieser Befehl ist nur f\u00fcr Spieler!");
            return true;
        }
        final Player player = (Player)sender;
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!player.hasPermission("dkeyshop.admin")) {
                player.sendMessage(String.valueOf(ChatColor.RED) + "Daf\u00fcr hast du keine Berechtigung.");
                return true;
            }
            this.plugin.reloadConfig();
            player.sendMessage(String.valueOf(ChatColor.GREEN) + "dKeyShop Konfiguration neu geladen!");
            return true;
        }
        else {
            if (args.length != 0) {
                player.sendMessage(String.valueOf(ChatColor.RED) + "Falsche Nutzung. Benutze: /keyshop oder /keyshop reload");
                return true;
            }
            if (!player.hasPermission("dkeyshop.use")) {
                player.sendMessage(String.valueOf(ChatColor.RED) + "Daf\u00fcr hast du keine Berechtigung.");
                return true;
            }
            new KeyShopGUI(this.plugin, player).openInventory();
            return true;
        }
    }
}
