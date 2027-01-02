package net.yunlv.moreenchantment.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import org.bukkit.Material;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Villager.Profession;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;

public final class AcquisitionListener implements Listener {
   private final MoreEnchantment plugin;

   public AcquisitionListener(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void filterVanillaEnchants(EnchantItemEvent event) {
      if (this.plugin.conflicts().enabled()) {
         Map<String, Integer> custom = this.plugin.store().read(event.getItem());
         if (!custom.isEmpty()) {
            try {
               event.getEnchantsToAdd().keySet().removeIf(enchant -> {
                  String key = enchant.getKey() == null ? null : enchant.getKey().getKey();

                  for (String id : custom.keySet()) {
                     if (this.plugin.conflicts().conflictsWithVanilla(id, key)) {
                        return true;
                     }
                  }

                  return false;
               });
            } catch (Throwable var4) {
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onEnchantItem(EnchantItemEvent event) {
      if (this.plugin.flag("sources.enchanting-table.enabled", true)) {
         ItemStack item = event.getItem();
         List<CustomEnchant> pool = new ArrayList<>(this.plugin.registry().forItem(item));
         if (!pool.isEmpty()) {
            double chance = this.plugin.num("sources.enchanting-table.chance", 0.25);
            if (!(ThreadLocalRandom.current().nextDouble() >= chance)) {
               for (int attempt = 0; attempt < 4 && !pool.isEmpty(); attempt++) {
                  CustomEnchant enchant = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
                  int maxLevel = Math.max(1, Math.min(this.plugin.integer("sources.enchanting-table.max-level", 1), enchant.maxLevel()));
                  int level = 1 + ThreadLocalRandom.current().nextInt(maxLevel);
                  ItemStack preview = item.clone();
                  this.plugin.store().setLevel(preview, enchant.id(), level);

                  try {
                     ItemMeta meta = preview.getItemMeta();
                     if (meta != null) {
                        event.getEnchantsToAdd().forEach((en, lv) -> meta.addEnchant(en, lv, true));
                        preview.setItemMeta(meta);
                     }
                  } catch (Throwable var12) {
                  }

                  List<String> problems = this.plugin.conflicts().check(event.getEnchanter(), preview, this.plugin.store().read(preview));
                  if (problems.isEmpty()) {
                     this.plugin.store().apply(item, enchant.id(), level);
                     return;
                  }

                  pool.remove(enchant);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onVillagerTrade(VillagerAcquireTradeEvent event) {
      if (this.plugin.flag("sources.villager-trade.enabled", true)) {
         if (event.getEntity() instanceof Villager villager) {
            if (villager.getProfession() == Profession.LIBRARIAN) {
               double chance = this.plugin.num("sources.villager-trade.chance", 0.2);
               if (!(ThreadLocalRandom.current().nextDouble() >= chance)) {
                  List<CustomEnchant> pool = this.plugin.registry().enabled();
                  if (!pool.isEmpty()) {
                     CustomEnchant enchant = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
                     int bookMax = Math.max(1, Math.min(this.plugin.integer("sources.villager-trade.max-level", 3), enchant.maxLevel()));
                     int level = 1 + ThreadLocalRandom.current().nextInt(bookMax);
                     ItemStack book = this.plugin.store().createBook(enchant.id(), level);
                     if (book != null) {
                        int min = Math.max(1, this.plugin.integer("sources.villager-trade.min-price", 8));
                        int max = Math.max(min, this.plugin.integer("sources.villager-trade.max-price", 32));
                        int price = min + ThreadLocalRandom.current().nextInt(max - min + 1);
                        MerchantRecipe recipe = new MerchantRecipe(book, 4);
                        recipe.addIngredient(new ItemStack(Material.EMERALD, price));
                        event.setRecipe(recipe);
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onLootGenerate(LootGenerateEvent event) {
      if (this.plugin.flag("sources.chest-loot.enabled", true)) {
         double chance = this.plugin.num("sources.chest-loot.chance", 0.1);
         if (!(ThreadLocalRandom.current().nextDouble() >= chance)) {
            List<CustomEnchant> pool = this.plugin.registry().enabled();
            if (!pool.isEmpty()) {
               CustomEnchant enchant = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
               int bookMax = Math.max(1, Math.min(this.plugin.integer("sources.chest-loot.max-level", 3), enchant.maxLevel()));
               int level = 1 + ThreadLocalRandom.current().nextInt(bookMax);
               ItemStack book = this.plugin.store().createBook(enchant.id(), level);
               if (book != null) {
                  List<ItemStack> loot = new ArrayList<>(event.getLoot());
                  loot.add(book);
                  event.setLoot(loot);
               }
            }
         }
      }
   }
}
