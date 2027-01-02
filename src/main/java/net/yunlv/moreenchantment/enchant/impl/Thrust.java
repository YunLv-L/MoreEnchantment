package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Thrust extends CustomEnchant {
   public Thrust(MoreEnchantment plugin) {
      super(plugin, "thrust", "突刺", EnchantTarget.SPEAR, 5);
   }

   private double bonus(int level) {
      return this.num("bonus-per-level", 0.08) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "冲刺命中时伤害 +" + Math.round(this.bonus(level) * 100.0) + "%";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double horizontal = attacker.getVelocity().clone().setY(0).lengthSquared();
      if (attacker.isSprinting() || !(horizontal < this.num("min-speed", 0.008))) {
         event.setDamage(event.getDamage() * (1.0 + this.bonus(level)));
         Particle particle = Compat.particle("SWEEP_ATTACK", "CRIT");

         try {
            if (particle != null) {
               victim.getWorld().spawnParticle(particle, victim.getLocation().add(0.0, 1.0, 0.0), 3);
            }
         } catch (Throwable var9) {
         }
      }
   }
}
