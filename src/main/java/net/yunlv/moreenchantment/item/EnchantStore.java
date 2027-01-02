package net.yunlv.moreenchantment.item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.Budget;
import net.yunlv.moreenchantment.util.Roman;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;

public final class EnchantStore {
   private static final String SEP = "\n";
   private static final String BOOK_SEPARATOR = ":";
   private static final String FORMAT_PREFIX = "v2|";
   private final MoreEnchantment plugin;
   private final NamespacedKey enchantKey;
   private final NamespacedKey baseLoreKey;
   private final NamespacedKey bookKey;

   public EnchantStore(MoreEnchantment plugin) {
      this.plugin = plugin;
      this.enchantKey = new NamespacedKey(plugin, "enchants");
      this.baseLoreKey = new NamespacedKey(plugin, "base_lore");
      this.bookKey = new NamespacedKey(plugin, "book");
   }

   public Map<String, Integer> read(ItemStack item) {
      if (item != null && item.getType() != Material.AIR && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         return (Map<String, Integer>)(meta == null ? new LinkedHashMap<>() : this.read(meta.getPersistentDataContainer()));
      } else {
         return new LinkedHashMap<>();
      }
   }

   public Map<String, Integer> read(PersistentDataHolder holder) {
      return (Map<String, Integer>)(holder == null ? new LinkedHashMap<>() : this.read(holder.getPersistentDataContainer()));
   }

   private Map<String, Integer> read(PersistentDataContainer container) {
      Map<String, Integer> result = new LinkedHashMap<>();
      String raw = (String)container.get(this.enchantKey, PersistentDataType.STRING);
      if (raw != null && raw.startsWith(FORMAT_PREFIX)) {
         raw = raw.substring(FORMAT_PREFIX.length());
      }

      if (raw != null && !raw.isEmpty()) {
         for (String part : raw.split(",")) {
            String[] pair = part.split(":");
            if (pair.length >= 2) {
               try {
                  int level = Integer.parseInt(pair[1].trim());
                  if (level > 0) {
                     result.put(pair[0].trim().toLowerCase(Locale.ROOT), level);
                  }
               } catch (NumberFormatException var10) {
               }
            }
         }

         return result;
      } else {
         return result;
      }
   }

   public void write(PersistentDataHolder holder, Map<String, Integer> data) {
      PersistentDataContainer container = holder.getPersistentDataContainer();
      if (data.isEmpty()) {
         container.remove(this.enchantKey);
      } else {
         StringBuilder sb = new StringBuilder(FORMAT_PREFIX);

         for (Entry<String, Integer> entry : data.entrySet()) {
            if (entry.getValue() > 0) {
               if (sb.length() > FORMAT_PREFIX.length()) {
                  sb.append(',');
               }

               sb.append(entry.getKey()).append(":").append(entry.getValue());
            }
         }

         container.set(this.enchantKey, PersistentDataType.STRING, sb.toString());
      }
   }

   public int level(ItemStack item, String id) {
      return this.read(item).getOrDefault(id, 0);
   }

   public boolean setLevel(ItemStack item, String id, int level) {
      CustomEnchant enchant = this.plugin.registry().get(id);
      if (enchant != null && item != null) {
         if (level > 0 && !enchant.target().accepts(item)) {
            return false;
         } else {
            Map<String, Integer> data = this.read(item);
            int capped = Math.min(level, enchant.maxLevel());
            if (capped <= 0) {
               data.remove(enchant.id());
            } else {
               data.put(enchant.id(), capped);
            }

            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
               return false;
            } else {
               this.write(meta, data);
               item.setItemMeta(meta);
               this.refreshLore(item);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public boolean apply(ItemStack item, String id, int level) {
      CustomEnchant enchant = this.plugin.registry().get(id);
      if (enchant != null && item != null) {
         int current = this.level(item, enchant.id());
         int capped = Math.min(level, enchant.maxLevel());
         return capped <= current ? false : this.setLevel(item, enchant.id(), capped);
      } else {
         return false;
      }
   }

   public void clear(ItemStack item) {
      if (item != null && item.getType() != Material.AIR) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            container.remove(this.enchantKey);
            String stored = (String)container.get(this.baseLoreKey, PersistentDataType.STRING);
            container.remove(this.baseLoreKey);
            if (stored != null) {
               meta.setLore(this.decode(stored));
            }

            item.setItemMeta(meta);
         }
      }
   }

   public Map<String, Integer> armourLevels(ItemStack[] armour) {
      Map<String, Integer> result = new LinkedHashMap<>();
      if (armour == null) {
         return result;
      } else {
         for (ItemStack piece : armour) {
            if (piece != null) {
               for (Entry<String, Integer> entry : this.read(piece).entrySet()) {
                  result.merge(entry.getKey(), entry.getValue(), Math::max);
               }
            }
         }

         return result;
      }
   }

   private String prefix() {
      return ChatColor.translateAlternateColorCodes('&', this.plugin.getConfig().getString("settings.lore-prefix", "&7✦ "));
   }

   private String plainPrefix() {
      return ChatColor.stripColor(this.prefix());
   }

   public void refreshLore(ItemStack item) {
      if (item != null && item.getType() != Material.AIR) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            String stored = (String)container.get(this.baseLoreKey, PersistentDataType.STRING);
            List<String> base;
            if (stored != null) {
               base = this.decode(stored);
            } else {
               base = new ArrayList<>(meta.hasLore() && meta.getLore() != null ? meta.getLore() : List.of());
               base.removeIf(this::isCustomLine);
               container.set(this.baseLoreKey, PersistentDataType.STRING, this.encode(base));
            }

            String legacy = (String)container.get(this.enchantKey, PersistentDataType.STRING);
            Map<String, Integer> data = this.read(meta.getPersistentDataContainer());
            if (legacy != null && !legacy.startsWith(FORMAT_PREFIX)) {
               this.write(meta, data);
            }

            List<String> lore = new ArrayList<>(base);
            if (!data.isEmpty() && !lore.isEmpty()) {
               lore.add("");
            }

            boolean showDescription = this.plugin.flag("settings.lore-description", true);
            String descriptionFormat = ChatColor.translateAlternateColorCodes(
               '&', this.plugin.getConfig().getString("settings.lore-description-format", "&8  └ &7%description%")
            );

            for (Entry<String, Integer> entry : data.entrySet()) {
               CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
               String name = enchant != null ? enchant.display() : entry.getKey();
               lore.add(this.prefix() + "§b" + name + " " + Roman.of(entry.getValue()));
               if (showDescription && enchant != null) {
                  lore.add(descriptionFormat.replace("%description%", enchant.describe(entry.getValue())));
               }
            }

            if (!data.isEmpty() && Budget.enabled(this.plugin) && this.plugin.flag("settings.lore-points", true)) {
               lore.add("§8点数 §7" + Budget.used(this.plugin, data) + " / " + Budget.max(this.plugin));
            }

            meta.setLore(lore);
            item.setItemMeta(meta);
         }
      }
   }

   private boolean isCustomLine(String line) {
      if (line != null && !line.isEmpty()) {
         String plain = ChatColor.stripColor(line);
         return plain.startsWith(this.plainPrefix()) || plain.trim().startsWith("└");
      } else {
         return false;
      }
   }

   private String encode(List<String> lines) {
      return String.join("\n", lines);
   }

   private List<String> decode(String raw) {
      List<String> lines = new ArrayList<>();
      if (raw.isEmpty()) {
         return lines;
      } else {
         for (String line : raw.split("\n", -1)) {
            lines.add(line);
         }

         return lines;
      }
   }

   public ItemStack createBook(String id, int level) {
      CustomEnchant enchant = this.plugin.registry().get(id);
      if (enchant == null) {
         return null;
      } else {
         int capped = Math.max(1, Math.min(level, enchant.maxLevel()));
         ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
         ItemMeta meta = book.getItemMeta();
         if (meta == null) {
            return null;
         } else {
            meta.setDisplayName("§d附魔书 §7· §b" + enchant.display() + " " + Roman.of(capped));
            List<String> lore = new ArrayList<>();
            lore.add("§8适用: §7" + enchant.target().displayName() + "  §8稀有度: §7T" + enchant.tier());

            for (String line : wrap(enchant.describe(capped), 30)) {
               lore.add("§7" + line);
            }

            lore.add("");
            lore.add("§8§o铁砧: 书和物品放入两格即可");
            lore.add("§8§o或潜行右键，应用到主手物品");
            lore.add("§8§oMoreEnchantment v" + this.plugin.getDescription().getVersion());
            meta.setLore(lore);
            meta.getPersistentDataContainer().set(this.bookKey, PersistentDataType.STRING, enchant.id() + ":" + capped);
            book.setItemMeta(meta);
            return book;
         }
      }
   }

   public EnchantStore.BookRef readBook(ItemStack item) {
      if (item != null && item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return null;
         } else {
            String raw = (String)meta.getPersistentDataContainer().get(this.bookKey, PersistentDataType.STRING);
            if (raw == null) {
               return null;
            } else {
               String[] parts = raw.split(":");
               if (parts.length != 2) {
                  return null;
               } else {
                  try {
                     return new EnchantStore.BookRef(parts[0], Integer.parseInt(parts[1]));
                  } catch (NumberFormatException var6) {
                     return null;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   private static List<String> wrap(String text, int width) {
      List<String> lines = new ArrayList<>();
      String rest = text == null ? "" : text.trim();

      while (rest.length() > width) {
         int cut = width;
         int open = 0;
         int lastOpen = -1;

         for (int i = 0; i < cut; i++) {
            char c = rest.charAt(i);
            if (c == '\uff08' || c == '(') {
               open++;
               lastOpen = i;
            } else if (c == '\uff09' || c == ')') {
               open--;
            }
         }

         if (open > 0 && lastOpen > 0) {
            cut = lastOpen;
         }

         int punct = -1;

         for (int i = cut - 1; i > width / 3; i--) {
            char c = rest.charAt(i);
            if (c == '\uff0c' || c == '\u3002' || c == '\uff1b' || c == '\u3001' || c == '\uff1a' || c == ' ') {
               punct = i + 1;
               break;
            }
         }

         if (punct > 0) {
            cut = punct;
         }

         String line = rest.substring(0, cut).trim();
         if (!line.isEmpty()) {
            lines.add(line);
         }

         rest = rest.substring(cut).trim();
      }

      if (!rest.isEmpty()) {
         lines.add(rest);
      }

      return lines;
   }

   public static final class BookRef {
      public final String id;
      public final int level;

      public BookRef(String id, int level) {
         this.id = id;
         this.level = level;
      }
   }
}
