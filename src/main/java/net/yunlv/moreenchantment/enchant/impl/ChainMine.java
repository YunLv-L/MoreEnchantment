package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.MiningPipeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ChainMine extends CustomEnchant {
   public ChainMine(MoreEnchantment plugin) {
      super(plugin, "chainmine", "连锁挖掘", EnchantTarget.TOOL, 3);
   }

   @Override
   public String describe(int level) {
      int perLevel = this.integer("blocks-per-level", 8);
      int max = Math.min(this.integer("max-blocks", 48), perLevel * level);
      return "破坏矿石/原木时连带破坏 " + max + " 个相邻同种方块";
   }

   @Override
   public void onBlockBreak(Player player, Block block, int level, List<ItemStack> extraDrops) {
      Material material = block.getType();
      if (this.chainable(material)) {
         int limit = Math.min(this.integer("max-blocks", 48), this.integer("blocks-per-level", 8) * level);
         Location origin = block.getLocation();
         ItemStack tool = player.getInventory().getItemInMainHand();
         Set<Block> visited = new HashSet<>();
         List<Block> queue = new ArrayList<>();
         visited.add(block);
         queue.add(block);
         int broken = 0;

         while (!queue.isEmpty() && broken < limit) {
            Block current = queue.remove(queue.size() - 1);

            for (Block neighbour : this.neighbours(current)) {
               if (neighbour.getType() == material && !visited.contains(neighbour)) {
                  visited.add(neighbour);
                  if (!(neighbour.getLocation().distanceSquared(origin) > 36.0)) {
                     extraDrops.addAll(MiningPipeline.breakBlock(player, neighbour, tool));
                     if (++broken >= limit) {
                        break;
                     }

                     queue.add(neighbour);
                  }
               }
            }
         }
      }
   }

   private boolean chainable(Material material) {
      if (!this.flag("only-ore-and-wood", true)) {
         return true;
      } else {
         String name = material.name();
         return name.endsWith("_ORE") || name.equals("ANCIENT_DEBRIS") || name.endsWith("_LOG") || name.endsWith("_WOOD");
      }
   }

   private List<Block> neighbours(Block block) {
      List<Block> list = new ArrayList<>(6);
      list.add(block.getRelative(1, 0, 0));
      list.add(block.getRelative(-1, 0, 0));
      list.add(block.getRelative(0, 1, 0));
      list.add(block.getRelative(0, -1, 0));
      list.add(block.getRelative(0, 0, 1));
      list.add(block.getRelative(0, 0, -1));
      return list;
   }
}
