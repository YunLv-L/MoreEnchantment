package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public final class Bastion extends CustomEnchant {
   public Bastion(MoreEnchantment plugin) {
      super(plugin, "bastion", "坚壁", EnchantTarget.ARMOR, 5);
   }

   private double percent(int level) {
      return Math.min(this.num("max-percent", 0.35), this.num("percent-per-level", 0.03) * (double)level);
   }

   @Override
   public String describe(int level) {
      return "受到的伤害 -" + Math.round(this.percent(level) * 100.0) + "%";
   }

   @Override
   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
      event.setDamage(event.getDamage() * (1.0 - this.percent(level)));
   }
}
