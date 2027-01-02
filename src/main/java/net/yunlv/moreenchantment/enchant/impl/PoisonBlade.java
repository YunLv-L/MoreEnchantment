package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.util.Compat;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class PoisonBlade extends CustomEnchant {
   public PoisonBlade(MoreEnchantment plugin) {
      super(plugin, "poison", "剧毒", EnchantTarget.WEAPON, 5);
   }

   @Override
   public String describe(int level) {
      double chance = Math.min(0.9, this.num("chance-per-level", 0.12) * (double)level);
      int ticks = this.integer("duration-ticks", 80) + (level - 1) * 20;
      return Math.round(chance * 100.0) + "% 概率使目标中毒 " + ticks / 20 + " 秒（等级 " + level + "）";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double chance = Math.min(0.9, this.num("chance-per-level", 0.12) * (double)level);
      if (!(ThreadLocalRandom.current().nextDouble() >= chance)) {
         int ticks = this.integer("duration-ticks", 80) + (level - 1) * 20;
         victim.addPotionEffect(new PotionEffect(PotionEffectType.POISON, ticks, Math.max(0, level - 1), false, true, true));
         victim.getWorld().spawnParticle(Compat.particle("HAPPY_VILLAGER", "VILLAGER_HAPPY"), victim.getLocation().add(0.0, 1.0, 0.0), 6, 0.3, 0.3, 0.3, 0.0);
      }
   }
}
