package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

public final class AutoSmelt extends CustomEnchant {
   private Map<Material, ItemStack> recipes;

   public AutoSmelt(MoreEnchantment plugin) {
      super(plugin, "autosmelt", "自动熔炼", EnchantTarget.TOOL, 1);
   }

   @Override
   public String describe(int level) {
      return "方块掉落物自动按熔炉配方熔炼（如铁矿→铁锭、原木→木炭）";
   }

   @Override
   public List<ItemStack> modifyDrops(Player player, Block block, int level, List<ItemStack> drops) {
      if (drops.isEmpty()) {
         return drops;
      } else {
         Map<Material, ItemStack> table = this.table();
         List<ItemStack> result = new ArrayList<>(drops.size());

         for (ItemStack drop : drops) {
            ItemStack smelted = table.get(drop.getType());
            if (smelted == null) {
               result.add(drop);
            } else {
               ItemStack copy = smelted.clone();
               copy.setAmount(drop.getAmount());
               result.add(copy);
            }
         }

         return result;
      }
   }

   private Map<Material, ItemStack> table() {
      if (this.recipes != null) {
         return this.recipes;
      } else {
         Map<Material, ItemStack> map = new HashMap<>();
         Iterator<Recipe> iterator = Bukkit.recipeIterator();

         while (iterator.hasNext()) {
            Recipe recipe = iterator.next();
            if (recipe instanceof FurnaceRecipe) {
               FurnaceRecipe furnace = (FurnaceRecipe)recipe;
               ItemStack input = furnace.getInput();
               if (input != null && input.getType() != Material.AIR) {
                  ItemStack output = furnace.getResult();
                  if (output.getType() != input.getType()) {
                     map.putIfAbsent(input.getType(), output);
                  }
               }
            }
         }

         this.recipes = map;
         return map;
      }
   }
}
