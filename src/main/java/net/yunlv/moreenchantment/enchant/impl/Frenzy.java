package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Frenzy extends CustomEnchant {
   public Frenzy(MoreEnchantment plugin) {
      super(plugin, "frenzy", "狂怒", EnchantTarget.WEAPON, 5);
   }

   private double threshold() {
      return this.num("health-threshold", 0.5);
   }

   private double bonus(int level) {
      return Math.min(this.num("max-bonus", 0.6), this.num("bonus-per-level", 0.08) * (double)level);
   }

   @Override
   public String describe(int level) {
      return "自身生命低于 " + Math.round(this.threshold() * 100.0) + "% 时，伤害 +" + Math.round(this.bonus(level) * 100.0) + "%";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double max = attacker.getMaxHealth();
      if (!(max <= 0.0) && !(attacker.getHealth() / max > this.threshold())) {
         event.setDamage(event.getDamage() * (1.0 + this.bonus(level)));
      }
   }
}
