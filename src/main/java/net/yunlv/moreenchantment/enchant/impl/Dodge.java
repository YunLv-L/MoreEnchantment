/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.entity.Player
 *  org.bukkit.event.entity.EntityDamageEvent
 */
package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public final class Dodge
extends CustomEnchant {
    public Dodge(MoreEnchantment plugin) {
        super(plugin, "dodge", "\u95ea\u907f", EnchantTarget.ARMOR, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(0.75, this.num("chance-per-level", 0.06) * (double)level);
        return Math.round(chance * 100.0) + "% \u6982\u7387\u5b8c\u5168\u95ea\u907f\u672c\u6b21\u4f24\u5bb3";
    }

    @Override
    public void onDamaged(Player victim, int level, EntityDamageEvent event) {
        double chance = Math.min(0.75, this.num("chance-per-level", 0.06) * (double)level);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        event.setCancelled(true);
        victim.getWorld().spawnParticle(Particle.CLOUD, victim.getLocation().add(0.0, 1.0, 0.0), 12, 0.3, 0.3, 0.3, 0.02);
        victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.6f, 1.6f);
    }
}

