package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import net.yunlv.moreenchantment.util.Maces;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Quake extends CustomEnchant {
   public Quake(MoreEnchantment plugin) {
      super(plugin, "quake", "震地", EnchantTarget.MACE, 5);
   }

   private double radius() {
      return this.num("radius", 3.0);
   }

   private double damage(int level) {
      return this.num("damage-per-level", 1.5) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "下落砸击命中时，对落点 " + String.format("%.1f", this.radius()) + " 格内其他生物造成 " + String.format("%.1f", this.damage(level)) + " 点伤害";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      if (Maces.isSmash(attacker, this.num("min-fall", 1.5))) {
         double amount = this.damage(level);
         double r = this.radius();
         Particle explosion = Compat.particle("EXPLOSION", "EXPLOSION_LARGE");

         try {
            victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.6F, 1.1F);
            if (explosion != null) {
               victim.getWorld().spawnParticle(explosion, victim.getLocation().add(0.0, 0.4, 0.0), Math.max(1, (int)r), 0.3, 0.1, 0.3, 0.0);
            }
         } catch (Throwable var11) {
         }

         this.plugin.runInternal(() -> {
            for (Entity entity : victim.getWorld().getNearbyEntities(victim.getLocation(), r, r + 1.0, r)) {
               if (entity instanceof LivingEntity) {
                  LivingEntity target = (LivingEntity)entity;
                  if (!target.equals(attacker) && !target.equals(victim) && !target.isDead() && target.isValid()) {
                     target.damage(amount, attacker);
                  }
               }
            }
         });
      }
   }
}
