package de.dami22.dKeyShop;

import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.ChatColor;
import org.bukkit.event.Listener;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.Plugin;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.java.JavaPlugin;

public class DKeyShop extends JavaPlugin
{
    private static DKeyShop instance;
    private Economy econ;
    
    public DKeyShop() {
        this.econ = null;
    }
    
    public void onEnable() {
        (DKeyShop.instance = this).saveDefaultConfig();
        if (!this.setupEconomy()) {
            this.getLogger().severe("=======================================");
            this.getLogger().severe("  DKeyShop Deaktiviert: Vault oder ");
            this.getLogger().severe("  ein Economy Plugin nicht gefunden!");
            this.getLogger().severe("=======================================");
            this.getServer().getPluginManager().disablePlugin((Plugin)this);
            return;
        }
        this.getCommand("keyshop").setExecutor((CommandExecutor)new KeyShopCommand(this));
        this.getServer().getPluginManager().registerEvents((Listener)new KeyShopGUIListener(this), (Plugin)this);
        this.getLogger().info(String.valueOf(ChatColor.GREEN) + "dKeyShop Version 1.0 erfolgreich aktiviert!");
    }
    
    public void onDisable() {
        this.getLogger().info(String.valueOf(ChatColor.RED) + "dKeyShop deaktiviert!");
    }
    
    private boolean setupEconomy() {
        if (this.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        final RegisteredServiceProvider<Economy> rsp = (RegisteredServiceProvider<Economy>)this.getServer().getServicesManager().getRegistration((Class)Economy.class);
        if (rsp == null) {
            return false;
        }
        this.econ = (Economy)rsp.getProvider();
        return this.econ != null;
    }
    
    public String formatPriceShort(final double value) {
        if (value >= 1.0E9) {
            return String.format("%.1f", value / 1.0E9);
        }
        if (value >= 1000000.0) {
            if (value % 1000000.0 == 0.0) {
                return String.format("%.0f", value / 1000000.0);
            }
            return String.format("%.1f", value / 1000000.0);
        }
        else {
            if (value < 1000.0) {
                return String.format("%.0f", value);
            }
            if (value % 1000.0 == 0.0) {
                return String.format("%.0f", value / 1000.0);
            }
            return String.format("%.1f", value / 1000.0);
        }
    }
    
    public static DKeyShop getInstance() {
        return DKeyShop.instance;
    }
    
    public Economy getEconomy() {
        return this.econ;
    }
}
