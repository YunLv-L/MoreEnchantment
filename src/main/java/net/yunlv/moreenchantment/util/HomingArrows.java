package net.yunlv.moreenchantment.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public final class HomingArrows implements Listener {
   private final MoreEnchantment plugin;
   private final Map<UUID, HomingArrows.Tracked> arrows = new HashMap<>();
   private final NamespacedKey shooterKey;
   private BukkitTask task;

   public HomingArrows(MoreEnchantment plugin) {
      this.plugin = plugin;
      this.shooterKey = new NamespacedKey(plugin, "homing_shooter");
      Bukkit.getPluginManager().registerEvents(this, plugin);
   }

   public void track(Arrow arrow, Player shooter, int level, double turnPerLevel, double range) {
      UUID shooterId = shooter.getUniqueId();
      this.arrows.put(arrow.getUniqueId(), new HomingArrows.Tracked(arrow, shooterId, level, Math.min(0.35, turnPerLevel * (double)level), range));
      arrow.getPersistentDataContainer().set(this.shooterKey, PersistentDataType.STRING, shooterId.toString());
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
         long grace = this.plugin.getConfig().getLong("enchantments.homing.grace-ms", 120L);
         double safeRadiusSq = this.plugin.getConfig().getDouble("enchantments.homing.shooter-safe-radius", 2.0);
         if (safeRadiusSq <= 0.0) {
            safeRadiusSq = 0.0;
         } else {
            safeRadiusSq *= safeRadiusSq;
         }

         Iterator<Entry<UUID, HomingArrows.Tracked>> it = this.arrows.entrySet().iterator();

         while (it.hasNext()) {
            HomingArrows.Tracked tracked = it.next().getValue();
            Arrow arrow = tracked.arrow;
            if (arrow != null && arrow.isValid() && !arrow.isOnGround() && !arrow.isDead()) {
               if (System.currentTimeMillis() - tracked.launchAt >= grace) {
                  Player shooter = Bukkit.getPlayer(tracked.shooter);
                  LivingEntity target = this.findTarget(arrow.getLocation(), tracked.range, tracked.shooter, shooter, safeRadiusSq);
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
               }
            } else {
               it.remove();
            }
         }
      }
   }

   private LivingEntity findTarget(Location loc, double range, UUID shooterId, Player shooter, double safeRadiusSq) {
      LivingEntity best = null;
      double bestDistance = range * range;

      for (Entity entity : loc.getWorld().getNearbyEntities(loc, range, range, range)) {
         if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            if (!living.isDead() && living.isValid() && !(living instanceof ArmorStand) && !living.isInvulnerable()) {
               if (living instanceof Player) {
                  Player player = (Player)living;
                  if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                     continue;
                  }
               }

               if ((shooterId == null || !living.getUniqueId().equals(shooterId))
                  && !this.isOwnedBy(living, shooterId)
                  && (shooter == null || !(safeRadiusSq > 0.0) || !(living.getLocation().distanceSquared(shooter.getLocation()) < safeRadiusSq))) {
                  double distance = loc.distanceSquared(living.getLocation());
                  if (distance < bestDistance) {
                     bestDistance = distance;
                     best = living;
                  }
               }
            }
         }
      }

      return best;
   }

   private boolean isOwnedBy(Entity entity, UUID ownerId) {
      if (ownerId == null) {
         return false;
      } else {
         PersistentDataContainer container = entity.getPersistentDataContainer();

         for (NamespacedKey key : container.getKeys()) {
            if ("pet_owner".equals(key.getKey())) {
               String raw = (String)container.get(key, PersistentDataType.STRING);
               if (raw != null) {
                  try {
                     if (UUID.fromString(raw).equals(ownerId)) {
                        return true;
                     }
                  } catch (IllegalArgumentException var8) {
                  }
               }
            }
         }

         if (!(entity instanceof Tameable tameable)) {
            return false;
         } else {
            UUID tameOwner;
            try {
               AnimalTamer owner = tameable.getOwner();
               tameOwner = owner == null ? null : owner.getUniqueId();
            } catch (Throwable ignored) {
               tameOwner = null;
            }

            return tameOwner != null && tameOwner.equals(ownerId);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageByEntityEvent event) {
      if (event.getDamager() instanceof Arrow arrow) {
         String raw = (String)arrow.getPersistentDataContainer().get(this.shooterKey, PersistentDataType.STRING);
         if (raw != null) {
            UUID shooterId;
            try {
               shooterId = UUID.fromString(raw);
            } catch (IllegalArgumentException var6) {
               return;
            }

            Entity victim = event.getEntity();
            if (victim.getUniqueId().equals(shooterId) || this.isOwnedBy(victim, shooterId)) {
               event.setCancelled(true);
               this.arrows.remove(arrow.getUniqueId());
               arrow.remove();
            }
         }
      }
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
      final long launchAt;

      Tracked(Arrow arrow, UUID shooter, int level, double turn, double range) {
         this.arrow = arrow;
         this.shooter = shooter;
         this.level = level;
         this.turn = turn;
         this.range = range;
         this.launchAt = System.currentTimeMillis();
      }
   }
}
