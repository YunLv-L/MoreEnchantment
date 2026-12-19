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
        super(plugin, "explosive", "爆裂箭", EnchantTarget.BOW, 3);
    }

    @Override
    public String describe(int level) {
        return "箭矢命中时产生威力 " + String.format("%.1f", this.num("power-per-level", 0.6) * (double)level) + " 的爆炸（不破坏方块）";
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

