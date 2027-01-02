package net.yunlv.moreenchantment.enchant;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.configuration.ConfigurationSection;

/**
 * 1.5 配置化附魔的定义：一个 yml 描述一条附魔，效果由 actions 里的动作拼出来。
 */
public final class DynamicSpec {
   public final String id;
   public final String display;
   public final String description;
   public final EnchantTarget target;
   public final int maxLevel;
   public final int tier;
   public final boolean enabled;
   private final Map<String, Map<String, Double>> numbers = new LinkedHashMap<>();
   private final Map<String, Map<String, String>> texts = new LinkedHashMap<>();

   private DynamicSpec(String id, String display, String description, EnchantTarget target, int maxLevel, int tier, boolean enabled) {
      this.id = id;
      this.display = display;
      this.description = description == null ? "" : description;
      this.target = target;
      this.maxLevel = maxLevel;
      this.tier = tier;
      this.enabled = enabled;
   }

   public static DynamicSpec parse(String fallbackId, ConfigurationSection section) {
      String rawId = section.getString("id", fallbackId);
      String id = rawId == null ? fallbackId : rawId.trim().toLowerCase(java.util.Locale.ROOT);
      String display = section.getString("display", id);
      String description = section.getString("description", "");
      EnchantTarget target = EnchantTarget.WEAPON;
      String rawTarget = section.getString("target", "WEAPON");

      try {
         target = EnchantTarget.valueOf(rawTarget.trim().toUpperCase(java.util.Locale.ROOT));
      } catch (IllegalArgumentException var12) {
         target = EnchantTarget.WEAPON;
      }

      int maxLevel = Math.max(1, Math.min(10, section.getInt("max-level", 5)));
      int tier = Math.max(1, Math.min(5, section.getInt("tier", 3)));
      boolean enabled = section.getBoolean("enabled", true);
      DynamicSpec spec = new DynamicSpec(id, display, description, target, maxLevel, tier, enabled);
      ConfigurationSection actions = section.getConfigurationSection("actions");
      if (actions != null) {
         for (String action : actions.getKeys(false)) {
            ConfigurationSection params = actions.getConfigurationSection(action);
            if (params == null) {
               continue;
            }

            Map<String, Double> nums = new LinkedHashMap<>();
            Map<String, String> strs = new LinkedHashMap<>();

            for (String key : params.getKeys(false)) {
               String raw = params.getString(key);
               if (raw == null) {
                  continue;
               }

               try {
                  nums.put(key, Double.parseDouble(raw.trim()));
               } catch (NumberFormatException var11) {
                  strs.put(key, raw);
               }
            }

            spec.numbers.put(action.toLowerCase(java.util.Locale.ROOT), nums);
            spec.texts.put(action.toLowerCase(java.util.Locale.ROOT), strs);
         }
      }

      return spec;
   }

   public boolean has(String action) {
      return this.numbers.containsKey(action) || this.texts.containsKey(action);
   }

   public Set<String> actions() {
      return this.numbers.keySet();
   }

   public double num(String action, String key, double def) {
      Map<String, Double> map = this.numbers.get(action);
      Double value = map == null ? null : map.get(key);
      return value == null ? def : value;
   }

   public String text(String action, String key, String def) {
      Map<String, String> map = this.texts.get(action);
      String value = map == null ? null : map.get(key);
      return value == null ? def : value;
   }
}
