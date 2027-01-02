package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class Frost extends CustomEnchant {
   public Frost(MoreEnchantment plugin) {
      super(plugin, "frost", "冰冻", EnchantTarget.WEAPON, 5);
   }

   private double chance(int level) {
      return Math.min(0.9, this.num("chance-per-level", 0.12) * (double)level);
   }

   private int duration(int level) {
      return Math.max(20, this.integer("base-ticks", 60) + this.integer("extra-ticks-per-level", 10) * level);
   }

   private int amplifier(int level) {
      return Math.min(this.integer("max-amplifier", 2), (level - 1) / 2);
   }

   @Override
   public String describe(int level) {
      return Math.round(this.chance(level) * 100.0)
         + "% 概率使目标减速 "
         + String.format("%.1f", (double)this.duration(level) / 20.0)
         + " 秒（缓慢 "
         + this.roman(this.amplifier(level))
         + "）";
   }

   private String roman(int value) {
      return switch (value) {
         case 0 -> "I";
         case 1 -> "II";
         default -> "III";
      };
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      if (!(ThreadLocalRandom.current().nextDouble() >= this.chance(level))) {
         PotionEffectType slowness = Compat.potion("SLOWNESS", "SLOW");
         if (slowness != null) {
            victim.addPotionEffect(new PotionEffect(slowness, this.duration(level), this.amplifier(level), false, true, true));
         }

         Particle snow = Compat.particle("SNOWFLAKE", "SNOW_SHOVEL");
         if (snow != null) {
            try {
               victim.getWorld().spawnParticle(snow, victim.getLocation().add(0.0, 1.0, 0.0), 12 + level * 4, 0.4, 0.6, 0.4, 0.02);
            } catch (Throwable var9) {
            }
         }

         try {
            victim.setFreezeTicks(Math.max(victim.getFreezeTicks(), 30 * level));
         } catch (Throwable var8) {
         }
      }
   }
}
