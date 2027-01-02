package net.yunlv.moreenchantment.util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class FallTracker {
   private static final Map<UUID, Double> FALLS = new HashMap<>();

   private FallTracker() {
   }

   public static void tick() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         double fall = (double)player.getFallDistance();
         if (fall > 0.5) {
            FALLS.merge(player.getUniqueId(), fall, Math::max);
         } else if (player.isOnGround()) {
            FALLS.remove(player.getUniqueId());
         }
      }
   }

   public static double peek(Player player) {
      return FALLS.getOrDefault(player.getUniqueId(), 0.0);
   }

   public static void clear(Player player) {
      FALLS.remove(player.getUniqueId());
   }

   public static void clearAll() {
      FALLS.clear();
   }
}
