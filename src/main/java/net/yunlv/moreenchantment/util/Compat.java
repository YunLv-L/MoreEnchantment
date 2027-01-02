package net.yunlv.moreenchantment.util;

import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.potion.PotionEffectType;

public final class Compat {
   private static Attribute maxHealth;

   private Compat() {
   }

   public static Particle particle(String... candidates) {
      for (String name : candidates) {
         try {
            return Particle.valueOf(name);
         } catch (IllegalArgumentException var6) {
         }
      }

      return null;
   }

   public static PotionEffectType potion(String... candidates) {
      for (String name : candidates) {
         try {
            Object value = PotionEffectType.class.getField(name).get(null);
            if (value instanceof PotionEffectType) {
               return (PotionEffectType)value;
            }
         } catch (ReflectiveOperationException var7) {
         }
      }

      return null;
   }

   public static Attribute maxHealth() {
      if (maxHealth == null) {
         for (String name : new String[]{"MAX_HEALTH", "GENERIC_MAX_HEALTH"}) {
            try {
               maxHealth = (Attribute)Attribute.class.getField(name).get(null);
               break;
            } catch (ReflectiveOperationException var5) {
            }
         }
      }

      return maxHealth;
   }
}
