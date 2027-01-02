package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.persistence.PersistentDataType;

public final class Skyrend extends CustomEnchant {
   private final NamespacedKey originKey;

   public Skyrend(MoreEnchantment plugin) {
      super(plugin, "skyrend", "裂空", EnchantTarget.TRIDENT, 5);
      this.originKey = new NamespacedKey(plugin, "skyrend_origin");
   }

   private double speedBonus(int level) {
      return Math.min(this.num("max-speed-bonus", 0.45), this.num("speed-per-level", 0.07) * (double)level);
   }

   @Override
   public String describe(int level) {
      double perBlock = this.num("damage-per-block-per-level", 0.02) * (double)level;
      double max = this.num("max-bonus", 0.8);
      return "投掷飞行速度 +" + Math.round(this.speedBonus(level) * 100.0) + "%，每飞 1 格伤害 +" + Math.round(perBlock * 100.0) + "%（上限 " + Math.round(max * 100.0) + "%）";
   }

   @Override
   public void onThrow(Player thrower, Trident trident, int level) {
      double factor = 1.0 + this.speedBonus(level);
      trident.setVelocity(trident.getVelocity().multiply(factor));
      Location origin = thrower.getLocation();
      trident.getPersistentDataContainer()
         .set(this.originKey, PersistentDataType.STRING, origin.getX() + "," + origin.getY() + "," + origin.getZ());
   }

   @Override
   public void onThrowHit(Player thrower, Trident trident, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double distance = this.distanceTravelled(thrower, trident, victim.getLocation());
      double bonus = Math.min(this.num("max-bonus", 0.8), this.num("damage-per-block-per-level", 0.02) * (double)level * distance);
      if (bonus <= 0.0) {
         return;
      }

      event.setDamage(event.getDamage() * (1.0 + bonus));
      Particle particle = Compat.particle("END_ROD", "CRIT");
      if (particle != null && distance >= this.num("min-distance", 4.0)) {
         victim.getWorld().spawnParticle(particle, victim.getLocation().add(0.0, 1.0, 0.0), 8, 0.2, 0.3, 0.2, 0.02);
      }
   }

   private double distanceTravelled(Player thrower, Trident trident, Location hit) {
      String raw = (String)trident.getPersistentDataContainer().get(this.originKey, PersistentDataType.STRING);
      Location origin = thrower.getLocation();
      if (raw != null) {
         String[] parts = raw.split(",");
         if (parts.length == 3) {
            try {
               origin = new Location(
                  hit.getWorld(),
                  Double.parseDouble(parts[0]),
                  Double.parseDouble(parts[1]),
                  Double.parseDouble(parts[2])
               );
            } catch (NumberFormatException var7) {
            }
         }
      }

      return origin.distance(hit);
   }
}
