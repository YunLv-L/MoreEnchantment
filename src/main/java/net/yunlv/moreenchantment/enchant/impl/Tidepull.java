package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class Tidepull extends CustomEnchant {
   public Tidepull(MoreEnchantment var1) {
      super(var1, "tidepull", "潮涌", EnchantTarget.TRIDENT, 5);
   }

   private double strength(int var1) {
      return Math.min(this.num("max-strength", 1.8), this.num("strength-per-level", 0.32) * (double)var1);
   }

   private double bonus(int var1) {
      return this.num("bonus-per-level", 0.6) * (double)var1;
   }

   @Override
   public String describe(int var1) {
      return "投掷命中把目标拽向自己 " + String.format("%.1f", this.strength(var1)) + " 格，并附加 " + String.format("%.1f", this.bonus(var1)) + " 点拉拽伤害";
   }

   @Override
   public void onThrowHit(Player var1, Trident var2, LivingEntity var3, int var4, EntityDamageByEntityEvent var5) {
      Location var6 = var3.getLocation();
      Vector var7 = var1.getLocation().toVector().subtract(var6.toVector());
      var7.setY(0.0);
      if (!(var7.lengthSquared() < 1.0E-4)) {
         var7.normalize().multiply(this.strength(var4));
         var7.setY(this.num("lift", 0.22));
         var3.setVelocity(var7);
         var5.setDamage(var5.getDamage() + this.bonus(var4));
         Particle var8 = Compat.particle("SPLASH", "WATER_SPLASH");
         if (var8 != null) {
            var6.getWorld().spawnParticle(var8, var6.add(0.0, 1.0, 0.0), 16, 0.4, 0.4, 0.4, 0.05);
         }

         var6.getWorld().playSound(var6, Sound.ITEM_TRIDENT_RIPTIDE_1, 0.7F, 1.2F);
      }
   }
}
