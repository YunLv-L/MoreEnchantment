package net.yunlv.moreenchantment.conflict;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class ConflictRules {
   private final MoreEnchantment plugin;
   private final Map<String, Set<String>> customPairs = new LinkedHashMap<>();
   private final Map<String, Set<String>> vanillaPairs = new LinkedHashMap<>();
   private final List<ConflictRules.Group> groups = new ArrayList<>();
   private boolean enabled = true;

   public ConflictRules(MoreEnchantment var1) {
      this.plugin = var1;
      this.reload();
   }

   public void reload() {
      this.customPairs.clear();
      this.vanillaPairs.clear();
      this.groups.clear();
      this.enabled = this.plugin.getConfig().getBoolean("conflicts.enabled", true);
      boolean var1 = this.plugin.getConfig().getBoolean("conflicts.use-defaults", true);
      if (this.enabled) {
         if (var1) {
            this.loadDefaults();
         }

         for (String var3 : this.plugin.getConfig().getStringList("conflicts.remove")) {
            String[] var4 = var3.split("[:=]");
            if (var4.length == 2) {
               this.removePair(text(var4[0]), text(var4[1]));
            }
         }

         ConfigurationSection var11 = this.plugin.getConfig().getConfigurationSection("conflicts.custom");
         if (var11 != null) {
            for (String var14 : var11.getKeys(false)) {
               for (String var6 : var11.getStringList(var14)) {
                  this.addPair(text(var14), text(var6));
               }
            }
         }

         ConfigurationSection var13 = this.plugin.getConfig().getConfigurationSection("conflicts.vanilla");
         if (var13 != null) {
            for (String var17 : var13.getKeys(false)) {
               Set var19 = this.vanillaPairs.computeIfAbsent(text(var17), var0 -> new LinkedHashSet<>());

               for (String var8 : var13.getStringList(var17)) {
                  var19.add(text(var8));
               }
            }
         }

         ConfigurationSection var16 = this.plugin.getConfig().getConfigurationSection("conflicts.groups");
         if (var16 != null) {
            for (String var20 : var16.getKeys(false)) {
               ConfigurationSection var21 = var16.getConfigurationSection(var20);
               if (var21 != null) {
                  ArrayList var22 = new ArrayList();

                  for (String var10 : var21.getStringList("members")) {
                     var22.add(text(var10));
                  }

                  int var23 = var21.getInt("max", 1);
                  boolean var24 = "SET".equalsIgnoreCase(var21.getString("scope", "ITEM"));
                  if (!var22.isEmpty() && var23 > 0) {
                     this.groups.add(new ConflictRules.Group(var20, var22, var23, var24));
                  }
               }
            }
         }
      }
   }

   private void loadDefaults() {
      this.addPair("crit", "execute");
      this.addPair("momentum", "potential");
      this.addPair("frost", "poison");
      this.addPair("bleed", "poison");
      this.addPair("aftershock", "shockwave");
      this.addPair("autosmelt", "telepathy");
      this.addPair("fortune", "autosmelt");
      this.addPair("dodge", "bastion");
      this.addVanilla("expboost", "mending", "infinity");
      this.addVanilla("fortune", "fortune");
      this.addVanilla("telepathy", "silk_touch");
      this.addVanilla("autosmelt", "silk_touch");
      this.addVanilla("haste", "efficiency");
      this.addVanilla("tidepull", "riptide");
      this.addVanilla("skyrend", "riptide");
      this.addVanilla("tsunami", "riptide");
      this.groups.add(new ConflictRules.Group("armor-defense", Arrays.asList("dodge", "bastion", "reflect"), 2, true));
      this.groups.add(new ConflictRules.Group("armor-life", Arrays.asList("guardian"), 1, true));
   }

   private void addPair(String var1, String var2) {
      if (!var1.equals(var2)) {
         this.customPairs.computeIfAbsent(var1, var0 -> new LinkedHashSet<>()).add(var2);
         this.customPairs.computeIfAbsent(var2, var0 -> new LinkedHashSet<>()).add(var1);
      }
   }

   private void removePair(String var1, String var2) {
      Set var3 = this.customPairs.get(var1);
      if (var3 != null) {
         var3.remove(var2);
         if (var3.isEmpty()) {
            this.customPairs.remove(var1);
         }
      }

      Set var4 = this.customPairs.get(var2);
      if (var4 != null) {
         var4.remove(var1);
         if (var4.isEmpty()) {
            this.customPairs.remove(var2);
         }
      }
   }

   private void addVanilla(String var1, String... var2) {
      Set var3 = this.vanillaPairs.computeIfAbsent(var1, var0 -> new LinkedHashSet<>());
      var3.addAll(Arrays.asList(var2));
   }

   private static String text(String var0) {
      return var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);
   }

   public boolean enabled() {
      return this.enabled;
   }

   public List<String> check(Player var1, ItemStack var2, Map<String, Integer> var3) {
      ArrayList var4 = new ArrayList();
      if (this.enabled && var3 != null && !var3.isEmpty()) {
         for (Entry var6 : this.customPairs.entrySet()) {
            String var7 = (String)var6.getKey();
            if (var3.containsKey(var7)) {
               for (String var9 : (Set<String>)var6.getValue()) {
                  if (var7.compareTo(var9) <= 0 && var3.containsKey(var9)) {
                     var4.add(name(var7) + " 与 " + name(var9) + " 互斥，不能同时附在同一件物品上");
                  }
               }
            }
         }

         Map<Enchantment, Integer> var12 = this.vanillaEnchants(var2);
         if (!var12.isEmpty()) {
            for (String var15 : var3.keySet()) {
               Set var17 = this.vanillaPairs.get(var15);
               if (var17 != null && !var17.isEmpty()) {
                  for (Enchantment var10 : var12.keySet()) {
                     String var11 = enchantKey(var10);
                     if (var11 != null && var17.contains(var11)) {
                        var4.add(name(var15) + " 与原版「" + vanillaName(var11) + "」互斥");
                     }
                  }
               }
            }
         }

         for (ConflictRules.Group var16 : this.groups) {
            int var18 = 0;

            for (String var22 : var16.members) {
               if (var3.containsKey(var22)) {
                  var18++;
               }
            }

            if (var16.countSet && var1 != null) {
               var18 += this.countOnArmor(var1, var16, var2);
            }

            if (var18 > var16.max) {
               StringBuilder var21 = new StringBuilder();

               for (String var24 : var16.members) {
                  if (var21.length() > 0) {
                     var21.append(" / ");
                  }

                  var21.append(name(var24));
               }

               var4.add("「" + var21 + "」这类最多同时存在 " + var16.max + " 条，当前 " + var18 + " 条");
            }
         }

         return var4;
      } else {
         return var4;
      }
   }

   private int countOnArmor(Player var1, ConflictRules.Group var2, ItemStack var3) {
      if (var1 == null) {
         return 0;
      } else {
         PlayerInventory var4 = var1.getInventory();
         ItemStack[] var5 = new ItemStack[]{var4.getHelmet(), var4.getChestplate(), var4.getLeggings(), var4.getBoots()};
         int var6 = 0;

         for (ItemStack var10 : var5) {
            if (var10 != null && !var10.getType().isAir() && (var3 == null || !var10.equals(var3))) {
               Map var11 = this.plugin.store().read(var10);

               for (String var13 : var2.members) {
                  if (var11.containsKey(var13)) {
                     var6++;
                  }
               }
            }
         }

         return var6;
      }
   }

   private Map<Enchantment, Integer> vanillaEnchants(ItemStack var1) {
      LinkedHashMap var2 = new LinkedHashMap();
      if (var1 != null && !var1.getType().isAir()) {
         ItemMeta var3 = var1.getItemMeta();
         if (var3 == null) {
            return var2;
         } else {
            var2.putAll(var3.getEnchants());
            if (var3 instanceof EnchantmentStorageMeta var4) {
               var2.putAll(var4.getStoredEnchants());
            }

            return var2;
         }
      } else {
         return var2;
      }
   }

   private static String enchantKey(Enchantment var0) {
      try {
         if (var0.getKey() != null) {
            return var0.getKey().getKey();
         }
      } catch (Throwable var2) {
      }

      return null;
   }

   private static String name(String var0) {
      MoreEnchantment var1 = MoreEnchantment.instance();
      CustomEnchant var2 = var1 == null ? null : var1.registry().get(var0);
      return var2 == null ? var0 : var2.display();
   }

   public static String vanillaName(String var0) {
      switch (var0) {
         case "mending":
            return "经验修补";
         case "infinity":
            return "无限";
         case "silk_touch":
            return "精准采集";
         case "efficiency":
            return "效率";
         case "fortune":
            return "时运";
         case "unbreaking":
            return "耐久";
         case "sharpness":
            return "锋利";
         case "smite":
            return "亡灵杀手";
         case "bane_of_arthropods":
            return "节肢杀手";
         case "looting":
            return "抢夺";
         case "fire_aspect":
            return "火焰附加";
         case "knockback":
            return "击退";
         case "power":
            return "力量";
         case "punch":
            return "冲击";
         case "flame":
            return "火矢";
         case "protection":
            return "保护";
         case "thorns":
            return "荆棘";
         case "density":
            return "密度";
         case "breach":
            return "破甲";
         case "wind_burst":
            return "风爆";
         case "riptide":
            return "激流";
         case "loyalty":
            return "忠诚";
         case "impaling":
            return "穿刺";
         case "channeling":
            return "引雷";
         default:
            return var0;
      }
   }

   public List<String> describe() {
      ArrayList var1 = new ArrayList();
      if (!this.enabled) {
         var1.add("§7互斥检查已关闭（conflicts.enabled=false）");
         return var1;
      } else {
         for (Entry var3 : this.customPairs.entrySet()) {
            for (String var5 : (Set<String>)var3.getValue()) {
               if (((String)var3.getKey()).compareTo(var5) < 0) {
                  var1.add("§b" + name((String)var3.getKey()) + " §7↔ §b" + name(var5) + " §8(同类互斥)");
               }
            }
         }

         for (Entry var9 : this.vanillaPairs.entrySet()) {
            StringBuilder var11 = new StringBuilder();

            for (String var6 : (Set<String>)var9.getValue()) {
               if (var11.length() > 0) {
                  var11.append(" / ");
               }

               var11.append(vanillaName(var6));
            }

            var1.add("§b" + name((String)var9.getKey()) + " §7↔ 原版 §e" + var11 + " §8(原版互斥)");
         }

         for (ConflictRules.Group var10 : this.groups) {
            StringBuilder var12 = new StringBuilder();

            for (String var15 : var10.members) {
               if (var12.length() > 0) {
                  var12.append(" / ");
               }

               var12.append(name(var15));
            }

            var1.add("§7上限 §e" + var10.max + " §7条：§b" + var12 + " §8(" + (var10.countSet ? "整套护甲" : "单件") + ")");
         }

         return var1;
      }
   }

   public boolean conflictsWith(String var1, String var2) {
      Set var3 = this.customPairs.get(text(var1));
      return var3 != null && var3.contains(text(var2));
   }

   public boolean conflictsWithVanilla(String var1, String var2) {
      if (var2 == null) {
         return false;
      } else {
         Set var3 = this.vanillaPairs.get(text(var1));
         return var3 != null && var3.contains(text(var2));
      }
   }

   public Set<String> conflictsOf(String var1) {
      return this.customPairs.getOrDefault(text(var1), Collections.emptySet());
   }

   public static Enchantment resolveVanilla(String var0) {
      try {
         Method var1 = Enchantment.class.getMethod("getByKey", NamespacedKey.class);
         Object var2 = var1.invoke(null, NamespacedKey.minecraft(var0));
         if (var2 instanceof Enchantment) {
            return (Enchantment)var2;
         }
      } catch (Throwable var4) {
      }

      try {
         Object var5 = Enchantment.class.getField(var0.toUpperCase(Locale.ROOT)).get(null);
         if (var5 instanceof Enchantment) {
            return (Enchantment)var5;
         }
      } catch (Throwable var3) {
      }

      return null;
   }

   public static final class Group {
      public final String name;
      public final List<String> members;
      public final int max;
      public final boolean countSet;

      Group(String var1, List<String> var2, int var3, boolean var4) {
         this.name = var1;
         this.members = var2;
         this.max = var3;
         this.countSet = var4;
      }
   }
}
