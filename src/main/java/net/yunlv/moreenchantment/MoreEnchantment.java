/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package net.yunlv.moreenchantment;

import net.yunlv.moreenchantment.command.MoreEnchantCommand;
import net.yunlv.moreenchantment.enchant.EnchantRegistry;
import net.yunlv.moreenchantment.item.EnchantStore;
import net.yunlv.moreenchantment.listener.AcquisitionListener;
import net.yunlv.moreenchantment.listener.ApplyListener;
import net.yunlv.moreenchantment.listener.CombatListener;
import net.yunlv.moreenchantment.listener.ToolListener;
import net.yunlv.moreenchantment.util.Cooldown;
import net.yunlv.moreenchantment.util.HomingArrows;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class MoreEnchantment
extends JavaPlugin {
    private EnchantRegistry registry;
    private EnchantStore store;
    private Cooldown cooldowns;
    private HomingArrows homingArrows;

    public void onEnable() {
        this.saveDefaultConfig();
        this.cooldowns = new Cooldown();
        this.store = new EnchantStore(this);
        this.registry = new EnchantRegistry(this);
        this.homingArrows = new HomingArrows(this);
        Bukkit.getPluginManager().registerEvents((Listener)new CombatListener(this), (Plugin)this);
        Bukkit.getPluginManager().registerEvents((Listener)new ToolListener(this), (Plugin)this);
        Bukkit.getPluginManager().registerEvents((Listener)new ApplyListener(this), (Plugin)this);
        Bukkit.getPluginManager().registerEvents((Listener)new AcquisitionListener(this), (Plugin)this);
        MoreEnchantCommand command = new MoreEnchantCommand(this);
        PluginCommand pluginCommand = this.getCommand("moreenchant");
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)command);
            pluginCommand.setTabCompleter((TabCompleter)command);
        }
        this.homingArrows.start();
        this.getLogger().info("\u5df2\u52a0\u8f7d " + this.registry.all().size() + " \u4e2a\u81ea\u5b9a\u4e49\u9644\u9b54\u3002");
    }

    public void onDisable() {
        if (this.homingArrows != null) {
            this.homingArrows.stop();
        }
    }

    public void reloadEverything() {
        this.reloadConfig();
        this.cooldowns.clear();
        if (this.homingArrows != null) {
            this.homingArrows.stop();
            this.homingArrows.start();
        }
        this.registry = new EnchantRegistry(this);
    }

    public EnchantRegistry registry() {
        return this.registry;
    }

    public EnchantStore store() {
        return this.store;
    }

    public Cooldown cooldowns() {
        return this.cooldowns;
    }

    public HomingArrows homingArrows() {
        return this.homingArrows;
    }

    public double num(String path, double def) {
        return this.getConfig().getDouble(path, def);
    }

    public int integer(String path, int def) {
        return this.getConfig().getInt(path, def);
    }

    public boolean flag(String path, boolean def) {
        return this.getConfig().getBoolean(path, def);
    }

    public String message(String key) {
        String prefix = this.getConfig().getString("messages.prefix", "&8[&bMoreEnchantment&8] &r");
        String text = this.getConfig().getString("messages." + key, "&cMissing message: " + key);
        return ChatColor.translateAlternateColorCodes((char)'&', (String)(prefix + text));
    }
}

