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
        super(plugin, "thunder", "雷霆", EnchantTarget.WEAPON, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(0.9, this.num("chance-per-level", 0.1) * (double)level);
        double damage = this.num("bonus-damage", 3.0) * (double)level;
        return Math.round(chance * 100.0) + "% 概率召唤落雷并附加 " + String.format("%.1f", damage) + " 点魔法伤害";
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

