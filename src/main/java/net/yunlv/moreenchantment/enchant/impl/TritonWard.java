package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public final class TritonWard extends CustomEnchant {
   public TritonWard(MoreEnchantment var1) {
      super(var1, "tritonward", "海神庇护", EnchantTarget.TRIDENT, 5);
   }

   private double reduction(int var1, boolean var2) {
      double var3 = Math.min(this.num("max-reduction", 0.15), this.num("reduction-per-level", 0.03) * (double)var1);
      return var2 ? Math.min(this.num("max-wet-reduction", 0.3), var3 * this.num("wet-multiplier", 2.0)) : var3;
   }

   @Override
   public String describe(int var1) {
      return "手持三叉戟时受到伤害 -"
         + Math.round(this.reduction(var1, false) * 100.0)
         + "%，水中或雨中 -"
         + Math.round(this.reduction(var1, true) * 100.0)
         + "%，并把 "
         + String.format("%.1f", this.num("reflect-per-level", 0.5) * (double)var1)
         + " 点伤害反弹给近战攻击者";
   }

   @Override
   public void onDamaged(Player var1, int var2, EntityDamageEvent var3) {
      boolean var4 = this.isWet(var1);
      double var5 = this.reduction(var2, var4);
      if (var5 > 0.0) {
         var3.setDamage(var3.getDamage() * (1.0 - var5));
      }

      Particle var7 = Compat.particle("BUBBLE_POP", "SPLASH", "WATER_SPLASH");
      if (var7 != null) {
         var1.getWorld().spawnParticle(var7, var1.getLocation().add(0.0, 1.0, 0.0), var4 ? 18 : 8, 0.35, 0.5, 0.35, 0.02);
      }

      if (var3 instanceof EntityDamageByEntityEvent var8) {
         if (var8.getDamager() instanceof LivingEntity var9 && !var9.equals(var1)) {
            double var12 = this.num("reflect-per-level", 0.5) * (double)var2;
            if (var12 <= 0.0) {
               return;
            }

            if (!this.plugin.cooldowns().tryUse(var1.getUniqueId(), "tritonward", (long)this.integer("reflect-cooldown-seconds", 2))) {
               return;
            }

            this.plugin.runInternal(() -> var9.damage(var12, var1));
            var1.getWorld().playSound(var1.getLocation(), Sound.ITEM_TRIDENT_HIT, 0.8F, 0.7F);
            return;
         }
      }
   }

   private boolean isWet(Player var1) {
      Location var2 = var1.getLocation();
      Material var3 = var2.getBlock().getType();
      if (var3 == Material.WATER || var2.clone().add(0.0, 1.0, 0.0).getBlock().getType() == Material.WATER) {
         return true;
      } else {
         return !var1.getWorld().hasStorm() ? false : var1.getWorld().getHighestBlockYAt(var2) <= var2.getBlockY();
      }
   }
}
