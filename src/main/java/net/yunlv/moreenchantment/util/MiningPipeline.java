package net.yunlv.moreenchantment.util;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

public final class MiningPipeline {
   private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

   private MiningPipeline() {
   }

   public static boolean busy() {
      return DEPTH.get() > 0;
   }

   public static List<ItemStack> breakBlock(Player player, Block block, ItemStack tool) {
      DEPTH.set(DEPTH.get() + 1);

      List<ItemStack> drops;
      try {
         BlockBreakEvent event = new BlockBreakEvent(block, player);
         Bukkit.getPluginManager().callEvent(event);
         if (!event.isCancelled()) {
            drops = new ArrayList<>();
            if (event.isDropItems() && player.getGameMode() != GameMode.CREATIVE) {
               drops.addAll(block.getDrops(tool, player));
            }

            block.setType(Material.AIR, true);
            return drops;
         }

         drops = new ArrayList<>();
      } finally {
         DEPTH.set(DEPTH.get() - 1);
      }

      return drops;
   }
}
