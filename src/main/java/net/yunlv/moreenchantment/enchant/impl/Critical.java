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

public final class Critical
extends CustomEnchant {
    public Critical(MoreEnchantment plugin) {
        super(plugin, "crit", "\u66b4\u51fb", EnchantTarget.WEAPON, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.08) * (double)level);
        return Math.round(chance * 100.0) + "% \u6982\u7387\u9020\u6210 " + this.num("multiplier", 1.8) + " \u500d\u4f24\u5bb3";
    }

    @Override
    public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.08) * (double)level);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        event.setDamage(event.getDamage() * this.num("multiplier", 1.8));
        victim.getWorld().spawnParticle(Particle.CRIT, victim.getLocation().add(0.0, 1.0, 0.0), 14, 0.35, 0.45, 0.35, 0.15);
        victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 0.8f, 1.2f);
    }
}

