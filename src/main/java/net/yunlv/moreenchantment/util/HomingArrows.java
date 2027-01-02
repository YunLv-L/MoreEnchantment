package net.yunlv.moreenchantment.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public final class HomingArrows implements Listener {
   private final MoreEnchantment plugin;
   private final Map<UUID, HomingArrows.Tracked> arrows = new HashMap<>();
   private BukkitTask task;

   public HomingArrows(MoreEnchantment plugin) {
      this.plugin = plugin;
      Bukkit.getPluginManager().registerEvents(this, plugin);
   }

   public void track(Arrow arrow, Player shooter, int level, double turnPerLevel, double range) {
      this.arrows.put(arrow.getUniqueId(), new HomingArrows.Tracked(arrow, shooter.getUniqueId(), level, Math.min(0.35, turnPerLevel * (double)level), range));
   }

   public void start() {
      if (this.task != null) {
         this.task.cancel();
      }

      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 1L, 1L);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
         this.task = null;
      }

      this.arrows.clear();
   }

   private void tick() {
      if (!this.arrows.isEmpty()) {
         Iterator<Entry<UUID, HomingArrows.Tracked>> it = this.arrows.entrySet().iterator();

         while (it.hasNext()) {
            HomingArrows.Tracked tracked = it.next().getValue();
            Arrow arrow = tracked.arrow;
            if (arrow != null && arrow.isValid() && !arrow.isOnGround() && !arrow.isDead()) {
               Player shooter = Bukkit.getPlayer(tracked.shooter);
               LivingEntity target = this.findTarget(arrow.getLocation(), tracked.range, shooter);
               if (target != null) {
                  Location from = arrow.getLocation();
                  Vector direction = target.getEyeLocation().toVector().subtract(from.toVector());
                  if (!(direction.lengthSquared() < 0.01)) {
                     direction.normalize();
                     Vector velocity = arrow.getVelocity();
                     double speed = velocity.length();
                     if (!(speed < 0.05)) {
                        Vector current = velocity.clone().normalize();
                        Vector blended = current.multiply(1.0 - tracked.turn).add(direction.multiply(tracked.turn));
                        if (!(blended.lengthSquared() < 1.0E-4)) {
                           arrow.setVelocity(blended.normalize().multiply(speed));
                           arrow.getWorld().spawnParticle(Particle.END_ROD, from, 1, 0.0, 0.0, 0.0, 0.0);
                        }
                     }
                  }
               }
            } else {
               it.remove();
            }
         }
      }
   }

   private LivingEntity findTarget(Location loc, double range, Player shooter) {
      LivingEntity best = null;
      double bestDistance = range * range;

      for (Entity entity : loc.getWorld().getNearbyEntities(loc, range, range, range)) {
         if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            if (!living.isDead()
               && living.isValid()
               && !(living instanceof ArmorStand)
               && (shooter == null || !living.getUniqueId().equals(shooter.getUniqueId()))) {
               double distance = loc.distanceSquared(living.getLocation());
               if (distance < bestDistance) {
                  bestDistance = distance;
                  best = living;
               }
            }
         }
      }

      return best;
   }

   @EventHandler
   public void onProjectileHit(ProjectileHitEvent event) {
      if (event.getEntity() instanceof Arrow arrow) {
         this.arrows.remove(arrow.getUniqueId());
      }
   }

   private static final class Tracked {
      final Arrow arrow;
      final UUID shooter;
      final int level;
      final double turn;
      final double range;

      Tracked(Arrow arrow, UUID shooter, int level, double turn, double range) {
         this.arrow = arrow;
         this.shooter = shooter;
         this.level = level;
         this.turn = turn;
         this.range = range;
      }
   }
}
