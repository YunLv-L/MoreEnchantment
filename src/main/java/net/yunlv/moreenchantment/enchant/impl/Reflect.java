package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public final class Reflect
extends CustomEnchant {
    private boolean reflecting;

    public Reflect(MoreEnchantment plugin) {
        super(plugin, "reflect", "荆棘反伤", EnchantTarget.ARMOR, 3);
    }

    @Override
    public String describe(int level) {
        double percent = this.num("percent-per-level", 0.03) * (double)level;
        return "受到伤害的 " + Math.round(percent * 100.0) + "% 反弹给攻击者";
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onDamaged(Player victim, int level, EntityDamageEvent event) {
        LivingEntity attacker;
        if (this.reflecting || !(event instanceof EntityDamageByEntityEvent)) {
            return;
        }
        EntityDamageByEntityEvent byEntity = (EntityDamageByEntityEvent)event;
        Entity damager = byEntity.getDamager();
        if (!(damager instanceof LivingEntity) || (attacker = (LivingEntity)damager).getUniqueId().equals(victim.getUniqueId())) {
            return;
        }
        double amount = event.getFinalDamage() * this.num("percent-per-level", 0.03) * (double)level;
        if (amount < 0.5) {
            return;
        }
        this.reflecting = true;
        try {
            attacker.damage(amount, (Entity)victim);
        }
        finally {
            this.reflecting = false;
        }
        victim.getWorld().spawnParticle(Particle.CRIT_MAGIC, victim.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.3, 0.3, 0.1);
    }
}

