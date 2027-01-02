package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class Tidepull extends CustomEnchant {
   public Tidepull(MoreEnchantment plugin) {
      super(plugin, "tidepull", "潮涌", EnchantTarget.TRIDENT, 5);
   }

   private double strength(int level) {
      return Math.min(this.num("max-strength", 1.8), this.num("strength-per-level", 0.32) * (double)level);
   }

   private double bonus(int level) {
      return this.num("bonus-per-level", 0.6) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "投掷命中把目标拽向自己 " + String.format("%.1f", this.strength(level)) + " 格，并附加 " + String.format("%.1f", this.bonus(level)) + " 点拉拽伤害";
   }

   @Override
   public void onThrowHit(Player thrower, Trident trident, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      Location from = victim.getLocation();
      Vector direction = thrower.getLocation().toVector().subtract(from.toVector());
      direction.setY(0.0);
      if (direction.lengthSquared() < 0.0001) {
         return;
      }

      direction.normalize().multiply(this.strength(level));
      direction.setY(this.num("lift", 0.22));
      victim.setVelocity(direction);
      event.setDamage(event.getDamage() + this.bonus(level));

      Particle splash = Compat.particle("SPLASH", "WATER_SPLASH");
      if (splash != null) {
         from.getWorld().spawnParticle(splash, from.add(0.0, 1.0, 0.0), 16, 0.4, 0.4, 0.4, 0.05);
      }

      from.getWorld().playSound(from, Sound.ITEM_TRIDENT_RIPTIDE_1, 0.7F, 1.2F);
   }
}
