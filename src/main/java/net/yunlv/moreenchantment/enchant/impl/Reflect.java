/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Particle
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 */
package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public final class Reflect
extends CustomEnchant {
    private boolean reflecting;

    public Reflect(MoreEnchantment plugin) {
        super(plugin, "reflect", "\u8346\u68d8\u53cd\u4f24", EnchantTarget.ARMOR, 3);
    }

    @Override
    public String describe(int level) {
        double percent = this.num("percent-per-level", 0.03) * (double)level;
        return "\u53d7\u5230\u4f24\u5bb3\u7684 " + Math.round(percent * 100.0) + "% \u53cd\u5f39\u7ed9\u653b\u51fb\u8005";
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onDamaged(Player victim, int level, EntityDamageEvent event) {
        LivingEntity attacker;
        if (this.reflecting || !(event instanceof EntityDamageByEntityEvent)) {
            return;
        }
        EntityDamageByEntityEvent byEntity = (EntityDamageByEntityEvent)event;
        Entity damager = byEntity.getDamager();
        if (!(damager instanceof LivingEntity) || (attacker = (LivingEntity)damager).getUniqueId().equals(victim.getUniqueId())) {
            return;
        }
        double amount = event.getFinalDamage() * this.num("percent-per-level", 0.03) * (double)level;
        if (amount < 0.5) {
            return;
        }
        this.reflecting = true;
        try {
            attacker.damage(amount, (Entity)victim);
        }
        finally {
            this.reflecting = false;
        }
        victim.getWorld().spawnParticle(Particle.CRIT_MAGIC, victim.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.3, 0.3, 0.1);
    }
}

