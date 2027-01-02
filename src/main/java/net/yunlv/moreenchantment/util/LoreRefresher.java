package net.yunlv.moreenchantment.util;

import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class LoreRefresher {
   private final MoreEnchantment plugin;

   public LoreRefresher(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   public int refresh(Player player) {
      int count = 0;
      PlayerInventory inventory = player.getInventory();
      ItemStack[] contents = inventory.getContents();

      for (ItemStack item : contents) {
         if (this.refreshOne(item)) {
            count++;
         }
      }

      inventory.setContents(contents);
      ItemStack[] enderChest = player.getEnderChest().getContents();

      for (ItemStack itemx : enderChest) {
         if (this.refreshOne(itemx)) {
            count++;
         }
      }

      player.getEnderChest().setContents(enderChest);
      if (count > 0) {
         player.updateInventory();
      }

      return count;
   }

   private boolean refreshOne(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         if (this.plugin.store().read(item).isEmpty()) {
            return false;
         } else {
            this.plugin.store().refreshLore(item);
            return true;
         }
      } else {
         return false;
      }
   }
}
