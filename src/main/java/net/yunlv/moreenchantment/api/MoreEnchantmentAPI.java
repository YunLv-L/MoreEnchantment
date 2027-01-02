package net.yunlv.moreenchantment.api;

import java.util.Collection;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.Budget;
import org.bukkit.inventory.ItemStack;

/**
 * 1.5 对外 API：其他插件可以查询、读写自定义附魔，不用碰 PDC 细节。
 * 用法：MoreEnchantmentAPI.ready() 为 true 时调用其余方法。
 */
public final class MoreEnchantmentAPI {
   private MoreEnchantmentAPI() {
   }

   private static MoreEnchantment plugin() {
      return MoreEnchantment.instance();
   }

   public static boolean ready() {
      return plugin() != null && plugin().isEnabled();
   }

   public static Collection<CustomEnchant> enchants() {
      return plugin().registry().all();
   }

   public static CustomEnchant enchant(String id) {
      return plugin().registry().get(id);
   }

   public static Map<String, Integer> levels(ItemStack item) {
      return plugin().store().read(item);
   }

   public static int level(ItemStack item, String id) {
      return plugin().store().level(item, id);
   }

   public static boolean setLevel(ItemStack item, String id, int level) {
      return plugin().store().setLevel(item, id, level);
   }

   public static boolean apply(ItemStack item, String id, int level) {
      return plugin().store().apply(item, id, level);
   }

   public static void clear(ItemStack item) {
      plugin().store().clear(item);
   }

   public static void refreshLore(ItemStack item) {
      plugin().store().refreshLore(item);
   }

   public static int pointsUsed(ItemStack item) {
      return Budget.used(plugin(), plugin().store().read(item));
   }

   public static int pointsRemaining(ItemStack item) {
      return Budget.remaining(plugin(), plugin().store().read(item));
   }

   public static int pointsMax() {
      return Budget.max(plugin());
   }
}
