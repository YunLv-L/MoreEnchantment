package net.yunlv.moreenchantment.element;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * 1.5 元素套装：同系附魔凑够 N 条触发增益。
 * 成员、阈值、增益全部写在 config.yml 的 elements.sets 下。
 */
public final class Elements {
   private final MoreEnchantment plugin;
   private final Map<String, ElementSet> sets = new LinkedHashMap<>();

   public Elements(MoreEnchantment plugin) {
      this.plugin = plugin;
      this.reload();
   }

   public boolean enabled() {
      return this.plugin.flag("elements.enabled", true);
   }

   public void reload() {
      this.sets.clear();
      ConfigurationSection root = this.plugin.getConfig().getConfigurationSection("elements.sets");
      if (root == null) {
         return;
      }

      for (String key : root.getKeys(false)) {
         ConfigurationSection section = root.getConfigurationSection(key);
         if (section == null) {
            continue;
         }

         Set<String> members = new LinkedHashSet<>();

         for (String member : section.getStringList("members")) {
            if (member != null && !member.trim().isEmpty()) {
               members.add(member.trim().toLowerCase(Locale.ROOT));
            }
         }

         if (members.size() < 2) {
            continue;
         }

         ElementSet set = new ElementSet(
            key.toLowerCase(Locale.ROOT),
            section.getString("display", key),
            members,
            Math.max(2, section.getInt("threshold", 3)),
            section.getDouble("damage-multiplier", 0.0),
            section.getDouble("damage-reduction", 0.0)
         );
         this.sets.put(set.key, set);
      }
   }

   public List<ElementSet> activeSets(Player player) {
      List<ElementSet> active = new ArrayList<>();
      if (!this.enabled() || player == null) {
         return active;
      }

      Set<String> equipped = this.equippedIds(player);

      for (ElementSet set : this.sets.values()) {
         int count = 0;

         for (String member : set.members) {
            if (equipped.contains(member)) {
               count++;
            }
         }

         if (count >= set.threshold) {
            active.add(set);
         }
      }

      return active;
   }

   public double damageMultiplier(Player player) {
      double total = 0.0;

      for (ElementSet set : this.activeSets(player)) {
         total += set.damageMultiplier;
      }

      return Math.min(1.0, total);
   }

   public double damageReduction(Player player) {
      double total = 0.0;

      for (ElementSet set : this.activeSets(player)) {
         total += set.damageReduction;
      }

      return Math.min(0.6, total);
   }

   private Set<String> equippedIds(Player player) {
      Set<String> ids = new LinkedHashSet<>();
      this.collect(ids, player.getInventory().getItemInMainHand());
      this.collect(ids, player.getInventory().getItemInOffHand());

      for (ItemStack piece : player.getInventory().getArmorContents()) {
         this.collect(ids, piece);
      }

      return ids;
   }

   private void collect(Set<String> ids, ItemStack item) {
      if (item == null) {
         return;
      }

      ids.addAll(this.plugin.store().read(item).keySet());
   }

   public static final class ElementSet {
      public final String key;
      public final String display;
      public final Set<String> members;
      public final int threshold;
      public final double damageMultiplier;
      public final double damageReduction;

      ElementSet(String key, String display, Set<String> members, int threshold, double damageMultiplier, double damageReduction) {
         this.key = key;
         this.display = display;
         this.members = members;
         this.threshold = threshold;
         this.damageMultiplier = damageMultiplier;
         this.damageReduction = damageReduction;
      }
   }
}
