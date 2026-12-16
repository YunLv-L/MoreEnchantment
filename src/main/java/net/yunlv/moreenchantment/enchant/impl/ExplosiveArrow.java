/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Sound
 *  org.bukkit.World
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 */
package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class ExplosiveArrow
extends CustomEnchant {
    public ExplosiveArrow(MoreEnchantment plugin) {
        super(plugin, "explosive", "\u7206\u88c2\u7bad", EnchantTarget.BOW, 3);
    }

    @Override
    public String describe(int level) {
        return "\u7bad\u77e2\u547d\u4e2d\u65f6\u4ea7\u751f\u5a01\u529b " + String.format("%.1f", this.num("power-per-level", 0.6) * (double)level) + " \u7684\u7206\u70b8\uff08\u4e0d\u7834\u574f\u65b9\u5757\uff09";
    }

    @Override
    public void onArrowHit(Player shooter, Arrow arrow, LivingEntity hit, int level, EntityDamageByEntityEvent event) {
        Location location = hit.getLocation();
        World world = location.getWorld();
        if (world == null) {
            return;
        }
        float power = (float)Math.min(6.0, this.num("power-per-level", 0.6) * (double)level);
        world.createExplosion(location, power, false, false, (Entity)shooter);
        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 1.0f);
    }
}

