package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class FrostArrow extends CustomEnchant {
   public FrostArrow(MoreEnchantment plugin) {
      super(plugin, "frostarrow", "霜箭", EnchantTarget.BOW, 5);
   }

   private double chance(int level) {
      return Math.min(0.9, this.num("chance-per-level", 0.18) * (double)level);
   }

   private int duration(int level) {
      return Math.max(20, this.integer("base-ticks", 40) + this.integer("extra-ticks-per-level", 10) * level);
   }

   private int amplifier(int level) {
      return Math.min(this.integer("max-amplifier", 1), (level - 1) / 3);
   }

   @Override
   public String describe(int level) {
      return Math.round(this.chance(level) * 100.0) + "% 概率使目标减速 " + String.format("%.1f", (double)this.duration(level) / 20.0) + " 秒";
   }

   @Override
   public void onArrowHit(Player shooter, Arrow arrow, LivingEntity hit, int level, EntityDamageByEntityEvent event) {
      if (!(ThreadLocalRandom.current().nextDouble() >= this.chance(level))) {
         PotionEffectType slowness = Compat.potion("SLOWNESS", "SLOW");
         if (slowness != null) {
            hit.addPotionEffect(new PotionEffect(slowness, this.duration(level), this.amplifier(level), false, true, true));
         }

         Particle snow = Compat.particle("SNOWFLAKE", "SNOW_SHOVEL");
         if (snow != null) {
            try {
               hit.getWorld().spawnParticle(snow, hit.getLocation().add(0.0, 1.0, 0.0), 10 + level * 3, 0.3, 0.5, 0.3, 0.02);
            } catch (Throwable var9) {
            }
         }
      }
   }
}
