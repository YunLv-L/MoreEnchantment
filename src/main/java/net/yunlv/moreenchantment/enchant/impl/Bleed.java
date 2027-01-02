package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Bleed extends CustomEnchant {
   public Bleed(MoreEnchantment plugin) {
      super(plugin, "bleed", "流血", EnchantTarget.WEAPON, 5);
   }

   private double chance(int level) {
      return Math.min(0.9, this.num("chance-per-level", 0.08) * (double)level);
   }

   @Override
   public String describe(int level) {
      int ticks = this.integer("ticks", 6);
      double per = this.num("damage-per-level", 0.3) * (double)level;
      return Math.round(this.chance(level) * 100.0)
         + "% 概率使目标流血 "
         + String.format("%.1f", (double)ticks * 0.5)
         + " 秒，每跳 "
         + String.format("%.1f", per)
         + " 点真实伤害";
   }

   private void spawnSafely(LivingEntity victim, Particle particle, int count, double offsetX, double offsetY, double offsetZ) {
      if (particle != null) {
         try {
            victim.getWorld().spawnParticle(particle, victim.getLocation().add(0.0, 1.0, 0.0), count, offsetX, offsetY, offsetZ, 0.0);
         } catch (Throwable var11) {
         }
      }
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      if (!(ThreadLocalRandom.current().nextDouble() >= this.chance(level))) {
         int ticks = Math.max(1, this.integer("ticks", 6));
         double perTick = this.num("damage-per-level", 0.3) * (double)level;
         int interval = Math.max(1, this.integer("interval-ticks", 10));
         Particle indicator = Compat.particle("DAMAGE_INDICATOR", "DAMAGE_INDICATOR");
         Particle crit = Compat.particle("CRIT", "CRIT");

         for (int i = 1; i <= ticks; i++) {
            int step = i;
            this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
               if (victim.isValid() && !victim.isDead()) {
                  double health = victim.getHealth();
                  if (!(health <= 0.0)) {
                     victim.setHealth(Math.max(0.0, health - perTick));
                     this.spawnSafely(victim, indicator, 4, 0.15, 0.2, 0.3);
                     if (step == ticks) {
                        this.spawnSafely(victim, crit, 6, 0.2, 1.0, 0.2);
                     }
                  }
               }
            }, (long)interval * (long)i);
         }
      }
   }
}
