package net.yunlv.moreenchantment.listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.item.EnchantStore;
import net.yunlv.moreenchantment.util.Budget;
import net.yunlv.moreenchantment.util.Roman;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class ApplyListener implements Listener {
   private static final int ANVIL_FIRST_SLOT = 0;
   private static final int ANVIL_SECOND_SLOT = 1;
   private static final int ANVIL_RESULT_SLOT = 2;
   private static final int GRINDSTONE_RESULT_SLOT = 2;
   private final MoreEnchantment plugin;
   private final Map<UUID, Long> noticeCooldown = new HashMap<>();

   public ApplyListener(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPrepareAnvil(PrepareAnvilEvent event) {
      AnvilInventory inventory = event.getInventory();
      ItemStack first = inventory.getItem(0);
      ItemStack second = inventory.getItem(1);
      if (!isEmpty(first) && !isEmpty(second)) {
         EnchantStore.BookRef bookFirst = this.plugin.store().readBook(first);
         EnchantStore.BookRef bookSecond = this.plugin.store().readBook(second);
         if (bookFirst == null && bookSecond == null) {
            if (!this.plugin.store().read(first).isEmpty() || !this.plugin.store().read(second).isEmpty()) {
               Player viewer = event.getView().getPlayer() instanceof Player p ? p : null;
               ItemStack merged = this.mergeItems(viewer, first, second, event.getResult());
               event.setResult(merged);
               if (isEmpty(merged) && viewer != null) {
                  this.notifyConflict(viewer, first, second);
               }
            }
         } else {
            Player viewer = event.getView().getPlayer() instanceof Player p ? p : null;
            ItemStack computed = this.computeResult(viewer, first, second, event.getResult());
            event.setResult(computed);
            if (isEmpty(computed) && viewer != null) {
               this.notifyConflict(viewer, first, second);
            }
         }
      }
   }

   private ItemStack computeResult(Player player, ItemStack first, ItemStack second, ItemStack vanilla) {
      EnchantStore.BookRef bookFirst = this.plugin.store().readBook(first);
      EnchantStore.BookRef bookSecond = this.plugin.store().readBook(second);
      if (bookFirst == null && bookSecond == null) {
         return this.mergeItems(player, first, second, vanilla);
      } else if (bookFirst != null && bookSecond != null) {
         return this.mergeBooks(bookFirst, bookSecond);
      } else if (bookFirst != null) {
         return this.applyToItem(player, second, bookFirst);
      } else {
         return bookSecond != null ? this.applyToItem(player, first, bookSecond) : null;
      }
   }

   private ItemStack mergeItems(Player player, ItemStack first, ItemStack second, ItemStack vanilla) {
      ItemStack result = this.rawMerge(first, second, vanilla);
      if (result == null) {
         return null;
      } else {
         return this.blocked(player, result) ? null : result;
      }
   }

   private ItemStack rawMerge(ItemStack first, ItemStack second, ItemStack vanilla) {
      if (first.getType() != second.getType()) {
         return null;
      } else {
         Map<String, Integer> left = this.plugin.store().read(first);
         Map<String, Integer> right = this.plugin.store().read(second);
         if (left.isEmpty() && right.isEmpty()) {
            return null;
         } else {
            Map<String, Integer> merged = new LinkedHashMap<>(left);

            for (Entry<String, Integer> entry : right.entrySet()) {
               String id = entry.getKey();
               int incoming = entry.getValue();
               int current = merged.getOrDefault(id, 0);
               CustomEnchant enchant = this.plugin.registry().get(id);
               int maxLevel = enchant == null ? 5 : enchant.maxLevel();
               int level;
               if (current <= 0) {
                  level = incoming;
               } else if (current == incoming) {
                  level = current + 1;
               } else {
                  level = Math.max(current, incoming);
               }

               merged.put(id, Math.max(1, Math.min(level, maxLevel)));
            }

            ItemStack result = vanilla != null ? vanilla.clone() : first.clone();
            if (vanilla == null) {
               this.repairDurability(result, first, second);
            }

            this.plugin.store().clear(result);
            ItemMeta meta = result.getItemMeta();
            if (meta == null) {
               return null;
            } else {
               this.plugin.store().write(meta, merged);
               result.setItemMeta(meta);
               this.plugin.store().refreshLore(result);
               return result;
            }
         }
      }
   }

   private void repairDurability(ItemStack result, ItemStack first, ItemStack second) {
      int maxDurability = result.getType().getMaxDurability();
      if (maxDurability > 0) {
         ItemMeta meta = result.getItemMeta();
         if (meta instanceof Damageable damageable) {
            int rest = maxDurability - this.damageOf(first, maxDurability) + (maxDurability - this.damageOf(second, maxDurability));
            int remaining = Math.min(maxDurability, Math.max(0, rest));
            damageable.setDamage(maxDurability - remaining);
            result.setItemMeta(meta);
         }
      }
   }

   private int damageOf(ItemStack item, int maxDurability) {
      return item.getItemMeta() instanceof Damageable damageable ? Math.min(maxDurability, damageable.getDamage()) : 0;
   }

   private ItemStack mergeBooks(EnchantStore.BookRef a, EnchantStore.BookRef b) {
      if (!a.id.equals(b.id)) {
         return null;
      } else {
         CustomEnchant enchant = this.plugin.registry().get(a.id);
         if (enchant != null && enchant.enabled()) {
            int base = Math.max(a.level, b.level);
            return base >= enchant.maxLevel() ? null : this.plugin.store().createBook(enchant.id(), Math.min(enchant.maxLevel(), base + 1));
         } else {
            return null;
         }
      }
   }

   private ItemStack applyToItem(Player player, ItemStack item, EnchantStore.BookRef book) {
      CustomEnchant enchant = this.plugin.registry().get(book.id);
      if (enchant != null && enchant.enabled()) {
         if (!enchant.target().accepts(item)) {
            return null;
         } else {
            int current = this.plugin.store().level(item, enchant.id());
            if (current >= enchant.maxLevel()) {
               return null;
            } else {
               int newLevel = Math.min(enchant.maxLevel(), Math.max(book.level, current + 1));
               if (newLevel <= current) {
                  return null;
               } else {
                  ItemStack result = item.clone();
                  if (!this.plugin.store().setLevel(result, enchant.id(), newLevel)) {
                     return null;
                  } else {
                     return this.blocked(player, result) ? null : result;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   private void notifyConflict(Player player, ItemStack first, ItemStack second) {
      long now = System.currentTimeMillis();
      Long last = this.noticeCooldown.get(player.getUniqueId());
      if (last == null || now - last >= 1200L) {
         String reason = this.conflictMessage(player, this.computeUnchecked(player, first, second));
         if (reason != null) {
            this.noticeCooldown.put(player.getUniqueId(), now);
            this.sendBar(player, "§c" + reason);
         }
      }
   }

   private boolean blocked(Player player, ItemStack candidate) {
      List<String> problems = this.plugin.conflicts().check(player, candidate, this.plugin.store().read(candidate));
      if (!problems.isEmpty()) {
         return true;
      } else {
         String budget = Budget.check(this.plugin, player, candidate);
         if (budget != null) {
            if (player != null) {
               this.sendBar(player, "§c" + budget);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private static final java.lang.reflect.Method ACTION_BAR;

   static {
      java.lang.reflect.Method found;
      try {
         found = Player.class.getMethod("sendActionBar", String.class);
      } catch (Throwable ignored) {
         found = null;
      }
      ACTION_BAR = found;
   }

   /** Paper 有 sendActionBar，Spigot/CraftBukkit 没有；缺失时退回聊天栏提示 */
   private void sendBar(Player player, String text) {
      if (player == null || text == null) {
         return;
      }
      if (ACTION_BAR != null) {
         try {
            ACTION_BAR.invoke(player, text);
            return;
         } catch (Throwable ignored) {
         }
      }
      player.sendMessage(text);
   }

   private String conflictMessage(Player player, ItemStack candidate) {
      if (candidate == null) {
         return null;
      } else {
         List<String> problems = this.plugin.conflicts().check(player, candidate, this.plugin.store().read(candidate));
         return problems.isEmpty() ? null : problems.get(0);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onInventoryClick(InventoryClickEvent event) {
      if (event.getWhoClicked() instanceof Player player) {
         Inventory var6 = event.getView().getTopInventory();
         if (event.getClickedInventory() == var6) {
            if (var6 instanceof AnvilInventory anvil) {
               this.handleAnvilTake(event, player, anvil);
            } else if (var6 instanceof GrindstoneInventory grindstone) {
               this.handleGrindstone(event, player, grindstone);
            }
         }
      }
   }

   private void handleAnvilTake(InventoryClickEvent event, Player player, AnvilInventory inventory) {
      if (event.getRawSlot() == 2) {
         ItemStack first = inventory.getItem(0);
         ItemStack second = inventory.getItem(1);
         if (!isEmpty(first) && !isEmpty(second)) {
            if (this.plugin.store().readBook(first) != null
               || this.plugin.store().readBook(second) != null
               || !this.plugin.store().read(first).isEmpty()
               || !this.plugin.store().read(second).isEmpty()) {
               event.setCancelled(true);
               ItemStack result = inventory.getItem(2);
               if (isEmpty(result)) {
                  result = this.computeResult(player, first, second, null);
               }

               if (isEmpty(result)) {
                  String conflict = this.conflictMessage(player, this.computeUnchecked(player, first, second));
                  player.sendMessage(conflict != null ? "§c" + conflict : this.explainFailure(first, second));
               } else {
                  int cost = Math.max(0, this.plugin.integer("settings.anvil-level-cost", 0));
                  if (cost > 0 && player.getLevel() < cost) {
                     player.sendMessage("§c经验等级不足：本次应用需要 " + cost + " 级。");
                  } else if (!event.isShiftClick() && !isEmpty(event.getCursor())) {
                     player.sendMessage("§c请先清空光标上的物品再取结果。");
                  } else {
                     if (cost > 0) {
                        player.giveExpLevels(-cost);
                     }

                     this.deliver(player, result, event.isShiftClick(), event);
                     inventory.setItem(0, null);
                     inventory.setItem(1, null);
                     inventory.setItem(2, null);
                     player.updateInventory();
                     player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.1F);
                  }
               }
            }
         }
      }
   }

   private void handleGrindstone(InventoryClickEvent event, Player player, GrindstoneInventory inventory) {
      if (event.getRawSlot() == 2) {
         if (this.plugin.flag("settings.grindstone-support", true)) {
            ItemStack input = inventory.getItem(0);
            Map<String, Integer> data = this.plugin.store().read(input);
            if (!data.isEmpty()) {
               event.setCancelled(true);
               if (!event.isShiftClick() && !isEmpty(event.getCursor())) {
                  player.sendMessage("§c请先清空光标上的物品再取结果。");
               } else {
                  ItemStack cleaned = input.clone();
                  this.plugin.store().clear(cleaned);
                  this.stripVanillaEnchants(cleaned);
                  boolean returnBooks = this.plugin.flag("settings.grindstone-returns-books", true);
                  if (returnBooks) {
                     for (Entry<String, Integer> entry : data.entrySet()) {
                        ItemStack book = this.plugin.store().createBook(entry.getKey(), entry.getValue());
                        if (book != null) {
                           Map<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{book});

                           for (ItemStack rest : leftover.values()) {
                              player.getWorld().dropItemNaturally(player.getLocation(), rest);
                           }
                        }
                     }
                  }

                  this.deliver(player, cleaned, event.isShiftClick(), event);
                  inventory.setItem(0, null);
                  inventory.setItem(1, null);
                  inventory.setItem(2, null);
                  player.updateInventory();
                  player.playSound(player.getLocation(), Sound.BLOCK_GRINDSTONE_USE, 0.8F, 1.0F);
                  player.sendMessage(returnBooks ? "§7已剥离自定义附魔，附魔书已返还。" : "§7已剥离自定义附魔。");
               }
            }
         }
      }
   }

   private void stripVanillaEnchants(ItemStack item) {
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         for (Entry<Enchantment, Integer> entry : new ArrayList<>(meta.getEnchants().entrySet())) {
            meta.removeEnchant(entry.getKey());
         }

         if (meta instanceof EnchantmentStorageMeta storage) {
            for (Entry<Enchantment, Integer> entry : new ArrayList<>(storage.getStoredEnchants().entrySet())) {
               storage.removeStoredEnchant(entry.getKey());
            }
         }

         item.setItemMeta(meta);
      }
   }

   private void deliver(Player player, ItemStack item, boolean shiftClick, InventoryClickEvent event) {
      if (shiftClick) {
         Map<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{item});

         for (ItemStack rest : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
         }
      } else {
         event.setCursor(item);
      }
   }

   private ItemStack computeUnchecked(Player player, ItemStack first, ItemStack second) {
      EnchantStore.BookRef a = this.plugin.store().readBook(first);
      EnchantStore.BookRef b = this.plugin.store().readBook(second);
      if (a == null && b == null) {
         return this.rawMerge(first, second, null);
      } else if (a != null && b != null) {
         return this.mergeBooks(a, b);
      } else {
         EnchantStore.BookRef book = a != null ? a : b;
         ItemStack item = a != null ? second : first;
         CustomEnchant enchant = this.plugin.registry().get(book.id);
         if (enchant != null && enchant.enabled() && enchant.target().accepts(item)) {
            int current = this.plugin.store().level(item, enchant.id());
            int newLevel = Math.min(enchant.maxLevel(), Math.max(book.level, current + 1));
            ItemStack result = item.clone();
            return !this.plugin.store().setLevel(result, enchant.id(), newLevel) ? null : result;
         } else {
            return null;
         }
      }
   }

   private String explainFailure(ItemStack first, ItemStack second) {
      EnchantStore.BookRef a = this.plugin.store().readBook(first);
      EnchantStore.BookRef b = this.plugin.store().readBook(second);
      if (a == null && b == null) {
         return first.getType() != second.getType() ? "§c两件物品类型不同，不能合并。" : "§c两件物品没有可合并的自定义附魔。";
      } else if (a != null && b != null) {
         return a.id.equals(b.id) ? this.plugin.message("max-level").replace("%enchant%", a.id) : "§c两本书的附魔种类不同，不能合并。";
      } else {
         EnchantStore.BookRef book = a != null ? a : b;
         ItemStack item = a != null ? second : first;
         CustomEnchant enchant = book == null ? null : this.plugin.registry().get(book.id);
         if (enchant == null) {
            return this.plugin.message("unknown-enchant").replace("%id%", book == null ? "?" : book.id);
         } else {
            return !enchant.target().accepts(item)
               ? this.plugin.message("invalid-target").replace("%enchant%", enchant.display())
               : this.plugin.message("max-level").replace("%enchant%", enchant.display());
         }
      }
   }

   private static boolean isEmpty(ItemStack item) {
      return item == null || item.getType() == Material.AIR || item.getAmount() <= 0;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = false
   )
   public void onInteract(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Player player = event.getPlayer();
         if (player.isSneaking()) {
            ItemStack bookHand = player.getInventory().getItemInOffHand();
            EnchantStore.BookRef book = this.plugin.store().readBook(bookHand);
            if (book != null) {
               ItemStack target = player.getInventory().getItemInMainHand();
               if (!isEmpty(target)) {
                  CustomEnchant enchant = this.plugin.registry().get(book.id);
                  if (enchant != null && enchant.enabled()) {
                     event.setCancelled(true);
                     if (!enchant.target().accepts(target)) {
                        player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
                     } else {
                        int current = this.plugin.store().level(target, enchant.id());
                        if (current >= enchant.maxLevel()) {
                           player.sendMessage(this.plugin.message("max-level").replace("%enchant%", enchant.display()));
                        } else {
                           int newLevel = Math.min(enchant.maxLevel(), Math.max(book.level, current + 1));
                           if (newLevel <= current) {
                              player.sendMessage(this.plugin.message("not-upgraded").replace("%enchant%", enchant.display()));
                           } else {
                              ItemStack preview = target.clone();
                              this.plugin.store().setLevel(preview, enchant.id(), newLevel);
                              List<String> problems = this.plugin.conflicts().check(player, preview, this.plugin.store().read(preview));
                              String budget = Budget.check(this.plugin, player, preview);
                              if (!problems.isEmpty()) {
                                 player.sendMessage("§c" + problems.get(0));
                              } else if (budget != null) {
                                 player.sendMessage("§c" + budget);
                              } else if (!this.plugin.store().setLevel(target, enchant.id(), newLevel)) {
                                 player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
                              } else {
                                 player.getInventory().setItemInMainHand(target);
                                 if (this.plugin.flag("settings.consume-book-on-interact", true)) {
                                    ItemStack newBook = bookHand.clone();
                                    newBook.setAmount(newBook.getAmount() - 1);
                                    player.getInventory().setItemInOffHand(newBook.getAmount() > 0 ? newBook : new ItemStack(Material.AIR));
                                 }

                                 player.sendMessage(
                                    this.plugin.message("applied").replace("%enchant%", enchant.display()).replace("%level%", Roman.of(newLevel))
                                 );
                                 player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
