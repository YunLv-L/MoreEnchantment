package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class AbyssalFang extends CustomEnchant {
   public AbyssalFang(MoreEnchantment var1) {
      super(var1, "abyssalfang", "深渊之牙", EnchantTarget.TRIDENT, 5);
   }

   private double ignore(int var1) {
      return Math.min(this.num("max-ignore", 0.6), this.num("armor-ignore-per-level", 0.08) * (double)var1);
   }

   @Override
   public String describe(int var1) {
      return "命中时无视目标 " + Math.round(this.ignore(var1) * 100.0) + "% 的护甲减伤（近战与投掷均生效）";
   }

   @Override
   public void onAttack(Player var1, LivingEntity var2, int var3, EntityDamageByEntityEvent var4) {
      this.apply(var1, var2, var3, var4);
   }

   @Override
   public void onThrowHit(Player var1, Trident var2, LivingEntity var3, int var4, EntityDamageByEntityEvent var5) {
      this.apply(var1, var3, var4, var5);
   }

   private void apply(Player var1, LivingEntity var2, int var3, EntityDamageByEntityEvent var4) {
      double var5 = 0.0;
      Attribute var7 = Compat.armor();
      if (var7 != null) {
         AttributeInstance var8 = var2.getAttribute(var7);
         if (var8 != null) {
            var5 = var8.getValue();
         }
      }

      if (!(var5 <= 0.0)) {
         double var13 = Math.min(this.num("max-armor-reduction", 0.8), var5 * this.num("armor-per-point", 0.04));
         double var10 = var13 * this.ignore(var3);
         if (!(var10 <= 0.0)) {
            var4.setDamage(var4.getDamage() * (1.0 + var10));
            Particle var12 = Compat.particle("SQUID_INK", "CRIT");
            if (var12 != null) {
               var2.getWorld().spawnParticle(var12, var2.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.3, 0.3, 0.01);
            }
         }
      }
   }
}
