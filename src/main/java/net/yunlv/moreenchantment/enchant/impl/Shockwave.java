package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class Shockwave extends CustomEnchant {
   public Shockwave(MoreEnchantment plugin) {
      super(plugin, "shockwave", "震荡", EnchantTarget.MACE, 5);
   }

   private double strength(int level) {
      return this.num("knockback-per-level", 0.1) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "命中额外击退（强度 " + String.format("%.2f", this.strength(level)) + "）" + (level >= 3 ? "，并使目标短暂减速" : "");
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      Vector direction = victim.getLocation().toVector().subtract(attacker.getLocation().toVector());
      if (!(direction.lengthSquared() < 0.001)) {
         Vector push = direction.normalize().multiply(this.strength(level)).setY(0.22);

         try {
            victim.setVelocity(victim.getVelocity().add(push));
         } catch (Throwable var8) {
         }

         if (level >= this.integer("slow-from-level", 3)) {
            PotionEffectType slowness = Compat.potion("SLOWNESS", "SLOW");
            if (slowness != null) {
               victim.addPotionEffect(new PotionEffect(slowness, this.integer("slow-ticks", 30), 0, false, true, true));
            }
         }
      }
   }
}
