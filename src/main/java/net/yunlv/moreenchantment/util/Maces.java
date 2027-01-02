package net.yunlv.moreenchantment.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class Maces {
   private Maces() {
   }

   public static boolean isMace(ItemStack item) {
      return item != null && !item.getType().isAir() && item.getType().name().equals("MACE");
   }

   public static boolean isSmash(Player player, double threshold) {
      return FallTracker.peek(player) >= threshold;
   }
}
