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

   public ConflictRules(MoreEnchantment plugin) {
      this.plugin = plugin;
      this.reload();
   }

   public void reload() {
      this.customPairs.clear();
      this.vanillaPairs.clear();
      this.groups.clear();
      this.enabled = this.plugin.getConfig().getBoolean("conflicts.enabled", true);
      boolean useDefaults = this.plugin.getConfig().getBoolean("conflicts.use-defaults", true);
      if (this.enabled) {
         if (useDefaults) {
            this.loadDefaults();
         }

         for (String pair : this.plugin.getConfig().getStringList("conflicts.remove")) {
            String[] parts = pair.split("[:=]");
            if (parts.length == 2) {
               this.removePair(text(parts[0]), text(parts[1]));
            }
         }

         ConfigurationSection custom = this.plugin.getConfig().getConfigurationSection("conflicts.custom");
         if (custom != null) {
            for (String key : custom.getKeys(false)) {
               for (String other : custom.getStringList(key)) {
                  this.addPair(text(key), text(other));
               }
            }
         }

         ConfigurationSection vanilla = this.plugin.getConfig().getConfigurationSection("conflicts.vanilla");
         if (vanilla != null) {
            for (String key : vanilla.getKeys(false)) {
               Set<String> keys = this.vanillaPairs.computeIfAbsent(text(key), k -> new LinkedHashSet<>());

               for (String v : vanilla.getStringList(key)) {
                  keys.add(text(v));
               }
            }
         }

         ConfigurationSection groupSection = this.plugin.getConfig().getConfigurationSection("conflicts.groups");
         if (groupSection != null) {
            for (String name : groupSection.getKeys(false)) {
               ConfigurationSection section = groupSection.getConfigurationSection(name);
               if (section != null) {
                  List<String> members = new ArrayList<>();

                  for (String m : section.getStringList("members")) {
                     members.add(text(m));
                  }

                  int max = section.getInt("max", 1);
                  boolean set = "SET".equalsIgnoreCase(section.getString("scope", "ITEM"));
                  if (!members.isEmpty() && max > 0) {
                     this.groups.add(new ConflictRules.Group(name, members, max, set));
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

   private void addPair(String a, String b) {
      if (!a.equals(b)) {
         this.customPairs.computeIfAbsent(a, k -> new LinkedHashSet<>()).add(b);
         this.customPairs.computeIfAbsent(b, k -> new LinkedHashSet<>()).add(a);
      }
   }

   private void removePair(String a, String b) {
      Set<String> set = this.customPairs.get(a);
      if (set != null) {
         set.remove(b);
         if (set.isEmpty()) {
            this.customPairs.remove(a);
         }
      }

      Set<String> back = this.customPairs.get(b);
      if (back != null) {
         back.remove(a);
         if (back.isEmpty()) {
            this.customPairs.remove(b);
         }
      }
   }

   private void addVanilla(String customId, String... vanillaKeys) {
      Set<String> set = this.vanillaPairs.computeIfAbsent(customId, k -> new LinkedHashSet<>());
      set.addAll(Arrays.asList(vanillaKeys));
   }

   private static String text(String raw) {
      return raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
   }

   public boolean enabled() {
      return this.enabled;
   }

   public List<String> check(Player player, ItemStack item, Map<String, Integer> enchants) {
      List<String> problems = new ArrayList<>();
      if (this.enabled && enchants != null && !enchants.isEmpty()) {
         for (Entry<String, Set<String>> entry : this.customPairs.entrySet()) {
            String a = entry.getKey();
            if (enchants.containsKey(a)) {
               for (String b : entry.getValue()) {
                  if (a.compareTo(b) <= 0 && enchants.containsKey(b)) {
                     problems.add(name(a) + " 与 " + name(b) + " 互斥，不能同时附在同一件物品上");
                  }
               }
            }
         }

         Map<Enchantment, Integer> vanilla = this.vanillaEnchants(item);
         if (!vanilla.isEmpty()) {
            for (String id : enchants.keySet()) {
               Set<String> forbidden = this.vanillaPairs.get(id);
               if (forbidden != null && !forbidden.isEmpty()) {
                  for (Enchantment enchant : vanilla.keySet()) {
                     String key = enchantKey(enchant);
                     if (key != null && forbidden.contains(key)) {
                        problems.add(name(id) + " 与原版「" + vanillaName(key) + "」互斥");
                     }
                  }
               }
            }
         }

         for (ConflictRules.Group group : this.groups) {
            int count = 0;

            for (String member : group.members) {
               if (enchants.containsKey(member)) {
                  count++;
               }
            }

            if (group.countSet && player != null) {
               count += this.countOnArmor(player, group, item);
            }

            if (count > group.max) {
               StringBuilder sb = new StringBuilder();

               for (String memberx : group.members) {
                  if (sb.length() > 0) {
                     sb.append(" / ");
                  }

                  sb.append(name(memberx));
               }

               problems.add("「" + sb + "」这类最多同时存在 " + group.max + " 条，当前 " + count + " 条");
            }
         }

         return problems;
      } else {
         return problems;
      }
   }

   private int countOnArmor(Player player, ConflictRules.Group group, ItemStack target) {
      if (player == null) {
         return 0;
      } else {
         PlayerInventory inventory = player.getInventory();
         ItemStack[] armor = new ItemStack[]{inventory.getHelmet(), inventory.getChestplate(), inventory.getLeggings(), inventory.getBoots()};
         int count = 0;

         for (ItemStack piece : armor) {
            if (piece != null && !piece.getType().isAir() && (target == null || !piece.equals(target))) {
               Map<String, Integer> data = this.plugin.store().read(piece);

               for (String member : group.members) {
                  if (data.containsKey(member)) {
                     count++;
                  }
               }
            }
         }

         return count;
      }
   }

   private Map<Enchantment, Integer> vanillaEnchants(ItemStack item) {
      Map<Enchantment, Integer> out = new LinkedHashMap<>();
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return out;
         } else {
            out.putAll(meta.getEnchants());
            if (meta instanceof EnchantmentStorageMeta storage) {
               out.putAll(storage.getStoredEnchants());
            }

            return out;
         }
      } else {
         return out;
      }
   }

   private static String enchantKey(Enchantment enchant) {
      try {
         if (enchant.getKey() != null) {
            return enchant.getKey().getKey();
         }
      } catch (Throwable var2) {
      }

      return null;
   }

   private static String name(String id) {
      MoreEnchantment plugin = MoreEnchantment.instance();
      CustomEnchant enchant = plugin == null ? null : plugin.registry().get(id);
      return enchant == null ? id : enchant.display();
   }

   public static String vanillaName(String key) {
      switch (key) {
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
            return key;
      }
   }

   public List<String> describe() {
      List<String> lines = new ArrayList<>();
      if (!this.enabled) {
         lines.add("§7互斥检查已关闭（conflicts.enabled=false）");
         return lines;
      } else {
         for (Entry<String, Set<String>> entry : this.customPairs.entrySet()) {
            for (String other : entry.getValue()) {
               if (entry.getKey().compareTo(other) < 0) {
                  lines.add("§b" + name(entry.getKey()) + " §7↔ §b" + name(other) + " §8(同类互斥)");
               }
            }
         }

         for (Entry<String, Set<String>> entry : this.vanillaPairs.entrySet()) {
            StringBuilder sb = new StringBuilder();

            for (String v : entry.getValue()) {
               if (sb.length() > 0) {
                  sb.append(" / ");
               }

               sb.append(vanillaName(v));
            }

            lines.add("§b" + name(entry.getKey()) + " §7↔ 原版 §e" + sb + " §8(原版互斥)");
         }

         for (ConflictRules.Group group : this.groups) {
            StringBuilder sb = new StringBuilder();

            for (String member : group.members) {
               if (sb.length() > 0) {
                  sb.append(" / ");
               }

               sb.append(name(member));
            }

            lines.add("§7上限 §e" + group.max + " §7条：§b" + sb + " §8(" + (group.countSet ? "整套护甲" : "单件") + ")");
         }

         return lines;
      }
   }

   public boolean conflictsWith(String a, String b) {
      Set<String> set = this.customPairs.get(text(a));
      return set != null && set.contains(text(b));
   }

   public boolean conflictsWithVanilla(String customId, String vanillaKey) {
      if (vanillaKey == null) {
         return false;
      } else {
         Set<String> set = this.vanillaPairs.get(text(customId));
         return set != null && set.contains(text(vanillaKey));
      }
   }

   public Set<String> conflictsOf(String id) {
      return this.customPairs.getOrDefault(text(id), Collections.emptySet());
   }

   public static Enchantment resolveVanilla(String key) {
      try {
         Method method = Enchantment.class.getMethod("getByKey", NamespacedKey.class);
         Object value = method.invoke(null, NamespacedKey.minecraft(key));
         if (value instanceof Enchantment) {
            return (Enchantment)value;
         }
      } catch (Throwable var4) {
      }

      try {
         Object value = Enchantment.class.getField(key.toUpperCase(Locale.ROOT)).get(null);
         if (value instanceof Enchantment) {
            return (Enchantment)value;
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

      Group(String name, List<String> members, int max, boolean countSet) {
         this.name = name;
         this.members = members;
         this.max = max;
         this.countSet = countSet;
      }
   }
}
