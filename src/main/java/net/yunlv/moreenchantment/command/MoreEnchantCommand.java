/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.Roman;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class MoreEnchantCommand
implements CommandExecutor,
TabCompleter {
    private final MoreEnchantment plugin;

    public MoreEnchantCommand(MoreEnchantment plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("moreenchant.admin")) {
            sender.sendMessage(this.plugin.message("no-permission"));
            return true;
        }
        if (args.length == 0) {
            this.help(sender, label);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list": {
                this.list(sender);
                break;
            }
            case "reload": {
                this.plugin.reloadEverything();
                sender.sendMessage(this.plugin.message("reloaded"));
                break;
            }
            case "book": {
                this.book(sender, args, label);
                break;
            }
            case "apply": {
                this.apply(sender, args, label);
                break;
            }
            default: {
                this.help(sender, label);
            }
        }
        return true;
    }

    private void help(CommandSender sender, String label) {
        sender.sendMessage("\u00a78\u00a7m                                       ");
        sender.sendMessage("\u00a7bMoreEnchantment \u00a77\u81ea\u5b9a\u4e49\u9644\u9b54");
        sender.sendMessage("\u00a7e/" + label + " list \u00a77\u5217\u51fa\u6240\u6709\u9644\u9b54");
        sender.sendMessage("\u00a7e/" + label + " book <\u9644\u9b54> [\u7b49\u7ea7] [\u73a9\u5bb6] \u00a77\u83b7\u5f97\u9644\u9b54\u4e66");
        sender.sendMessage("\u00a7e/" + label + " apply <\u9644\u9b54> [\u7b49\u7ea7] \u00a77\u5e94\u7528\u5230\u4e3b\u624b\u7269\u54c1");
        sender.sendMessage("\u00a7e/" + label + " reload \u00a77\u91cd\u8f7d\u914d\u7f6e");
        sender.sendMessage("\u00a77\u5e94\u7528\u65b9\u5f0f: \u94c1\u7827(\u4e66+\u7269\u54c1) / \u6f5c\u884c\u53f3\u952e(\u526f\u624b\u4e66+\u4e3b\u624b\u7269\u54c1)");
        sender.sendMessage("\u00a78\u00a7m                                       ");
    }

    private void list(CommandSender sender) {
        sender.sendMessage("\u00a7b\u5171 " + this.plugin.registry().all().size() + " \u4e2a\u81ea\u5b9a\u4e49\u9644\u9b54\uff1a");
        for (CustomEnchant enchant : this.plugin.registry().all()) {
            String state = enchant.enabled() ? "\u00a7a\u542f\u7528" : "\u00a7c\u7981\u7528";
            sender.sendMessage(" \u00a78\u00b7 \u00a7b" + enchant.display() + " \u00a77(" + enchant.id() + ") \u00a78[" + enchant.target().displayName() + "] \u00a77\u6700\u9ad8 " + Roman.of(enchant.maxLevel()) + " " + state);
            sender.sendMessage("   \u00a78" + enchant.describe(enchant.maxLevel()));
        }
    }

    private void book(CommandSender sender, String[] args, String label) {
        ItemStack book;
        Player target;
        if (args.length < 2) {
            sender.sendMessage("\u00a7c\u7528\u6cd5: /" + label + " book <\u9644\u9b54> [\u7b49\u7ea7] [\u73a9\u5bb6]");
            return;
        }
        CustomEnchant enchant = this.plugin.registry().get(args[1]);
        if (enchant == null) {
            sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
            return;
        }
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
        if (playerName != null) {
            target = Bukkit.getPlayerExact(playerName);
            if (target == null) {
                sender.sendMessage("\u00a7c\u73a9\u5bb6\u4e0d\u5728\u7ebf: " + playerName);
                return;
            }
        } else if (sender instanceof Player) {
            Player player;
            target = player = (Player)sender;
        } else {
            sender.sendMessage("\u00a7c\u63a7\u5236\u53f0\u5fc5\u987b\u6307\u5b9a\u73a9\u5bb6: /" + label + " book " + enchant.id() + " " + level + " <\u73a9\u5bb6>");
            return;
        }
        if ((book = this.plugin.store().createBook(enchant.id(), Math.max(1, level))) == null) {
            return;
        }
        HashMap leftover = target.getInventory().addItem(new ItemStack[]{book});
        for (ItemStack rest : leftover.values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), rest);
        }
        target.sendMessage(this.plugin.message("book-received").replace("%enchant%", enchant.display()).replace("%level%", Roman.of(Math.min(level, enchant.maxLevel()))));
        if (!target.equals(sender)) {
            sender.sendMessage("\u00a7a\u5df2\u7ed9\u4e88 " + target.getName() + " \u9644\u9b54\u4e66 " + enchant.display());
        }
    }

    private void apply(CommandSender sender, String[] args, String label) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(this.plugin.message("player-only"));
            return;
        }
        Player player = (Player)sender;
        if (args.length < 2) {
            sender.sendMessage("\u00a7c\u7528\u6cd5: /" + label + " apply <\u9644\u9b54> [\u7b49\u7ea7]");
            return;
        }
        CustomEnchant enchant = this.plugin.registry().get(args[1]);
        if (enchant == null) {
            sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
            return;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            player.sendMessage("\u00a7c\u8bf7\u624b\u6301\u8981\u9644\u9b54\u7684\u7269\u54c1\u3002");
            return;
        }
        int level = 1;
        if (args.length >= 3 && this.isInteger(args[2])) {
            level = Integer.parseInt(args[2]);
        }
        if (!enchant.target().accepts(item)) {
            player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
            return;
        }
        if (!this.plugin.store().apply(item, enchant.id(), level)) {
            player.sendMessage(this.plugin.message("max-level").replace("%enchant%", enchant.display()));
            return;
        }
        player.sendMessage(this.plugin.message("applied").replace("%enchant%", enchant.display()).replace("%level%", Roman.of(Math.min(level, enchant.maxLevel()))));
    }

    private boolean isInteger(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (char c : text.toCharArray()) {
            if (Character.isDigit(c)) continue;
            return false;
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        ArrayList<String> out = new ArrayList<String>();
        if (args.length == 1) {
            out.add("list");
            out.add("book");
            out.add("apply");
            out.add("reload");
        } else if (args.length == 2 && !args[0].equalsIgnoreCase("list") && !args[0].equalsIgnoreCase("reload")) {
            for (CustomEnchant enchant : this.plugin.registry().all()) {
                out.add(enchant.id());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("book")) {
            out.add("1");
            out.add("2");
            out.add("3");
            for (Player player : Bukkit.getOnlinePlayers()) {
                out.add(player.getName());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("apply")) {
            out.add("1");
            out.add("2");
            out.add("3");
        } else if (args.length == 4 && args[0].equalsIgnoreCase("book")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                out.add(player.getName());
            }
        }
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}

