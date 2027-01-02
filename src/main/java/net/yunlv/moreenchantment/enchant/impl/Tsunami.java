package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.UUID;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class Tsunami extends CustomEnchant {
   public Tsunami(MoreEnchantment var1) {
      super(var1, "tsunami", "海啸", EnchantTarget.TRIDENT, 5);
   }

   private double radius(int var1) {
      return this.num("radius", 3.0) + this.num("radius-per-level", 0.2) * (double)var1;
   }

   private double damage(int var1) {
      return this.num("damage-per-level", 1.6) * (double)var1;
   }

   @Override
   public String describe(int var1) {
      return "投掷落点掀起水浪，"
         + String.format("%.1f", this.radius(var1))
         + " 格内最多 "
         + this.integer("max-targets", 6)
         + " 个生物受到 "
         + String.format("%.1f", this.damage(var1))
         + " 点伤害并被推开";
   }

   @Override
   public void onThrowHit(Player var1, Trident var2, LivingEntity var3, int var4, EntityDamageByEntityEvent var5) {
      this.splash(var1, var3.getLocation(), var4, var3.getUniqueId(), this.num("direct-hit-multiplier", 0.6));
   }

   @Override
   public void onThrowLand(Player var1, Trident var2, int var3) {
      Location var4 = var2.getLocation();
      this.splash(var1, var4, var3, null, 1.0);
   }

   private void splash(Player var1, Location var2, int var3, UUID var4, double var5) {
      double var7 = this.radius(var3);
      double var9 = this.damage(var3) * var5;
      if (!(var9 <= 0.0)) {
         ArrayList var11 = new ArrayList();

         for (Entity var13 : var2.getWorld().getNearbyEntities(var2, var7, var7, var7)) {
            if (var13 instanceof LivingEntity) {
               LivingEntity var14 = (LivingEntity)var13;
               if (!(var14 instanceof ArmorStand)
                  && !var14.isDead()
                  && var14.isValid()
                  && !var14.isInvulnerable()
                  && !var14.getUniqueId().equals(var1.getUniqueId())
                  && (var4 == null || !var14.getUniqueId().equals(var4))
                  && var14.getLocation().distanceSquared(var2) <= var7 * var7) {
                  var11.add(var14);
               }
            }
         }

         boolean var26 = this.flag("distance-falloff", true);
         double var27 = this.num("knockback", 0.5);
         var11.sort(Comparator.comparingDouble(var1x -> ((LivingEntity)var1x).getLocation().distanceSquared(var2)));
         int var15 = Math.max(1, this.integer("max-targets", 6));

         for (int var16 = 0; var16 < Math.min(var15, var11.size()); var16++) {
            LivingEntity var17 = (LivingEntity)var11.get(var16);
            Location var18 = var17.getLocation();
            double var19 = Math.sqrt(var18.distanceSquared(var2));
            double var21 = var26 ? Math.max(0.35, 1.0 - var19 / (var7 + 0.001)) : 1.0;
            double var23 = var9 * var21;
            this.plugin.runInternal(() -> var17.damage(var23, var1));
            Vector var25 = var18.toVector().subtract(var2.toVector()).setY(0.0);
            if (var25.lengthSquared() > 1.0E-4) {
               var25.normalize().multiply(var27 * var21).setY(this.num("lift", 0.3));
               var17.setVelocity(var17.getVelocity().add(var25));
            }
         }

         Particle var28 = Compat.particle("SPLASH", "WATER_SPLASH");
         if (var28 != null) {
            var2.getWorld().spawnParticle(var28, var2.clone().add(0.0, 1.0, 0.0), 60, var7 * 0.6, 0.4, var7 * 0.6, 0.12);
         }

         var2.getWorld().playSound(var2, Sound.ENTITY_GENERIC_SPLASH, 1.1F, 0.8F);
      }
   }
}
