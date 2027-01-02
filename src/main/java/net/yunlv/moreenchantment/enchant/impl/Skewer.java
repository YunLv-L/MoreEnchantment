package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class Skewer extends CustomEnchant {
   public Skewer(MoreEnchantment plugin) {
      super(plugin, "skewer", "贯穿", EnchantTarget.SPEAR, 5);
   }

   private double percent(int level) {
      return this.num("percent-per-level", 0.1) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "命中后对目标身后 " + String.format("%.1f", this.num("max-distance", 4.0)) + " 格内最近的另一只生物造成 " + Math.round(this.percent(level) * 100.0) + "% 伤害";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      Vector direction = victim.getLocation().toVector().subtract(attacker.getLocation().toVector());
      if (!(direction.lengthSquared() < 0.001)) {
         direction.normalize();
         double maxDistance = this.num("max-distance", 4.0);
         double amount = event.getDamage() * this.percent(level);
         LivingEntity behind = null;
         double closest = Double.MAX_VALUE;

         for (Entity entity : victim.getWorld().getNearbyEntities(victim.getLocation(), maxDistance, maxDistance, maxDistance)) {
            if (entity instanceof LivingEntity) {
               LivingEntity target = (LivingEntity)entity;
               if (!target.equals(attacker) && !target.equals(victim) && !target.isDead() && target.isValid()) {
                  Vector offset = target.getLocation().toVector().subtract(victim.getLocation().toVector());
                  double along = offset.dot(direction);
                  if (!(along <= 0.1)) {
                     double distance = offset.length();
                     if (distance <= maxDistance && along >= distance * 0.5 && distance < closest) {
                        closest = distance;
                        behind = target;
                     }
                  }
               }
            }
         }

         if (behind != null && !(amount <= 0.0)) {
            LivingEntity finalTarget = behind;
            this.plugin.runInternal(() -> finalTarget.damage(amount, attacker));
         }
      }
   }
}
