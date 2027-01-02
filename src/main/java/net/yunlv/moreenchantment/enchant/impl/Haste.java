package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;

public final class Haste extends CustomEnchant {
   public Haste(MoreEnchantment plugin) {
      super(plugin, "haste", "疾掘", EnchantTarget.TOOL, 5);
   }

   public int amplifier(int level) {
      return Math.min(this.integer("max-amplifier", 2), level - 1);
   }

   public int durationTicks() {
      return Math.max(40, this.integer("duration-ticks", 60));
   }

   @Override
   public String describe(int level) {
      return "手持时持续获得 haste " + switch (this.amplifier(level)) {
         case 0 -> "I";
         case 1 -> "II";
         default -> "III";
      } + "（挖掘加速）";
   }
}
