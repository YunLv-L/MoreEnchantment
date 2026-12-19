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
        sender.sendMessage("§8§m                                       ");
        sender.sendMessage("§bMoreEnchantment §7自定义附魔");
        sender.sendMessage("§e/" + label + " list §7列出所有附魔");
        sender.sendMessage("§e/" + label + " book <附魔> [等级] [玩家] §7获得附魔书");
        sender.sendMessage("§e/" + label + " apply <附魔> [等级] §7应用到主手物品");
        sender.sendMessage("§e/" + label + " reload §7重载配置");
        sender.sendMessage("§7应用方式: 铁砧(书+物品) / 潜行右键(副手书+主手物品)");
        sender.sendMessage("§8§m                                       ");
    }

    private void list(CommandSender sender) {
        sender.sendMessage("§b共 " + this.plugin.registry().all().size() + " 个自定义附魔：");
        for (CustomEnchant enchant : this.plugin.registry().all()) {
            String state = enchant.enabled() ? "§a启用" : "§c禁用";
            sender.sendMessage(" §8· §b" + enchant.display() + " §7(" + enchant.id() + ") §8[" + enchant.target().displayName() + "] §7最高 " + Roman.of(enchant.maxLevel()) + " " + state);
            sender.sendMessage("   §8" + enchant.describe(enchant.maxLevel()));
        }
    }

    private void book(CommandSender sender, String[] args, String label) {
        ItemStack book;
        Player target;
        if (args.length < 2) {
            sender.sendMessage("§c用法: /" + label + " book <附魔> [等级] [玩家]");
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
                sender.sendMessage("§c玩家不在线: " + playerName);
                return;
            }
        } else if (sender instanceof Player) {
            Player player;
            target = player = (Player)sender;
        } else {
            sender.sendMessage("§c控制台必须指定玩家: /" + label + " book " + enchant.id() + " " + level + " <玩家>");
            return;
        }
        if ((book = this.plugin.store().createBook(enchant.id(), Math.max(1, level))) == null) {
            return;
        }
        HashMap<Integer, ItemStack> leftover = target.getInventory().addItem(new ItemStack[]{book});
        for (ItemStack rest : leftover.values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), rest);
        }
        target.sendMessage(this.plugin.message("book-received").replace("%enchant%", enchant.display()).replace("%level%", Roman.of(Math.min(level, enchant.maxLevel()))));
        if (!target.equals(sender)) {
            sender.sendMessage("§a已给予 " + target.getName() + " 附魔书 " + enchant.display());
        }
    }

    private void apply(CommandSender sender, String[] args, String label) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(this.plugin.message("player-only"));
            return;
        }
        Player player = (Player)sender;
        if (args.length < 2) {
            sender.sendMessage("§c用法: /" + label + " apply <附魔> [等级]");
            return;
        }
        CustomEnchant enchant = this.plugin.registry().get(args[1]);
        if (enchant == null) {
            sender.sendMessage(this.plugin.message("unknown-enchant").replace("%id%", args[1]));
            return;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            player.sendMessage("§c请手持要附魔的物品。");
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

