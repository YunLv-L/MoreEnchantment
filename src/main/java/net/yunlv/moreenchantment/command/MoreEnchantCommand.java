package net.yunlv.moreenchantment.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.LoreRefresher;
import net.yunlv.moreenchantment.util.Roman;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class MoreEnchantCommand implements CommandExecutor, TabCompleter {
   private final MoreEnchantment plugin;

   public MoreEnchantCommand(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (args.length == 0) {
         this.help(sender, label);
         return true;
      } else {
         String var5 = args[0].toLowerCase(Locale.ROOT);
         switch (var5) {
            case "list":
               if (!this.has(sender, "moreenchant.command.list")) {
                  return true;
               }

               this.list(sender);
               break;
            case "reload":
               if (!this.has(sender, "moreenchant.command.reload")) {
                  return true;
               }

               this.plugin.reloadEverything();
               sender.sendMessage(this.plugin.message("reloaded"));
               break;
            case "book":
               if (this.has(sender, "moreenchant.command.book")) {
                  this.book(sender, args, label);
               }
               break;
            case "apply":
               if (this.has(sender, "moreenchant.command.apply")) {
                  this.apply(sender, args, label);
               }
               break;
            case "set":
               if (this.has(sender, "moreenchant.command.set")) {
                  this.edit(sender, args, label, true);
               }
               break;
            case "upgrade":
               if (this.has(sender, "moreenchant.command.upgrade")) {
                  this.edit(sender, args, label, false);
               }
               break;
            case "conflicts":
            case "conflict":
               if (this.has(sender, "moreenchant.command.list")) {
                  sender.sendMessage("§8§m----------------§r §b附魔互斥规则 §8§m----------------");

                  for (String line : this.plugin.conflicts().describe()) {
                     sender.sendMessage(line);
                  }
               }
               break;
            case "unapply":
               if (this.has(sender, "moreenchant.command.unapply")) {
                  this.unapply(sender, args, label);
               }
               break;
            case "downgrade":
               if (this.has(sender, "moreenchant.command.downgrade")) {
                  this.downgrade(sender, args, label);
               }
               break;
            case "refresh":
               if (this.has(sender, "moreenchant.command.refresh")) {
                  this.refresh(sender, args);
               }
               break;
            default:
               this.help(sender, label);
         }

         return true;
      }
   }

   private boolean has(CommandSender sender, String node) {
      if (sender.hasPermission(node)) {
         return true;
      } else {
         sender.sendMessage(this.plugin.message("no-permission"));
         return false;
      }
   }

   private void help(CommandSender sender, String label) {
      sender.sendMessage("§8§m                                       ");
      sender.sendMessage("§bMoreEnchantment §7自定义附魔");
      if (sender.hasPermission("moreenchant.command.list")) {
         sender.sendMessage("§e/" + label + " list §7列出所有附魔");
      }

      if (sender.hasPermission("moreenchant.command.book")) {
         sender.sendMessage("§e/" + label + " book <附魔> [等级] [玩家] §7获得附魔书");
      }

      if (sender.hasPermission("moreenchant.command.apply")) {
         sender.sendMessage("§e/" + label + " apply <附魔> [等级] §7应用到主手物品");
      }

      if (sender.hasPermission("moreenchant.command.apply")) {
         sender.sendMessage("§7  你的可用等级上限: §e" + Roman.of(this.maxLevelFor(sender)) + " §8(moreenchant.maxlevel.<n>)");
      }

      if (sender.hasPermission("moreenchant.command.set")) {
         sender.sendMessage("§e/" + label + " set <附魔> <等级> [玩家] §7把某个附魔改成指定等级");
      }

      if (sender.hasPermission("moreenchant.command.upgrade")) {
         sender.sendMessage("§e/" + label + " upgrade <附魔> [级数] [玩家] §7把某个附魔连升 N 级");
      }

      if (sender.hasPermission("moreenchant.command.unapply")) {
         sender.sendMessage("§e/" + label + " unapply <附魔> [玩家] §7整条移除某附魔（不需要等级）");
      }

      if (sender.hasPermission("moreenchant.command.downgrade")) {
         sender.sendMessage("§e/" + label + " downgrade <附魔> <级数> [玩家] §7把某个附魔降 N 级（低于 I 级直接移除）");
      }

      if (sender.hasPermission("moreenchant.command.refresh")) {
         sender.sendMessage("§e/" + label + " refresh [玩家|all] §7重刷已有物品的附魔说明");
      }

      if (sender.hasPermission("moreenchant.command.reload")) {
         sender.sendMessage("§e/" + label + " reload §7重载配置");
      }

      sender.sendMessage("§7应用方式: 铁砧(书+物品) / 潜行右键(副手书+主手物品)");
      sender.sendMessage("§8§m                                       ");
   }

   private void list(CommandSender sender) {
      sender.sendMessage("§b共 " + this.plugin.registry().all().size() + " 个自定义附魔：");

      for (CustomEnchant enchant : this.plugin.registry().all()) {
         String state = enchant.enabled() ? "§a启用" : "§c禁用";
         sender.sendMessage(
            " §8· §b"
               + enchant.display()
               + " §7("
               + enchant.id()
               + ") §8["
               + enchant.target().displayName()
               + "] §7最高 "
               + Roman.of(enchant.maxLevel())
               + " "
               + state
         );
         sender.sendMessage("   §8" + enchant.describe(enchant.maxLevel()));
      }
   }

   private void book(CommandSender sender, String[] args, String label) {
      if (args.length < 2) {
         sender.sendMessage("§c用法: /" + label + " book <附魔> [等级] [玩家]");
      } else {
         CustomEnchant enchant = this.plugin.registry().get(args[1]);
         if (enchant == null) {
            sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
         } else {
            int level = 1;
            String playerName = null;
            if (args.length >= 3) {
               if (this.isInteger(args[2])) {
                  level = Integer.parseInt(args[2]);
                  if (args.length >= 4) {
                     playerName = args[3];
                  }
               } else {
                  playerName = args[2];
               }
            }

            if (this.checkLevelPermission(sender, enchant, level)) {
               Player target;
               if (playerName != null) {
                  if ((!(sender instanceof Player self) || !self.getName().equalsIgnoreCase(playerName))
                     && !this.has(sender, "moreenchant.command.book.others")) {
                     return;
                  }

                  target = Bukkit.getPlayerExact(playerName);
                  if (target == null) {
                     sender.sendMessage("§c玩家不在线: " + playerName);
                     return;
                  }
               } else {
                  if (!(sender instanceof Player player)) {
                     sender.sendMessage("§c控制台必须指定玩家: /" + label + " book " + enchant.id() + " " + level + " <玩家>");
                     return;
                  }

                  target = player;
               }

               ItemStack book = this.plugin.store().createBook(enchant.id(), Math.max(1, level));
               if (book != null) {
                  Map<Integer, ItemStack> leftover = target.getInventory().addItem(new ItemStack[]{book});

                  for (ItemStack rest : leftover.values()) {
                     target.getWorld().dropItemNaturally(target.getLocation(), rest);
                  }

                  target.sendMessage(
                     this.plugin
                        .message("book-received")
                        .replace("%enchant%", enchant.display())
                        .replace("%level%", Roman.of(Math.min(level, enchant.maxLevel())))
                  );
                  if (!target.equals(sender)) {
                     sender.sendMessage("§a已给予 " + target.getName() + " 附魔书 " + enchant.display());
                  }
               }
            }
         }
      }
   }

   private void apply(CommandSender sender, String[] args, String label) {
      if (sender instanceof Player player) {
         if (args.length < 2) {
            sender.sendMessage("§c用法: /" + label + " apply <附魔> [等级]");
         } else {
            CustomEnchant enchant = this.plugin.registry().get(args[1]);
            if (enchant == null) {
               sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
            } else {
               ItemStack item = this.findApplyItem(player, enchant);
               if (item == null) {
                  player.sendMessage("§c请手持要附魔的物品（护甲类附魔可直接穿在身上）。");
               } else {
                  int level = 1;
                  if (args.length >= 3 && this.isInteger(args[2])) {
                     level = Integer.parseInt(args[2]);
                  }

                  if (this.checkLevelPermission(player, enchant, level)) {
                     if (!enchant.target().accepts(item)) {
                        player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
                     } else {
                        int current = this.plugin.store().level(item, enchant.id());
                        if (!this.rejectConflict(sender, player, item, enchant.id(), Math.max(level, current))) {
                           if (!this.plugin.store().apply(item, enchant.id(), level)) {
                              sender.sendMessage(
                                 current >= enchant.maxLevel()
                                    ? this.plugin.message("max-level").replace("%enchant%", enchant.display())
                                    : "§7" + enchant.display() + " 已经是 " + Roman.of(current) + " 级，没有变化。"
                              );
                           } else {
                              player.sendMessage(
                                 this.plugin
                                    .message("applied")
                                    .replace("%enchant%", enchant.display())
                                    .replace("%level%", Roman.of(Math.min(level, enchant.maxLevel())))
                              );
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         sender.sendMessage(this.plugin.message("player-only"));
      }
   }

   private void refresh(CommandSender sender, String[] args) {
      LoreRefresher refresher = new LoreRefresher(this.plugin);
      if (args.length < 2
         || sender instanceof Player self && self.getName().equalsIgnoreCase(args[1])
         || this.has(sender, "moreenchant.command.refresh.others")) {
         if (args.length >= 2 && (args[1].equalsIgnoreCase("all") || args[1].equals("*"))) {
            if (this.has(sender, "moreenchant.command.refresh.all")) {
               int players = 0;
               int items = 0;

               for (Player online : Bukkit.getOnlinePlayers()) {
                  items += refresher.refresh(online);
                  players++;
               }

               sender.sendMessage("§a已刷新 " + players + " 名在线玩家的物品，共 " + items + " 件。");
            }
         } else {
            Player target;
            if (args.length >= 2) {
               target = Bukkit.getPlayerExact(args[1]);
               if (target == null) {
                  sender.sendMessage("§c玩家不在线: " + args[1]);
                  return;
               }
            } else {
               if (!(sender instanceof Player player)) {
                  sender.sendMessage("§c控制台请指定玩家: /moreenchant refresh <玩家|all>");
                  return;
               }

               target = player;
            }

            int count = refresher.refresh(target);
            sender.sendMessage("§a已刷新 " + target.getName() + " 的 " + count + " 件附魔物品。");
         }
      }
   }

   private void edit(CommandSender sender, String[] args, String label, boolean absolute) {
      String usage = absolute ? "§c用法: /" + label + " set <附魔> <等级> [玩家]" : "§c用法: /" + label + " upgrade <附魔> [级数] [玩家]";
      if (args.length >= 2 && (!absolute || args.length >= 3)) {
         CustomEnchant enchant = this.plugin.registry().get(args[1]);
         if (enchant == null) {
            sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
         } else {
            int amount = 1;
            String playerName = null;
            if (args.length >= 3) {
               if (this.isInteger(args[2])) {
                  amount = Integer.parseInt(args[2]);
                  if (args.length >= 4) {
                     playerName = args[3];
                  }
               } else {
                  playerName = args[2];
               }
            }

            if (amount <= 0) {
               sender.sendMessage("§c等级必须是 1 以上的整数。");
            } else {
               Player target;
               if (playerName != null) {
                  boolean var10000;
                  label106: {
                     if (sender instanceof Player self && self.getName().equalsIgnoreCase(playerName)) {
                        var10000 = true;
                        break label106;
                     }

                     var10000 = false;
                  }

                  boolean isSelf = var10000;
                  if (!isSelf && !this.has(sender, "moreenchant.command." + (absolute ? "set" : "upgrade") + ".others")) {
                     return;
                  }

                  target = Bukkit.getPlayerExact(playerName);
                  if (target == null) {
                     sender.sendMessage("§c玩家不在线: " + playerName);
                     return;
                  }
               } else {
                  if (!(sender instanceof Player player)) {
                     sender.sendMessage(usage);
                     return;
                  }

                  target = player;
               }

               ItemStack item = this.findApplyItem(target, enchant);
               if (item == null) {
                  sender.sendMessage("§c" + (target.equals(sender) ? "" : target.getName() + " ") + "没有可附魔的物品（请手持，护甲类附魔可直接穿在身上）。");
               } else {
                  int permCap = this.maxLevelFor(sender);
                  int hardCap = Math.min(enchant.maxLevel(), permCap);
                  int current = this.plugin.store().level(item, enchant.id());
                  if (!absolute) {
                     int wanted = current + amount;
                     if (wanted > hardCap) {
                        if (current >= hardCap) {
                           sender.sendMessage(
                              current >= enchant.maxLevel()
                                 ? this.plugin.message("max-level").replace("%enchant%", enchant.display())
                                 : "§c你的权限上限是 " + Roman.of(permCap) + "，" + enchant.display() + " 已经是 " + Roman.of(current) + " 了。"
                           );
                           return;
                        }

                        wanted = hardCap;
                        if (permCap < enchant.maxLevel()) {
                           sender.sendMessage("§7已达你的权限上限 " + Roman.of(permCap) + "（moreenchant.maxlevel." + permCap + "）。");
                        }
                     }

                     if (!this.rejectConflict(sender, target, item, enchant.id(), wanted)) {
                        if (!this.plugin.store().setLevel(item, enchant.id(), wanted)) {
                           sender.sendMessage("§c升级失败。");
                        } else {
                           this.replyEdit(sender, target, enchant, current, wanted);
                        }
                     }
                  } else if (amount > enchant.maxLevel()) {
                     sender.sendMessage("§c" + enchant.display() + " 的最高等级是 " + Roman.of(enchant.maxLevel()) + "，不能设置为 " + Roman.of(amount) + "。");
                  } else if (amount > permCap) {
                     sender.sendMessage("§c你的权限上限是 " + Roman.of(permCap) + "，不能设置到 " + Roman.of(amount) + "（需要 moreenchant.maxlevel." + amount + "）。");
                  } else if (!this.rejectConflict(sender, target, item, enchant.id(), amount)) {
                     if (!this.plugin.store().setLevel(item, enchant.id(), amount)) {
                        sender.sendMessage("§c设置失败。");
                     } else {
                        this.replyEdit(sender, target, enchant, current, amount);
                     }
                  }
               }
            }
         }
      } else {
         sender.sendMessage(usage);
      }
   }

   private void unapply(CommandSender sender, String[] args, String label) {
      if (args.length < 4 && (args.length != 3 || !this.isInteger(args[2]))) {
         if (args.length < 2) {
            sender.sendMessage("§c用法: /" + label + " unapply <附魔> [玩家]");
         } else {
            CustomEnchant enchant = this.plugin.registry().get(args[1]);
            if (enchant == null) {
               sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
            } else {
               Player target = this.resolveTarget(
                  sender, args.length >= 3 ? args[2] : null, "moreenchant.command.unapply.others", label + " unapply " + enchant.id()
               );
               if (target != null) {
                  ItemStack item = this.findItemWith(target, enchant.id());
                  if (item == null) {
                     sender.sendMessage(
                        "§c" + (target.equals(sender) ? "你身上" : target.getName() + " 身上") + "没有带「" + enchant.display() + "」的物品（检查主手 / 护甲 / 副手）。"
                     );
                  } else if (!this.plugin.store().setLevel(item, enchant.id(), 0)) {
                     sender.sendMessage("§c移除失败。");
                  } else {
                     String text = "§a已从 " + item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ') + " 移除 " + enchant.display();
                     sender.sendMessage(text);
                     if (!target.equals(sender)) {
                        target.sendMessage(text);
                     }
                  }
               }
            }
         }
      } else {
         sender.sendMessage("§cunapply 不接受等级参数。降级用 §e/" + label + " downgrade <附魔> <级数>");
      }
   }

   private void downgrade(CommandSender sender, String[] args, String label) {
      if (args.length >= 3 && this.isInteger(args[2])) {
         CustomEnchant enchant = this.plugin.registry().get(args[1]);
         if (enchant == null) {
            sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
         } else {
            int amount = Integer.parseInt(args[2]);
            if (amount <= 0) {
               sender.sendMessage("§c级数必须是 1 以上的整数。");
            } else {
               Player target = this.resolveTarget(
                  sender, args.length >= 4 ? args[3] : null, "moreenchant.command.downgrade.others", label + " downgrade " + enchant.id() + " " + amount
               );
               if (target != null) {
                  ItemStack item = this.findItemWith(target, enchant.id());
                  if (item == null) {
                     sender.sendMessage(
                        "§c" + (target.equals(sender) ? "你身上" : target.getName() + " 身上") + "没有带「" + enchant.display() + "」的物品（检查主手 / 护甲 / 副手）。"
                     );
                  } else {
                     int current = this.plugin.store().level(item, enchant.id());
                     int next = current - amount;
                     if (next <= 0) {
                        if (!this.plugin.store().setLevel(item, enchant.id(), 0)) {
                           sender.sendMessage("§c降级失败。");
                        } else {
                           String text = "§a"
                              + (target.equals(sender) ? "" : target.getName() + " 的 ")
                              + enchant.display()
                              + " §7"
                              + Roman.of(current)
                              + " §a→ §7已移除（降到 I 级以下）";
                           sender.sendMessage(text);
                           if (!target.equals(sender)) {
                              target.sendMessage(text);
                           }
                        }
                     } else if (!this.plugin.store().setLevel(item, enchant.id(), next)) {
                        sender.sendMessage("§c降级失败。");
                     } else {
                        this.replyEdit(sender, target, enchant, current, next);
                     }
                  }
               }
            }
         }
      } else {
         sender.sendMessage("§c用法: /" + label + " downgrade <附魔> <级数> [玩家] §7（必须写级数）");
      }
   }

   private Player resolveTarget(CommandSender sender, String playerName, String othersPermission, String consoleUsage) {
      if (playerName == null) {
         if (sender instanceof Player) {
            return (Player)sender;
         } else {
            sender.sendMessage("§c控制台必须指定玩家: /mes " + consoleUsage + " <玩家>");
            return null;
         }
      } else {
         boolean var10000;
         label29: {
            if (sender instanceof Player self && self.getName().equalsIgnoreCase(playerName)) {
               var10000 = true;
               break label29;
            }

            var10000 = false;
         }

         boolean isSelf = var10000;
         if (!isSelf && !this.has(sender, othersPermission)) {
            return null;
         } else {
            Player target = Bukkit.getPlayerExact(playerName);
            if (target == null) {
               sender.sendMessage("§c玩家不在线: " + playerName);
               return null;
            } else {
               return target;
            }
         }
      }
   }

   private ItemStack findItemWith(Player player, String id) {
      ItemStack main = player.getInventory().getItemInMainHand();
      if (this.plugin.store().level(main, id) > 0) {
         return main;
      } else {
         PlayerInventory inv = player.getInventory();

         for (ItemStack armor : new ItemStack[]{inv.getHelmet(), inv.getChestplate(), inv.getLeggings(), inv.getBoots()}) {
            if (armor != null && this.plugin.store().level(armor, id) > 0) {
               return armor;
            }
         }

         ItemStack off = player.getInventory().getItemInOffHand();
         return this.plugin.store().level(off, id) > 0 ? off : null;
      }
   }

   private ItemStack findApplyItem(Player player, CustomEnchant enchant) {
      ItemStack main = player.getInventory().getItemInMainHand();
      if (main.getType() != Material.AIR && enchant.target().accepts(main)) {
         return main;
      } else {
         PlayerInventory inv = player.getInventory();

         for (ItemStack armor : new ItemStack[]{inv.getHelmet(), inv.getChestplate(), inv.getLeggings(), inv.getBoots()}) {
            if (armor != null && armor.getType() != Material.AIR && enchant.target().accepts(armor)) {
               return armor;
            }
         }

         ItemStack off = player.getInventory().getItemInOffHand();
         return off.getType() != Material.AIR && enchant.target().accepts(off) ? off : null;
      }
   }

   private boolean rejectConflict(CommandSender sender, Player owner, ItemStack item, String id, int level) {
      if (!this.plugin.conflicts().enabled()) {
         return false;
      } else {
         ItemStack preview = item.clone();
         this.plugin.store().setLevel(preview, id, level);
         List<String> problems = this.plugin.conflicts().check(owner, preview, this.plugin.store().read(preview));
         if (problems.isEmpty()) {
            return false;
         } else {
            sender.sendMessage("§c" + problems.get(0));
            return true;
         }
      }
   }

   private boolean checkLevelPermission(CommandSender sender, CustomEnchant enchant, int level) {
      int cap = this.maxLevelFor(sender);
      if (level <= cap) {
         return true;
      } else {
         sender.sendMessage("§c你的权限上限是 " + Roman.of(cap) + "，不能使用 " + Roman.of(level) + " 级（需要 moreenchant.maxlevel." + level + "）。");
         return false;
      }
   }

   private void replyEdit(CommandSender sender, Player target, CustomEnchant enchant, int from, int to) {
      String text = "§a"
         + (target.equals(sender) ? "" : target.getName() + " 的 ")
         + enchant.display()
         + " §7"
         + (from <= 0 ? "无" : Roman.of(from))
         + " §a→ §e"
         + Roman.of(to);
      sender.sendMessage(text);
      if (!target.equals(sender)) {
         target.sendMessage(text);
      }
   }

   private int maxLevelFor(CommandSender sender) {
      if (sender.hasPermission("moreenchant.admin")) {
         return 5;
      } else {
         for (int i = 5; i >= 1; i--) {
            if (sender.hasPermission("moreenchant.maxlevel." + i)) {
               return i;
            }
         }

         return 1;
      }
   }

   private boolean isInteger(String text) {
      if (text != null && !text.isEmpty()) {
         for (char c : text.toCharArray()) {
            if (!Character.isDigit(c)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      List<String> out = new ArrayList<>();
      if (args.length == 1) {
         if (sender.hasPermission("moreenchant.command.list")) {
            out.add("list");
         }

         if (sender.hasPermission("moreenchant.command.book")) {
            out.add("book");
         }

         if (sender.hasPermission("moreenchant.command.apply")) {
            out.add("apply");
         }

         if (sender.hasPermission("moreenchant.command.set")) {
            out.add("set");
         }

         if (sender.hasPermission("moreenchant.command.upgrade")) {
            out.add("upgrade");
         }

         if (sender.hasPermission("moreenchant.command.unapply")) {
            out.add("unapply");
         }

         if (sender.hasPermission("moreenchant.command.downgrade")) {
            out.add("downgrade");
         }

         if (sender.hasPermission("moreenchant.command.refresh")) {
            out.add("refresh");
         }

         if (sender.hasPermission("moreenchant.command.reload")) {
            out.add("reload");
         }
      } else if (args.length == 2 && args[0].equalsIgnoreCase("refresh")) {
         out.add("all");

         for (Player player : Bukkit.getOnlinePlayers()) {
            out.add(player.getName());
         }
      } else if (args.length == 2 && !args[0].equalsIgnoreCase("list") && !args[0].equalsIgnoreCase("reload")) {
         for (CustomEnchant enchant : this.plugin.registry().all()) {
            out.add(enchant.id());
         }
      } else if (args.length == 3 && args[0].equalsIgnoreCase("book")) {
         out.add("1");
         out.add("2");
         out.add("3");
         out.add("4");
         out.add("5");

         for (Player player : Bukkit.getOnlinePlayers()) {
            out.add(player.getName());
         }
      } else if (args.length == 3 && args[0].equalsIgnoreCase("unapply")) {
         for (Player player : Bukkit.getOnlinePlayers()) {
            out.add(player.getName());
         }
      } else if (args.length == 3
         && (
            args[0].equalsIgnoreCase("apply")
               || args[0].equalsIgnoreCase("set")
               || args[0].equalsIgnoreCase("upgrade")
               || args[0].equalsIgnoreCase("downgrade")
         )) {
         for (int i = 1; i <= 5; i++) {
            out.add(String.valueOf(i));
         }

         if (args[0].equalsIgnoreCase("set")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
               out.add(player.getName());
            }
         }
      } else if (args.length == 4
         && (
            args[0].equalsIgnoreCase("book") || args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("upgrade") || args[0].equalsIgnoreCase("downgrade")
         )) {
         for (Player player : Bukkit.getOnlinePlayers()) {
            out.add(player.getName());
         }
      }

      String last = args[args.length - 1].toLowerCase(Locale.ROOT);
      out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
      return out;
   }
}
