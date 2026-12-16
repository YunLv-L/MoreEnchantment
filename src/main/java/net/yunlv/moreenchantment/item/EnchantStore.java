/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.persistence.PersistentDataContainer
 *  org.bukkit.persistence.PersistentDataHolder
 *  org.bukkit.persistence.PersistentDataType
 *  org.bukkit.plugin.Plugin
 */
package net.yunlv.moreenchantment.item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.Roman;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class EnchantStore {
    private static final String SEP = "\n";
    private static final String BOOK_SEPARATOR = ":";
    private final MoreEnchantment plugin;
    private final NamespacedKey enchantKey;
    private final NamespacedKey baseLoreKey;
    private final NamespacedKey bookKey;

    public EnchantStore(MoreEnchantment plugin) {
        this.plugin = plugin;
        this.enchantKey = new NamespacedKey((Plugin)plugin, "enchants");
        this.baseLoreKey = new NamespacedKey((Plugin)plugin, "base_lore");
        this.bookKey = new NamespacedKey((Plugin)plugin, "book");
    }

    public Map<String, Integer> read(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return new LinkedHashMap<String, Integer>();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return new LinkedHashMap<String, Integer>();
        }
        return this.read(meta.getPersistentDataContainer());
    }

    public Map<String, Integer> read(PersistentDataHolder holder) {
        if (holder == null) {
            return new LinkedHashMap<String, Integer>();
        }
        return this.read(holder.getPersistentDataContainer());
    }

    private Map<String, Integer> read(PersistentDataContainer container) {
        LinkedHashMap<String, Integer> result = new LinkedHashMap<String, Integer>();
        String raw = (String)container.get(this.enchantKey, PersistentDataType.STRING);
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        for (String part : raw.split(",")) {
            String[] pair = part.split(BOOK_SEPARATOR);
            if (pair.length != 2) continue;
            try {
                int level = Integer.parseInt(pair[1].trim());
                if (level <= 0) continue;
                result.put(pair[0].trim().toLowerCase(Locale.ROOT), level);
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
        return result;
    }

    public void write(PersistentDataHolder holder, Map<String, Integer> data) {
        PersistentDataContainer container = holder.getPersistentDataContainer();
        if (data.isEmpty()) {
            container.remove(this.enchantKey);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            if (entry.getValue() <= 0) continue;
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(entry.getKey()).append(BOOK_SEPARATOR).append(entry.getValue());
        }
        container.set(this.enchantKey, PersistentDataType.STRING, (Object)sb.toString());
    }

    public int level(ItemStack item, String id) {
        return this.read(item).getOrDefault(id, 0);
    }

    public boolean apply(ItemStack item, String id, int level) {
        CustomEnchant enchant = this.plugin.registry().get(id);
        if (enchant == null || item == null) {
            return false;
        }
        if (!enchant.target().accepts(item)) {
            return false;
        }
        Map<String, Integer> data = this.read(item);
        int current = data.getOrDefault(enchant.id(), 0);
        int capped = Math.min(level, enchant.maxLevel());
        if (current >= enchant.maxLevel() || capped <= current) {
            return false;
        }
        data.put(enchant.id(), capped);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        this.write((PersistentDataHolder)meta, data);
        item.setItemMeta(meta);
        this.refreshLore(item);
        return true;
    }

    public Map<String, Integer> armourLevels(ItemStack[] armour) {
        LinkedHashMap<String, Integer> result = new LinkedHashMap<String, Integer>();
        if (armour == null) {
            return result;
        }
        for (ItemStack piece : armour) {
            if (piece == null) continue;
            for (Map.Entry<String, Integer> entry : this.read(piece).entrySet()) {
                result.merge(entry.getKey(), entry.getValue(), Math::max);
            }
        }
        return result;
    }

    private String prefix() {
        return ChatColor.translateAlternateColorCodes((char)'&', (String)this.plugin.getConfig().getString("settings.lore-prefix", "&7\u2726 "));
    }

    private String plainPrefix() {
        return ChatColor.stripColor((String)this.prefix());
    }

    public void refreshLore(ItemStack item) {
        List<String> base;
        if (item == null || item.getType() == Material.AIR) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String stored = (String)container.get(this.baseLoreKey, PersistentDataType.STRING);
        if (stored != null) {
            base = this.decode(stored);
        } else {
            base = new ArrayList<String>(meta.hasLore() && meta.getLore() != null ? meta.getLore() : List.of());
            base.removeIf(this::isCustomLine);
            container.set(this.baseLoreKey, PersistentDataType.STRING, (Object)this.encode(base));
        }
        Map<String, Integer> data = this.read(meta.getPersistentDataContainer());
        ArrayList<String> lore = new ArrayList<String>(base);
        if (!data.isEmpty() && !lore.isEmpty()) {
            lore.add("");
        }
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
            String name = enchant != null ? enchant.display() : entry.getKey();
            lore.add(this.prefix() + "\u00a7b" + name + " " + Roman.of(entry.getValue()));
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private boolean isCustomLine(String line) {
        if (line == null || line.isEmpty()) {
            return false;
        }
        String plain = ChatColor.stripColor((String)line);
        return plain.startsWith(this.plainPrefix());
    }

    private String encode(List<String> lines) {
        return String.join((CharSequence)SEP, lines);
    }

    private List<String> decode(String raw) {
        ArrayList<String> lines = new ArrayList<String>();
        if (raw.isEmpty()) {
            return lines;
        }
        for (String line : raw.split(SEP, -1)) {
            lines.add(line);
        }
        return lines;
    }

    public ItemStack createBook(String id, int level) {
        CustomEnchant enchant = this.plugin.registry().get(id);
        if (enchant == null) {
            return null;
        }
        int capped = Math.max(1, Math.min(level, enchant.maxLevel()));
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();
        if (meta == null) {
            return null;
        }
        meta.setDisplayName("\u00a7d\u9644\u9b54\u4e66 \u00a77\u00b7 \u00a7b" + enchant.display() + " " + Roman.of(capped));
        ArrayList<Object> lore = new ArrayList<Object>();
        lore.add("\u00a78\u9002\u7528: \u00a77" + enchant.target().displayName());
        for (String line : EnchantStore.wrap(enchant.describe(capped), 30)) {
            lore.add("\u00a77" + line);
        }
        lore.add("");
        lore.add("\u00a78\u00a7o\u94c1\u7827: \u4e66\u653e\u7b2c\u4e8c\u683c\uff0c\u7269\u54c1\u653e\u7b2c\u4e00\u683c");
        lore.add("\u00a78\u00a7o\u6216\u6f5c\u884c\u53f3\u952e\uff0c\u5e94\u7528\u5230\u4e3b\u624b\u7269\u54c1");
        lore.add("\u00a78\u00a7oMoreEnchantment v" + this.plugin.getDescription().getVersion());
        meta.setLore(lore);
        meta.getPersistentDataContainer().set(this.bookKey, PersistentDataType.STRING, (Object)(enchant.id() + BOOK_SEPARATOR + capped));
        book.setItemMeta(meta);
        return book;
    }

    public BookRef readBook(ItemStack item) {
        if (item == null || item.getType() != Material.ENCHANTED_BOOK || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        String raw = (String)meta.getPersistentDataContainer().get(this.bookKey, PersistentDataType.STRING);
        if (raw == null) {
            return null;
        }
        String[] parts = raw.split(BOOK_SEPARATOR);
        if (parts.length != 2) {
            return null;
        }
        try {
            return new BookRef(parts[0], Integer.parseInt(parts[1]));
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private static List<String> wrap(String text, int width) {
        ArrayList<String> lines = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        for (char c : text.toCharArray()) {
            current.append(c);
            if (current.length() < width) continue;
            lines.add(current.toString());
            current.setLength(0);
        }
        if (current.length() > 0) {
            lines.add(current.toString());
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

