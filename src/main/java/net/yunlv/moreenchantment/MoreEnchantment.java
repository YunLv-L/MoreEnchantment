package net.yunlv.moreenchantment;

import net.yunlv.moreenchantment.command.MoreEnchantCommand;
import net.yunlv.moreenchantment.conflict.ConflictRules;
import net.yunlv.moreenchantment.element.Elements;
import net.yunlv.moreenchantment.enchant.DynamicEnchantLoader;
import net.yunlv.moreenchantment.enchant.EnchantRegistry;
import net.yunlv.moreenchantment.item.EnchantStore;
import net.yunlv.moreenchantment.listener.AcquisitionListener;
import net.yunlv.moreenchantment.listener.ApplyListener;
import net.yunlv.moreenchantment.listener.CombatListener;
import net.yunlv.moreenchantment.listener.LoreRefreshListener;
import net.yunlv.moreenchantment.listener.SetBonusListener;
import net.yunlv.moreenchantment.listener.ToolListener;
import net.yunlv.moreenchantment.telemetry.BStats;
import net.yunlv.moreenchantment.util.Cooldown;
import net.yunlv.moreenchantment.util.FallTracker;
import net.yunlv.moreenchantment.util.HasteTask;
import net.yunlv.moreenchantment.util.HomingArrows;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class MoreEnchantment extends JavaPlugin {
   private static MoreEnchantment instance;
   private EnchantRegistry registry;
   private ConflictRules conflicts;
   private EnchantStore store;
   private Cooldown cooldowns;
   private HomingArrows homingArrows;
   private boolean internalDamage;
   private BukkitTask fallTask;
   private HasteTask hasteTask;
   private DynamicEnchantLoader dynamic;
   private Elements elements;

   public MoreEnchantment() {
   }

   public void onEnable() {
      instance = this;
      this.saveDefaultConfig();
      this.cooldowns = new Cooldown();
      this.store = new EnchantStore(this);
      this.registry = new EnchantRegistry(this);
      this.dynamic = new DynamicEnchantLoader(this);
      this.dynamic.reload(this.registry);
      this.elements = new Elements(this);
      this.homingArrows = new HomingArrows(this);
      this.hasteTask = new HasteTask(this);
      this.conflicts = new ConflictRules(this);
      this.fallTask = Bukkit.getScheduler().runTaskTimer(this, FallTracker::tick, 1L, 1L);
      Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
      Bukkit.getPluginManager().registerEvents(new ToolListener(this), this);
      Bukkit.getPluginManager().registerEvents(new ApplyListener(this), this);
      Bukkit.getPluginManager().registerEvents(new AcquisitionListener(this), this);
      Bukkit.getPluginManager().registerEvents(new LoreRefreshListener(this), this);
      Bukkit.getPluginManager().registerEvents(new SetBonusListener(this), this);
      MoreEnchantCommand command = new MoreEnchantCommand(this);
      PluginCommand pluginCommand = this.getCommand("moreenchant");
      if (pluginCommand != null) {
         pluginCommand.setExecutor(command);
         pluginCommand.setTabCompleter(command);
      }

      this.homingArrows.start();
      this.hasteTask.start();
      this.getLogger().info("已加载 " + this.registry.all().size() + " 个自定义附魔。");
      BStats.start(this);
   }

   public boolean internalDamage() {
      return this.internalDamage;
   }

   public void runInternal(Runnable action) {
      boolean previous = this.internalDamage;
      this.internalDamage = true;

      try {
         action.run();
      } finally {
         this.internalDamage = previous;
      }
   }

   public void onDisable() {
      BStats.shutdown();
      if (this.homingArrows != null) {
         this.homingArrows.stop();
      }

      if (this.hasteTask != null) {
         this.hasteTask.stop();
      }

      if (this.fallTask != null) {
         this.fallTask.cancel();
         this.fallTask = null;
      }
   }

   public void reloadEverything() {
      this.reloadConfig();
      this.cooldowns.clear();
      if (this.homingArrows != null) {
         this.homingArrows.stop();
         this.homingArrows.start();
      }

      if (this.hasteTask != null) {
         this.hasteTask.stop();
         this.hasteTask.start();
      }

      this.registry = new EnchantRegistry(this);
      if (this.dynamic != null) {
         this.dynamic.reload(this.registry);
      }

      if (this.elements != null) {
         this.elements.reload();
      }

      if (this.conflicts == null) {
         this.conflicts = new ConflictRules(this);
      } else {
         this.conflicts.reload();
      }
   }

   public static MoreEnchantment instance() {
      return instance;
   }

   public DynamicEnchantLoader dynamic() {
      return this.dynamic;
   }

   public Elements elements() {
      return this.elements;
   }

   public ConflictRules conflicts() {
      return this.conflicts;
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
      return ChatColor.translateAlternateColorCodes('&', prefix + text);
   }
}
