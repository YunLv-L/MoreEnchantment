package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class Shield extends CustomEnchant {
   public Shield(MoreEnchantment plugin) {
      super(plugin, "shield", "护盾", EnchantTarget.ARMOR, 5);
   }

   private int amplifier(int level) {
      return Math.min(this.integer("max-amplifier", 2), (level - 1) / 2);
   }

   private double points(int level) {
      return 4.0 * (double)(this.amplifier(level) + 1);
   }

   @Override
   public String describe(int level) {
      return "受击后获得 "
         + String.format("%.0f", this.points(level))
         + " 点伤害吸收，持续 "
         + String.format("%.1f", (double)this.integer("duration-ticks", 100) / 20.0)
         + " 秒（冷却 "
         + this.integer("cooldown-seconds", 8)
         + " 秒）";
   }

   @Override
   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
      PotionEffectType absorption = Compat.potion("ABSORPTION");
      if (absorption != null) {
         if (this.plugin.cooldowns().tryUse(victim.getUniqueId(), "shield", (long)this.integer("cooldown-seconds", 8))) {
            victim.addPotionEffect(new PotionEffect(absorption, this.integer("duration-ticks", 100), this.amplifier(level), false, true, true));
         }
      }
   }
}
