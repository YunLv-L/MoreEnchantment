/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.ProjectileLaunchEvent
 *  org.bukkit.event.player.PlayerExpChangeEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.persistence.PersistentDataHolder
 *  org.bukkit.projectiles.ProjectileSource
 */
package net.yunlv.moreenchantment.listener;

import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.projectiles.ProjectileSource;

public final class CombatListener
implements Listener {
    private final MoreEnchantment plugin;

    public CombatListener(MoreEnchantment plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onAttack(EntityDamageByEntityEvent event) {
        Entity entity = event.getDamager();
        if (!(entity instanceof Player)) {
            return;
        }
        Player attacker = (Player)entity;
        Entity entity2 = event.getEntity();
        if (!(entity2 instanceof LivingEntity)) {
            return;
        }
        LivingEntity victim = (LivingEntity)entity2;
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        Map<String, Integer> data = this.plugin.store().read(weapon);
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
            if (enchant == null || !enchant.enabled()) continue;
            enchant.onAttack(attacker, victim, entry.getValue(), event);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onDamaged(EntityDamageEvent event) {
        if (event.isCancelled()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) {
            return;
        }
        Player victim = (Player)entity;
        Map<String, Integer> data = this.plugin.store().armourLevels(victim.getInventory().getArmorContents());
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            if (event.isCancelled()) {
                return;
            }
            CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
            if (enchant == null || !enchant.enabled()) continue;
            enchant.onDamaged(victim, entry.getValue(), event);
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onArrowLaunch(ProjectileLaunchEvent event) {
        CustomEnchant enchant;
        Projectile projectile = event.getEntity();
        if (!(projectile instanceof Arrow)) {
            return;
        }
        Arrow arrow = (Arrow)projectile;
        ProjectileSource projectileSource = arrow.getShooter();
        if (!(projectileSource instanceof Player)) {
            return;
        }
        Player shooter = (Player)projectileSource;
        ItemStack held = shooter.getInventory().getItemInMainHand();
        Map<String, Integer> data = this.plugin.store().read(held);
        if (data.isEmpty()) {
            return;
        }
        this.plugin.store().write((PersistentDataHolder)arrow, data);
        int level = data.getOrDefault("homing", 0);
        if (level > 0 && (enchant = this.plugin.registry().get("homing")) != null && enchant.enabled()) {
            enchant.onArrowLaunch(shooter, arrow, level);
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onArrowHit(EntityDamageByEntityEvent event) {
        Entity entity = event.getDamager();
        if (!(entity instanceof Arrow)) {
            return;
        }
        Arrow arrow = (Arrow)entity;
        Entity entity2 = event.getEntity();
        if (!(entity2 instanceof LivingEntity)) {
            return;
        }
        LivingEntity victim = (LivingEntity)entity2;
        ProjectileSource projectileSource = arrow.getShooter();
        if (!(projectileSource instanceof Player)) {
            return;
        }
        Player shooter = (Player)projectileSource;
        Map<String, Integer> data = this.plugin.store().read((PersistentDataHolder)arrow);
        if (data.isEmpty()) {
            data = this.plugin.store().read(shooter.getInventory().getItemInMainHand());
        }
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
            if (enchant == null || !enchant.enabled()) continue;
            enchant.onArrowHit(shooter, arrow, victim, entry.getValue(), event);
        }
    }

    @EventHandler(priority=EventPriority.NORMAL)
    public void onExpGain(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        Map<String, Integer> data = this.plugin.store().read(player.getInventory().getItemInMainHand());
        int level = data.getOrDefault("expboost", 0);
        if (level <= 0) {
            return;
        }
        CustomEnchant enchant = this.plugin.registry().get("expboost");
        if (enchant != null && enchant.enabled()) {
            enchant.onExpGain(player, level, event);
        }
    }
}

