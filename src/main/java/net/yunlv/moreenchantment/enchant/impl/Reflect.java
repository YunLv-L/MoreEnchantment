package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.util.Compat;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public final class Reflect extends CustomEnchant {
   private boolean reflecting;

   public Reflect(MoreEnchantment plugin) {
      super(plugin, "reflect", "荆棘反伤", EnchantTarget.ARMOR, 5);
   }

   @Override
   public String describe(int level) {
      double percent = this.num("percent-per-level", 0.03) * (double)level;
      return "受到伤害的 " + Math.round(percent * 100.0) + "% 反弹给攻击者";
   }

   @Override
   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
      if (!this.reflecting && event instanceof EntityDamageByEntityEvent byEntity) {
         if (byEntity.getDamager() instanceof LivingEntity attacker && !attacker.getUniqueId().equals(victim.getUniqueId())) {
            double amount = event.getFinalDamage() * this.num("percent-per-level", 0.03) * (double)level;
            if (amount < 0.5) {
               return;
            }

            this.reflecting = true;

            try {
               attacker.damage(amount, victim);
            } finally {
               this.reflecting = false;
            }

            victim.getWorld().spawnParticle(Compat.particle("CRIT", "CRIT_MAGIC"), victim.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.3, 0.3, 0.1);
            return;
         }
      }
   }
}
