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
        super(plugin, "guardian", "守护天使", EnchantTarget.ARMOR, 1);
    }

    @Override
    public String describe(int level) {
        return "致命伤害时免死并保留 1 点生命，冷却 " + this.integer("cooldown-seconds", 300) + " 秒";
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
        victim.sendMessage("§d[守护天使] §f致命伤害已被挡下，冷却 " + cooldown + " 秒。");
    }
}

