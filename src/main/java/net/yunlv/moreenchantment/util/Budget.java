package net.yunlv.moreenchantment.util;

import java.util.Map;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * 2.0 点数预算：每件装备最多承受 N 点附魔点数，附魔按 tier 计费（一级 = tier 点）。
 * 目的不是削弱某一本书，而是让「堆满」变成「取舍」。
 */
public final class Budget {
   public static final String BYPASS_PERMISSION = "moreenchant.bypass.budget";
   private static final int DEFAULT_TIER = 3;

   private Budget() {
   }

   public static boolean enabled(MoreEnchantment plugin) {
      return plugin.flag("settings.point-budget.enabled", true);
   }

   public static int max(MoreEnchantment plugin) {
      return Math.max(1, plugin.integer("settings.point-budget.max-points", 25));
   }

   public static int tierOf(MoreEnchantment plugin, String id) {
      CustomEnchant enchant = plugin.registry().get(id);
      return enchant == null ? DEFAULT_TIER : enchant.tier();
   }

   public static int used(MoreEnchantment plugin, Map<String, Integer> data) {
      int total = 0;

      for (Entry<String, Integer> entry : data.entrySet()) {
         if (entry.getValue() != null && entry.getValue() > 0) {
            total += entry.getValue() * tierOf(plugin, entry.getKey());
         }
      }

      return total;
   }

   public static int remaining(MoreEnchantment plugin, Map<String, Integer> data) {
      return max(plugin) - used(plugin, data);
   }

   /**
    * 检查候选物品是否超出点数预算，超了返回给玩家看的提示，没超返回 null。
    */
   public static String check(MoreEnchantment plugin, Player player, ItemStack item) {
      if (item == null || !enabled(plugin)) {
         return null;
      } else if (player != null && player.hasPermission(BYPASS_PERMISSION)) {
         return null;
      } else {
         int used = used(plugin, plugin.store().read(item));
         int max = max(plugin);
         return used > max ? "点数超限：" + used + " / " + max + "，请先用砂轮剥离部分附魔" : null;
      }
   }
}
