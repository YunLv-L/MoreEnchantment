package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Lifesteal
extends CustomEnchant {
    public Lifesteal(MoreEnchantment plugin) {
        super(plugin, "lifesteal", "吸血", EnchantTarget.WEAPON, 3);
    }

    @Override
    public String describe(int level) {
        double percent = this.num("heal-percent", 0.08) * (double)level;
        return "造成伤害的 " + Math.round(percent * 100.0) + "% 转化为自身生命值";
    }

    @Override
    public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        double heal = event.getFinalDamage() * this.num("heal-percent", 0.08) * (double)level;
        if (heal < 0.5) {
            return;
        }
        AttributeInstance attribute = attacker.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        double max = attribute != null ? attribute.getValue() : 20.0;
        double current = attacker.getHealth();
        if (current >= max) {
            return;
        }
        attacker.setHealth(Math.min(max, current + heal));
        attacker.getWorld().spawnParticle(Particle.HEART, attacker.getLocation().add(0.0, 2.2, 0.0), 3, 0.3, 0.1, 0.3, 0.0);
        attacker.playSound(attacker.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.6f);
    }
}

