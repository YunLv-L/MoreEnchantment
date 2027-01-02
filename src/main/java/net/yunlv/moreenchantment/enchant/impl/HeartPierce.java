package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class HeartPierce extends CustomEnchant {
   public HeartPierce(MoreEnchantment plugin) {
      super(plugin, "heartpierce", "穿心", EnchantTarget.SPEAR, 5);
   }

   private double bonus(int level) {
      return Math.min(this.num("max-bonus", 0.5), this.num("bonus-per-level", 0.08) * (double)level);
   }

   @Override
   public String describe(int level) {
      return "对满血目标的命中伤害 +" + Math.round(this.bonus(level) * 100.0) + "%";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double max = victim.getMaxHealth();
      if (!(max <= 0.0) && !(victim.getHealth() < max - 0.01)) {
         event.setDamage(event.getDamage() * (1.0 + this.bonus(level)));
      }
   }
}
