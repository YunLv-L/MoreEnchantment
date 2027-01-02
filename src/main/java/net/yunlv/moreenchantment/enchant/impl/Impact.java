package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Maces;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class Impact extends CustomEnchant {
   public Impact(MoreEnchantment plugin) {
      super(plugin, "impact", "冲击", EnchantTarget.MACE, 3);
   }

   private double strength(int level) {
      return this.num("strength-per-level", 0.6) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "砸击时把 " + String.format("%.1f", this.num("radius", 4.0)) + " 格内其他生物震开（力度 " + String.format("%.1f", this.strength(level)) + "，不造成伤害）";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      if (Maces.isSmash(attacker, this.num("min-fall", 1.5))) {
         double radius = this.num("radius", 4.0);
         double power = this.strength(level);

         for (Entity entity : victim.getWorld().getNearbyEntities(victim.getLocation(), radius, radius, radius)) {
            if (entity instanceof LivingEntity) {
               LivingEntity target = (LivingEntity)entity;
               if (!target.equals(attacker) && !target.equals(victim) && !target.isDead() && target.isValid()) {
                  Vector push = target.getLocation().toVector().subtract(victim.getLocation().toVector());
                  if (push.lengthSquared() < 0.01) {
                     push = new Vector(0, 1, 0);
                  }

                  push.normalize().multiply(power).setY(this.num("upward", 0.35));
                  target.setVelocity(target.getVelocity().add(push));
               }
            }
         }

         try {
            victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.5F, 0.8F);
         } catch (Throwable var13) {
         }
      }
   }
}
