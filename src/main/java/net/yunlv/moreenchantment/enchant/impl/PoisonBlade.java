/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Particle
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class PoisonBlade
extends CustomEnchant {
    public PoisonBlade(MoreEnchantment plugin) {
        super(plugin, "poison", "\u5267\u6bd2", EnchantTarget.WEAPON, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.12) * (double)level);
        int ticks = this.integer("duration-ticks", 80) + (level - 1) * 20;
        return Math.round(chance * 100.0) + "% \u6982\u7387\u4f7f\u76ee\u6807\u4e2d\u6bd2 " + ticks / 20 + " \u79d2\uff08\u7b49\u7ea7 " + level + "\uff09";
    }

    @Override
    public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.12) * (double)level);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        int ticks = this.integer("duration-ticks", 80) + (level - 1) * 20;
        victim.addPotionEffect(new PotionEffect(PotionEffectType.POISON, ticks, Math.max(0, level - 1), false, true, true));
        victim.getWorld().spawnParticle(Particle.VILLAGER_HAPPY, victim.getLocation().add(0.0, 1.0, 0.0), 6, 0.3, 0.3, 0.3, 0.0);
    }
}

