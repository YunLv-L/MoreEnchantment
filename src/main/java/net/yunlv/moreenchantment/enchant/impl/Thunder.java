/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 */
package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Thunder
extends CustomEnchant {
    public Thunder(MoreEnchantment plugin) {
        super(plugin, "thunder", "\u96f7\u9706", EnchantTarget.WEAPON, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.1) * (double)level);
        double damage = this.num("bonus-damage", 3.0) * (double)level;
        return Math.round(chance * 100.0) + "% \u6982\u7387\u53ec\u5524\u843d\u96f7\u5e76\u9644\u52a0 " + String.format("%.1f", damage) + " \u70b9\u9b54\u6cd5\u4f24\u5bb3";
    }

    @Override
    public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.1) * (double)level);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        victim.getWorld().strikeLightningEffect(victim.getLocation());
        event.setDamage(event.getDamage() + this.num("bonus-damage", 3.0) * (double)level);
        victim.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, victim.getLocation().add(0.0, 1.0, 0.0), 20, 0.4, 0.6, 0.4, 0.1);
        victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.4f);
    }
}

