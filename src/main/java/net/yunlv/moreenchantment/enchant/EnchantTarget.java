package net.yunlv.moreenchantment.enchant;

import net.yunlv.moreenchantment.util.Maces;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum EnchantTarget {
   WEAPON,
   TOOL,
   ARMOR,
   MACE,
   SPEAR,
   TRIDENT,
   BOW,
   ANY;

   private EnchantTarget() {
   }

   public boolean accepts(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         Material material = item.getType();
         String name = material.name();

         return switch (this) {
            case WEAPON -> name.endsWith("_SWORD") || name.endsWith("_AXE");
            case TOOL -> name.endsWith("_PICKAXE") || name.endsWith("_AXE") || name.endsWith("_SHOVEL") || name.endsWith("_HOE");
            case ARMOR -> name.endsWith("_HELMET")
            || name.endsWith("_CHESTPLATE")
            || name.endsWith("_LEGGINGS")
            || name.endsWith("_BOOTS")
            || material == Material.ELYTRA;
            case MACE -> Maces.isMace(item);
            case SPEAR -> name.endsWith("_SPEAR");
            case TRIDENT -> material == Material.TRIDENT;
            case BOW -> material == Material.BOW || material == Material.CROSSBOW;
            case ANY -> true;
         };
      } else {
         return false;
      }
   }

   public String displayName() {
      return switch (this) {
         case WEAPON -> "武器";
         case TOOL -> "工具";
         case ARMOR -> "护甲";
         case MACE -> "重锤";
         case SPEAR -> "矛";
         case TRIDENT -> "三叉戟";
         case BOW -> "弓弩";
         case ANY -> "任意";
      };
   }
}
