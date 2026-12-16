/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Particle
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 *  org.bukkit.util.Vector
 */
package net.yunlv.moreenchantment.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public final class HomingArrows
implements Listener {
    private final MoreEnchantment plugin;
    private final Map<UUID, Tracked> arrows = new HashMap<UUID, Tracked>();
    private BukkitTask task;

    public HomingArrows(MoreEnchantment plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)plugin);
    }

    public void track(Arrow arrow, Player shooter, int level, double turnPerLevel, double range) {
        this.arrows.put(arrow.getUniqueId(), new Tracked(arrow, shooter.getUniqueId(), level, Math.min(0.35, turnPerLevel * (double)level), range));
    }

    public void start() {
        if (this.task != null) {
            this.task.cancel();
        }
        this.task = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::tick, 1L, 1L);
    }

    public void stop() {
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }
        this.arrows.clear();
    }

    private void tick() {
        if (this.arrows.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Tracked>> it = this.arrows.entrySet().iterator();
        while (it.hasNext()) {
            Vector current;
            Vector blended;
            Tracked tracked = it.next().getValue();
            Arrow arrow = tracked.arrow;
            if (arrow == null || !arrow.isValid() || arrow.isOnGround() || arrow.isDead()) {
                it.remove();
                continue;
            }
            Player shooter = Bukkit.getPlayer((UUID)tracked.shooter);
            LivingEntity target = this.findTarget(arrow.getLocation(), tracked.range, shooter);
            if (target == null) continue;
            Location from = arrow.getLocation();
            Vector direction = target.getEyeLocation().toVector().subtract(from.toVector());
            if (direction.lengthSquared() < 0.01) continue;
            direction.normalize();
            Vector velocity = arrow.getVelocity();
            double speed = velocity.length();
            if (speed < 0.05 || (blended = (current = velocity.clone().normalize()).multiply(1.0 - tracked.turn).add(direction.multiply(tracked.turn))).lengthSquared() < 1.0E-4) continue;
            arrow.setVelocity(blended.normalize().multiply(speed));
            arrow.getWorld().spawnParticle(Particle.END_ROD, from, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private LivingEntity findTarget(Location loc, double range, Player shooter) {
        LivingEntity best = null;
        double bestDistance = range * range;
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, range, range, range)) {
            double distance;
            LivingEntity living;
            if (!(entity instanceof LivingEntity) || (living = (LivingEntity)entity).isDead() || !living.isValid() || living instanceof ArmorStand || shooter != null && living.getUniqueId().equals(shooter.getUniqueId()) || !((distance = loc.distanceSquared(living.getLocation())) < bestDistance)) continue;
            bestDistance = distance;
            best = living;
        }
        return best;
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (projectile instanceof Arrow) {
            Arrow arrow = (Arrow)projectile;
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

