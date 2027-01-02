package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class AbyssalFang extends CustomEnchant {
   public AbyssalFang(MoreEnchantment plugin) {
      super(plugin, "abyssalfang", "深渊之牙", EnchantTarget.TRIDENT, 5);
   }

   private double ignore(int level) {
      return Math.min(this.num("max-ignore", 0.6), this.num("armor-ignore-per-level", 0.08) * (double)level);
   }

   @Override
   public String describe(int level) {
      return "命中时无视目标 " + Math.round(this.ignore(level) * 100.0) + "% 的护甲减伤（近战与投掷均生效）";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      this.apply(attacker, victim, level, event);
   }

   @Override
   public void onThrowHit(Player thrower, org.bukkit.entity.Trident trident, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      this.apply(thrower, victim, level, event);
   }

   private void apply(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double armorPoints = 0.0;
      Attribute attribute = Compat.armor();
      if (attribute != null) {
         AttributeInstance instance = victim.getAttribute(attribute);
         if (instance != null) {
            armorPoints = instance.getValue();
         }
      }

      if (armorPoints <= 0.0) {
         return;
      }

      double reduction = Math.min(this.num("max-armor-reduction", 0.8), armorPoints * this.num("armor-per-point", 0.04));
      double extra = reduction * this.ignore(level);
      if (extra <= 0.0) {
         return;
      }

      event.setDamage(event.getDamage() * (1.0 + extra));
      Particle particle = Compat.particle("SQUID_INK", "CRIT");
      if (particle != null) {
         victim.getWorld().spawnParticle(particle, victim.getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.3, 0.3, 0.01);
      }
   }
}
