package net.yunlv.moreenchantment.enchant.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Rend extends CustomEnchant {
   private static final String MODIFIER_NAME = "moreenchant-rend";
   private static final Map<UUID, AttributeModifier> ACTIVE = new HashMap<>();

   public Rend(MoreEnchantment plugin) {
      super(plugin, "rend", "撕裂", EnchantTarget.SPEAR, 5);
   }

   private double armorReduction(int level) {
      return this.num("armor-per-level", 1.0) * (double)level;
   }

   @Override
   public String describe(int level) {
      return "命中使目标护甲 -"
         + String.format("%.1f", this.armorReduction(level))
         + "，持续 "
         + String.format("%.1f", (double)this.integer("duration-ticks", 100) / 20.0)
         + " 秒";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      Attribute armor = Compat.armor();
      if (armor != null) {
         AttributeInstance instance = victim.getAttribute(armor);
         if (instance != null) {
            UUID key = victim.getUniqueId();
            UUID id = UUID.nameUUIDFromBytes(("moreenchant-rend:" + key).getBytes());

            try {
               AttributeModifier previous = ACTIVE.remove(key);
               if (previous != null) {
                  instance.removeModifier(previous);
               }

               AttributeModifier modifier = new AttributeModifier(id, "moreenchant-rend", -this.armorReduction(level), Operation.ADD_NUMBER);
               instance.addModifier(modifier);
               ACTIVE.put(key, modifier);
            } catch (Throwable var11) {
               return;
            }

            int ticks = Math.max(20, this.integer("duration-ticks", 100));
            this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
               if (victim.isValid()) {
                  AttributeInstance again = victim.getAttribute(armor);
                  AttributeModifier modifierx = ACTIVE.remove(key);
                  if (again != null && modifierx != null) {
                     try {
                        again.removeModifier(modifierx);
                     } catch (Throwable var6x) {
                     }
                  }
               }
            }, (long)ticks);
         }
      }
   }
}
