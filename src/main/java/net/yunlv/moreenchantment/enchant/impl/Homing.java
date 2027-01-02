package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;

public final class Homing extends CustomEnchant {
   public Homing(MoreEnchantment plugin) {
      super(plugin, "homing", "追踪箭", EnchantTarget.BOW, 5);
   }

   @Override
   public String describe(int level) {
      return "箭矢自动追踪 "
         + this.integer("range", 14)
         + " 格内最近的目标（转向强度 "
         + Math.round(Math.min(0.35, this.num("turn-per-level", 0.06) * (double)level) * 100.0)
         + "%），不追踪自己与自己的宠物";
   }

   @Override
   public void onArrowLaunch(Player shooter, Arrow arrow, int level) {
      this.plugin.homingArrows().track(arrow, shooter, level, this.num("turn-per-level", 0.06), (double)this.integer("range", 14));
   }
}
