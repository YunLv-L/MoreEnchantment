package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Snipe extends CustomEnchant {
   public Snipe(MoreEnchantment plugin) {
      super(plugin, "snipe", "狙击", EnchantTarget.BOW, 5);
   }

   @Override
   public String describe(int level) {
      double bonus = this.num("bonus-per-level", 0.08) * (double)level;
      return this.integer("min-distance", 8) + " 格外命中，伤害 +" + Math.round(bonus * 100.0) + "%";
   }

   @Override
   public void onArrowHit(Player shooter, Arrow arrow, LivingEntity hit, int level, EntityDamageByEntityEvent event) {
      double distance = shooter.getLocation().distance(hit.getLocation());
      if (!(distance < (double)this.integer("min-distance", 8))) {
         double bonus = this.num("bonus-per-level", 0.08) * (double)level;
         event.setDamage(event.getDamage() * (1.0 + bonus));
      }
   }
}
