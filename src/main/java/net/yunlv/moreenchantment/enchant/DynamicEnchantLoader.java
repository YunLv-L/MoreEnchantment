package net.yunlv.moreenchantment.enchant;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * 从 plugins/MoreEnchantment/enchants/*.yml 加载配置化附魔。
 * 文件夹不存在或为空时自动写两份示例，方便直接改。
 */
public final class DynamicEnchantLoader {
   private final MoreEnchantment plugin;
   private final File folder;

   public DynamicEnchantLoader(MoreEnchantment plugin) {
      this.plugin = plugin;
      this.folder = new File(plugin.getDataFolder(), "enchants");
   }

   public File folder() {
      return this.folder;
   }

   public int reload(EnchantRegistry registry) {
      this.ensureFolder();
      File[] files = this.folder.listFiles((dir, name) -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".yml"));
      if (files == null) {
         return 0;
      }

      int loaded = 0;

      for (File file : files) {
         try {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            String fallback = file.getName().substring(0, file.getName().length() - 4);
            DynamicSpec spec = DynamicSpec.parse(fallback, yaml);
            if (spec.id.isEmpty() || spec.target == null) {
               continue;
            }

            if (registry.get(spec.id) != null) {
               this.plugin.getLogger().warning("附魔 id 冲突，跳过 " + file.getName() + "（" + spec.id + "）");
               continue;
            }

            registry.register(new DynamicEnchant(this.plugin, spec));
            loaded++;
         } catch (Throwable var9) {
            this.plugin.getLogger().warning("读取 " + file.getName() + " 失败：" + var9.getMessage());
         }
      }

      return loaded;
   }

   private void ensureFolder() {
      if (!this.folder.exists() && !this.folder.mkdirs()) {
         this.plugin.getLogger().warning("无法创建 enchants 文件夹：" + this.folder.getAbsolutePath());
         return;
      }

      File[] files = this.folder.listFiles();
      if (files != null && files.length > 0) {
         return;
      }

      this.write("flamebrand.yml", EXAMPLE_FLAME);
      this.write("bulwark.yml", EXAMPLE_BULWARK);
   }

   private void write(String name, String content) {
      try {
         Files.write(new File(this.folder, name).toPath(), content.getBytes(StandardCharsets.UTF_8));
      } catch (Throwable var4) {
         this.plugin.getLogger().warning("写入示例 " + name + " 失败：" + var4.getMessage());
      }
   }

   private static final String EXAMPLE_FLAME = "# 配置化附魔示例 1：武器，命中点燃并追加伤害\n"
      + "# 改完执行 /moreenchant reload 生效，无需重编译\n"
      + "id: flamebrand\n"
      + "display: \"&c烈焰烙印\"\n"
      + "target: WEAPON\n"
      + "max-level: 5\n"
      + "tier: 3\n"
      + "enabled: true\n"
      + "description: \"命中时灼烧目标\"\n"
      + "actions:\n"
      + "  ignite:\n"
      + "    seconds-per-level: 2\n"
      + "  damage:\n"
      + "    bonus-per-level: 1.5\n";

   private static final String EXAMPLE_BULWARK = "# 配置化附魔示例 2：护甲，减伤并概率免耐久\n"
      + "id: bulwark\n"
      + "display: \"&9磐石护壁\"\n"
      + "target: ARMOR\n"
      + "max-level: 5\n"
      + "tier: 3\n"
      + "enabled: true\n"
      + "description: \"受击时硬化护甲\"\n"
      + "actions:\n"
      + "  reduce:\n"
      + "    percent-per-level: 0.02\n"
      + "  durability:\n"
      + "    chance-per-level: 0.06\n";
}
