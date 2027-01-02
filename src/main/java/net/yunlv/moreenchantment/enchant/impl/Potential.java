package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Maces;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Potential extends CustomEnchant {
   public Potential(MoreEnchantment plugin) {
      super(plugin, "potential", "势能", EnchantTarget.MACE, 5);
   }

   @Override
   public String describe(int level) {
      return "砸击时每下落 1 格伤害 +"
         + Math.round(this.num("bonus-per-block-per-level", 0.05) * (double)level * 100.0)
         + "%（上限 +"
         + Math.round(this.num("max-bonus", 1.0) * 100.0)
         + "%）";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double threshold = this.num("smash-threshold", 0.8);
      if (Maces.isSmash(attacker, threshold)) {
         double fall = (double)attacker.getFallDistance();
         double bonus = Math.min(this.num("max-bonus", 1.0), this.num("bonus-per-block-per-level", 0.05) * (double)level * fall);
         if (!(bonus <= 0.0)) {
            event.setDamage(event.getDamage() * (1.0 + bonus));
         }
      }
   }
}
