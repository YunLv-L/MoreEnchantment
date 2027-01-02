package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import net.yunlv.moreenchantment.util.Maces;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class Aftershock extends CustomEnchant {
   public Aftershock(MoreEnchantment plugin) {
      super(plugin, "aftershock", "余震", EnchantTarget.MACE, 5);
   }

   private int duration(int level) {
      return this.integer("base-ticks", 60) + this.integer("extra-ticks-per-level", 10) * level;
   }

   private String roman(int value) {
      return switch (value) {
         case 0 -> "I";
         case 1 -> "II";
         default -> "III";
      };
   }

   @Override
   public String describe(int level) {
      return "砸击命中后，目标缓慢 "
         + this.roman(this.slowAmplifier(level))
         + " + 虚弱 "
         + this.roman(this.weakAmplifier(level))
         + "，持续 "
         + String.format("%.1f", (double)this.duration(level) / 20.0)
         + " 秒";
   }

   private int slowAmplifier(int level) {
      return Math.min(2, (level - 1) / 2);
   }

   private int weakAmplifier(int level) {
      return Math.min(1, level / 3);
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      if (Maces.isSmash(attacker, this.num("smash-threshold", 0.8))) {
         PotionEffectType slowness = Compat.potion("SLOWNESS", "SLOW");
         if (slowness != null) {
            victim.addPotionEffect(new PotionEffect(slowness, this.duration(level), this.slowAmplifier(level), false, true, true));
         }

         PotionEffectType weakness = Compat.potion("WEAKNESS", "WEAKNESS");
         if (weakness != null) {
            victim.addPotionEffect(new PotionEffect(weakness, this.duration(level), this.weakAmplifier(level), false, true, true));
         }
      }
   }
}
