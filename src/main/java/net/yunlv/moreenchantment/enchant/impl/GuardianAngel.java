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

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public final class GuardianAngel
extends CustomEnchant {
    public GuardianAngel(MoreEnchantment plugin) {
        super(plugin, "guardian", "\u5b88\u62a4\u5929\u4f7f", EnchantTarget.ARMOR, 1);
    }

    @Override
    public String describe(int level) {
        return "\u81f4\u547d\u4f24\u5bb3\u65f6\u514d\u6b7b\u5e76\u4fdd\u7559 1 \u70b9\u751f\u547d\uff0c\u51b7\u5374 " + this.integer("cooldown-seconds", 300) + " \u79d2";
    }

    @Override
    public void onDamaged(Player victim, int level, EntityDamageEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (victim.getHealth() - event.getFinalDamage() > 0.0) {
            return;
        }
        int cooldown = this.integer("cooldown-seconds", 300);
        if (!this.plugin.cooldowns().tryUse(victim.getUniqueId(), "guardian", cooldown)) {
            return;
        }
        event.setCancelled(true);
        victim.setHealth(1.0);
        victim.setFireTicks(0);
        victim.getWorld().spawnParticle(Particle.TOTEM, victim.getLocation().add(0.0, 1.0, 0.0), 30, 0.4, 0.6, 0.4, 0.25);
        victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
        victim.sendMessage("\u00a7d[\u5b88\u62a4\u5929\u4f7f] \u00a7f\u81f4\u547d\u4f24\u5bb3\u5df2\u88ab\u6321\u4e0b\uff0c\u51b7\u5374 " + cooldown + " \u79d2\u3002");
    }
}

