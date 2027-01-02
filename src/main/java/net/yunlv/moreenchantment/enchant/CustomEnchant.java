package net.yunlv.moreenchantment.enchant;

import java.util.List;
import net.yunlv.moreenchantment.MoreEnchantment;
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

   protected CustomEnchant(MoreEnchantment var1, String var2, String var3, EnchantTarget var4, int var5) {
      this.plugin = var1;
      this.id = var2;
      this.display = var3;
      this.target = var4;
      this.maxLevel = var5;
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

   public boolean enabled() {
      return this.plugin.getConfig().getBoolean("enchantments." + this.id + ".enabled", true);
   }

   public abstract String describe(int var1);

   protected double num(String var1, double var2) {
      return this.plugin.getConfig().getDouble("enchantments." + this.id + "." + var1, var2);
   }

   protected int integer(String var1, int var2) {
      return this.plugin.getConfig().getInt("enchantments." + this.id + "." + var1, var2);
   }

   protected boolean flag(String var1, boolean var2) {
      return this.plugin.getConfig().getBoolean("enchantments." + this.id + "." + var1, var2);
   }

   public void onAttack(Player var1, LivingEntity var2, int var3, EntityDamageByEntityEvent var4) {
   }

   public void onDamaged(Player var1, int var2, EntityDamageEvent var3) {
   }

   public void onArrowLaunch(Player var1, Arrow var2, int var3) {
   }

   public void onArrowHit(Player var1, Arrow var2, LivingEntity var3, int var4, EntityDamageByEntityEvent var5) {
   }

   public void onThrow(Player var1, Trident var2, int var3) {
   }

   public void onThrowHit(Player var1, Trident var2, LivingEntity var3, int var4, EntityDamageByEntityEvent var5) {
   }

   public void onThrowLand(Player var1, Trident var2, int var3) {
   }

   public void onBlockBreak(Player var1, Block var2, int var3, List<ItemStack> var4) {
   }

   public void onItemDamage(Player var1, int var2, PlayerItemDamageEvent var3) {
   }

   public void onExpGain(Player var1, int var2, PlayerExpChangeEvent var3) {
   }

   public List<ItemStack> modifyDrops(Player var1, Block var2, int var3, List<ItemStack> var4) {
      return var4;
   }
}
