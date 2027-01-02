package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Sunder extends CustomEnchant {
   public Sunder(MoreEnchantment plugin) {
      super(plugin, "sunder", "裂甲", EnchantTarget.MACE, 5);
   }

   private double percent(int level) {
      return this.num("percent-per-level", 0.04) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "按目标护甲值的 " + Math.round(this.percent(level) * 100.0) + "% 追加伤害（最多 " + String.format("%.1f", this.num("max-extra", 6.0)) + " 点）";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      Attribute armor = Compat.armor();
      if (armor != null) {
         AttributeInstance instance = victim.getAttribute(armor);
         if (instance != null && !(instance.getValue() <= 0.0)) {
            double extra = Math.min(this.num("max-extra", 6.0), instance.getValue() * this.percent(level));
            if (extra > 0.0) {
               event.setDamage(event.getDamage() + extra);
            }
         }
      }
   }
}
