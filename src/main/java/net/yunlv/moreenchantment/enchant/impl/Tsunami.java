package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
   public Tsunami(MoreEnchantment plugin) {
      super(plugin, "tsunami", "海啸", EnchantTarget.TRIDENT, 5);
   }

   private double radius(int level) {
      return this.num("radius", 3.0) + this.num("radius-per-level", 0.2) * (double)level;
   }

   private double damage(int level) {
      return this.num("damage-per-level", 1.6) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "投掷落点掀起水浪，" + String.format("%.1f", this.radius(level)) + " 格内最多 "
         + this.integer("max-targets", 6)
         + " 个生物受到 "
         + String.format("%.1f", this.damage(level))
         + " 点伤害并被推开";
   }

   @Override
   public void onThrowHit(Player thrower, Trident trident, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      this.splash(thrower, victim.getLocation(), level, victim.getUniqueId(), this.num("direct-hit-multiplier", 0.6));
   }

   @Override
   public void onThrowLand(Player thrower, Trident trident, int level) {
      Location at = trident.getLocation();
      this.splash(thrower, at, level, null, 1.0);
   }

   private void splash(Player thrower, Location center, int level, java.util.UUID exclude, double multiplier) {
      double radius = this.radius(level);
      double base = this.damage(level) * multiplier;
      if (base <= 0.0) {
         return;
      }

      List<LivingEntity> targets = new ArrayList<>();
      for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
         if (entity instanceof LivingEntity living && !(living instanceof ArmorStand)) {
            if (living.isDead() || !living.isValid() || living.isInvulnerable()) {
               continue;
            }

            if (living.getUniqueId().equals(thrower.getUniqueId()) || exclude != null && living.getUniqueId().equals(exclude)) {
               continue;
            }

            if (living.getLocation().distanceSquared(center) <= radius * radius) {
               targets.add(living);
            }
         }
      }

      boolean falloff = this.flag("distance-falloff", true);
      double knockback = this.num("knockback", 0.5);
      targets.sort(Comparator.comparingDouble(living -> living.getLocation().distanceSquared(center)));
      int max = Math.max(1, this.integer("max-targets", 6));

      for (int i = 0; i < Math.min(max, targets.size()); i++) {
         LivingEntity target = targets.get(i);
         Location loc = target.getLocation();
         double distance = Math.sqrt(loc.distanceSquared(center));
         double scale = falloff ? Math.max(0.35, 1.0 - distance / (radius + 0.001)) : 1.0;
         double amount = base * scale;
         this.plugin.runInternal(() -> target.damage(amount, thrower));

         Vector push = loc.toVector().subtract(center.toVector()).setY(0.0);
         if (push.lengthSquared() > 0.0001) {
            push.normalize().multiply(knockback * scale).setY(this.num("lift", 0.3));
            target.setVelocity(target.getVelocity().add(push));
         }
      }

      Particle splash = Compat.particle("SPLASH", "WATER_SPLASH");
      if (splash != null) {
         center.getWorld().spawnParticle(splash, center.clone().add(0.0, 1.0, 0.0), 60, radius * 0.6, 0.4, radius * 0.6, 0.12);
      }

      center.getWorld().playSound(center, Sound.ENTITY_GENERIC_SPLASH, 1.1F, 0.8F);
   }
}
