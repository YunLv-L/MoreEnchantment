package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Whirl extends CustomEnchant {
   public Whirl(MoreEnchantment plugin) {
      super(plugin, "whirl", "回旋斩", EnchantTarget.SPEAR, 5);
   }

   private double percent(int level) {
      return Math.min(this.num("max-percent", 0.9), this.num("percent-per-level", 0.15) * (double)level);
   }

   @Override
   public String describe(int level) {
      return "命中时对 "
         + String.format("%.1f", this.num("radius", 3.0))
         + " 格内最多 "
         + this.integer("max-targets", 3)
         + " 个其他生物造成 "
         + Math.round(this.percent(level) * 100.0)
         + "% 伤害";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double radius = this.num("radius", 3.0);
      int maxTargets = this.integer("max-targets", 3);
      double amount = event.getDamage() * this.percent(level);
      if (!(amount <= 0.1)) {
         this.plugin.runInternal(() -> {
            int hit = 0;

            for (Entity entity : victim.getWorld().getNearbyEntities(victim.getLocation(), radius, radius, radius)) {
               if (hit >= maxTargets) {
                  return;
               }

               if (entity instanceof LivingEntity target && !target.equals(attacker) && !target.equals(victim) && !target.isDead() && target.isValid()) {
                  target.damage(amount, attacker);
                  hit++;
               }
            }
         });
      }
   }
}
