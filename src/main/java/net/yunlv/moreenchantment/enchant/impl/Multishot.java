package net.yunlv.moreenchantment.enchant.impl;

import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.AbstractArrow.PickupStatus;
import org.bukkit.util.Vector;

public final class Multishot extends CustomEnchant {
   private static final ThreadLocal<Boolean> SPAWNING = ThreadLocal.withInitial(() -> false);

   public Multishot(MoreEnchantment plugin) {
      super(plugin, "multishot", "多重箭", EnchantTarget.BOW, 3);
   }

   @Override
   public String describe(int level) {
      int extra = Math.min(this.integer("max-extra", 2), this.integer("arrows-per-level", 1) * level);
      return "一次额外射出 " + extra + " 支箭（每支 " + Math.round(this.num("damage-multiplier", 0.7) * 100.0) + "% 伤害）";
   }

   @Override
   public void onArrowLaunch(Player shooter, Arrow arrow, int level) {
      if (!SPAWNING.get()) {
         int extra = Math.min(this.integer("max-extra", 2), this.integer("arrows-per-level", 1) * level);
         if (extra > 0) {
            Vector base = arrow.getVelocity();
            if (!(base.lengthSquared() < 0.01)) {
               double spread = this.num("spread-degrees", 6.0);
               Map<String, Integer> data = this.plugin.store().read(arrow);
               double multiplier = this.num("damage-multiplier", 0.7);
               SPAWNING.set(true);

               try {
                  for (int i = 1; i <= extra; i++) {
                     int step = (i + 1) / 2;
                     double angle = Math.toRadians(spread * (double)step) * (double)(i % 2 == 0 ? 1 : -1);
                     Vector direction = rotateYaw(base, angle);
                     Arrow child = (Arrow)shooter.launchProjectile(Arrow.class, direction);
                     child.setDamage(Math.max(0.5, arrow.getDamage() * multiplier));
                     child.setCritical(arrow.isCritical());
                     child.setPickupStatus(PickupStatus.DISALLOWED);
                     if (!data.isEmpty()) {
                        this.plugin.store().write(child, data);
                     }
                  }
               } finally {
                  SPAWNING.set(false);
               }
            }
         }
      }
   }

   private static Vector rotateYaw(Vector velocity, double angle) {
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      double x = velocity.getX() * cos + velocity.getZ() * sin;
      double z = -velocity.getX() * sin + velocity.getZ() * cos;
      return new Vector(x, velocity.getY(), z);
   }
}
