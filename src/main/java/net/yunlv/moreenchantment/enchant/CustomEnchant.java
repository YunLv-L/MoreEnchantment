package net.yunlv.moreenchantment.enchant;

import java.util.List;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;

public abstract class CustomEnchant {
   protected final MoreEnchantment plugin;
   private final String id;
   private final String display;
   private final EnchantTarget target;
   private final int maxLevel;

   protected CustomEnchant(MoreEnchantment plugin, String id, String display, EnchantTarget target, int maxLevel) {
      this.plugin = plugin;
      this.id = id;
      this.display = ChatColor.translateAlternateColorCodes('&', display == null ? "" : display);
      this.target = target;
      this.maxLevel = maxLevel;
   }

   public String id() {
      return this.id;
   }

   public String display() {
      return this.display;
   }

   public EnchantTarget target() {
      return this.target;
   }

   public int maxLevel() {
      return this.maxLevel;
   }

   /** 1.5：稀有度（1~5），用于点数预算与界面展示，默认 3 */
   public int tier() {
      return Math.max(1, Math.min(5, this.plugin.getConfig().getInt("enchantments." + this.id + ".tier", 3)));
   }

   public boolean enabled() {
      return this.plugin.getConfig().getBoolean("enchantments." + this.id + ".enabled", true);
   }

   public abstract String describe(int var1);

   protected double num(String key, double def) {
      return this.plugin.getConfig().getDouble("enchantments." + this.id + "." + key, def);
   }

   protected int integer(String key, int def) {
      return this.plugin.getConfig().getInt("enchantments." + this.id + "." + key, def);
   }

   protected boolean flag(String key, boolean def) {
      return this.plugin.getConfig().getBoolean("enchantments." + this.id + "." + key, def);
   }

   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
   }

   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
   }

   public void onArrowLaunch(Player shooter, Arrow arrow, int level) {
   }

   public void onArrowHit(Player shooter, Arrow arrow, LivingEntity hit, int level, EntityDamageByEntityEvent event) {
   }

   public void onThrow(Player thrower, Trident trident, int level) {
   }

   public void onThrowHit(Player thrower, Trident trident, LivingEntity hit, int level, EntityDamageByEntityEvent event) {
   }

   public void onThrowLand(Player thrower, Trident trident, int level) {
   }

   public void onBlockBreak(Player player, Block block, int level, List<ItemStack> extraDrops) {
   }

   public void onItemDamage(Player player, int level, PlayerItemDamageEvent event) {
   }

   public void onExpGain(Player player, int level, PlayerExpChangeEvent event) {
   }

   public List<ItemStack> modifyDrops(Player player, Block block, int level, List<ItemStack> drops) {
      return drops;
   }
}
