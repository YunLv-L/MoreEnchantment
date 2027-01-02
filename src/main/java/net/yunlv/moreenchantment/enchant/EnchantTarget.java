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

   public boolean accepts(ItemStack var1) {
      if (var1 != null && !var1.getType().isAir()) {
         Material var2 = var1.getType();
         String var3 = var2.name();

         return switch (this) {
            case WEAPON -> var3.endsWith("_SWORD") || var3.endsWith("_AXE");
            case TOOL -> var3.endsWith("_PICKAXE") || var3.endsWith("_AXE") || var3.endsWith("_SHOVEL") || var3.endsWith("_HOE");
            case ARMOR -> var3.endsWith("_HELMET")
            || var3.endsWith("_CHESTPLATE")
            || var3.endsWith("_LEGGINGS")
            || var3.endsWith("_BOOTS")
            || var2 == Material.ELYTRA;
            case MACE -> Maces.isMace(var1);
            case SPEAR -> var3.endsWith("_SPEAR");
            case TRIDENT -> var2 == Material.TRIDENT;
            case BOW -> var2 == Material.BOW || var2 == Material.CROSSBOW;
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
