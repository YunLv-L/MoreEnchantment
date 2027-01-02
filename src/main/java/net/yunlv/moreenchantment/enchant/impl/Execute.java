package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Execute extends CustomEnchant {
   public Execute(MoreEnchantment plugin) {
      super(plugin, "execute", "处决", EnchantTarget.WEAPON, 5);
   }

   private double threshold(int level) {
      return Math.min(0.9, this.num("threshold-per-level", 0.06) * (double)level);
   }

   private double bonus(int level) {
      return this.num("bonus-per-level", 0.1) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "目标生命低于 " + Math.round(this.threshold(level) * 100.0) + "% 时，伤害 +" + Math.round(this.bonus(level) * 100.0) + "%";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      Attribute maxAttr = Compat.maxHealth();
      double max = maxAttr != null && victim.getAttribute(maxAttr) != null ? victim.getAttribute(maxAttr).getValue() : 20.0;
      if (!(victim.getHealth() / Math.max(1.0, max) > this.threshold(level))) {
         event.setDamage(event.getDamage() * (1.0 + this.bonus(level)));
         Particle particle = Compat.particle("SWEEP_ATTACK", "CRIT");
         if (particle != null) {
            victim.getWorld().spawnParticle(particle, victim.getLocation().add(0.0, 1.0, 0.0), 4);
         }
      }
   }
}
