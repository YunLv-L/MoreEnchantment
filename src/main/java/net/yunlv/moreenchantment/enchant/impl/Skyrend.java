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

   public Skyrend(MoreEnchantment var1) {
      super(var1, "skyrend", "裂空", EnchantTarget.TRIDENT, 5);
      this.originKey = new NamespacedKey(var1, "skyrend_origin");
   }

   private double speedBonus(int var1) {
      return Math.min(this.num("max-speed-bonus", 0.45), this.num("speed-per-level", 0.07) * (double)var1);
   }

   @Override
   public String describe(int var1) {
      double var2 = this.num("damage-per-block-per-level", 0.02) * (double)var1;
      double var4 = this.num("max-bonus", 0.8);
      return "投掷飞行速度 +" + Math.round(this.speedBonus(var1) * 100.0) + "%，每飞 1 格伤害 +" + Math.round(var2 * 100.0) + "%（上限 " + Math.round(var4 * 100.0) + "%）";
   }

   @Override
   public void onThrow(Player var1, Trident var2, int var3) {
      double var4 = 1.0 + this.speedBonus(var3);
      var2.setVelocity(var2.getVelocity().multiply(var4));
      Location var6 = var1.getLocation();
      var2.getPersistentDataContainer().set(this.originKey, PersistentDataType.STRING, var6.getX() + "," + var6.getY() + "," + var6.getZ());
   }

   @Override
   public void onThrowHit(Player var1, Trident var2, LivingEntity var3, int var4, EntityDamageByEntityEvent var5) {
      double var6 = this.distanceTravelled(var1, var2, var3.getLocation());
      double var8 = Math.min(this.num("max-bonus", 0.8), this.num("damage-per-block-per-level", 0.02) * (double)var4 * var6);
      if (!(var8 <= 0.0)) {
         var5.setDamage(var5.getDamage() * (1.0 + var8));
         Particle var10 = Compat.particle("END_ROD", "CRIT");
         if (var10 != null && var6 >= this.num("min-distance", 4.0)) {
            var3.getWorld().spawnParticle(var10, var3.getLocation().add(0.0, 1.0, 0.0), 8, 0.2, 0.3, 0.2, 0.02);
         }
      }
   }

   private double distanceTravelled(Player var1, Trident var2, Location var3) {
      String var4 = (String)var2.getPersistentDataContainer().get(this.originKey, PersistentDataType.STRING);
      Location var5 = var1.getLocation();
      if (var4 != null) {
         String[] var6 = var4.split(",");
         if (var6.length == 3) {
            try {
               var5 = new Location(var3.getWorld(), Double.parseDouble(var6[0]), Double.parseDouble(var6[1]), Double.parseDouble(var6[2]));
            } catch (NumberFormatException var8) {
            }
         }
      }

      return var5.distance(var3);
   }
}
