package net.yunlv.moreenchantment.listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.item.EnchantStore;
import net.yunlv.moreenchantment.util.Roman;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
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
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class ApplyListener
implements Listener {
    private static final int ANVIL_FIRST_SLOT = 0;
    private static final int ANVIL_SECOND_SLOT = 1;
    private static final int ANVIL_RESULT_SLOT = 2;
    private static final int GRINDSTONE_RESULT_SLOT = 2;
    private final MoreEnchantment plugin;

    public ApplyListener(MoreEnchantment plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();
        ItemStack first = inventory.getItem(0);
        ItemStack second = inventory.getItem(1);
        if (ApplyListener.isEmpty(first) || ApplyListener.isEmpty(second)) {
            return;
        }
        if (this.plugin.store().readBook(first) == null && this.plugin.store().readBook(second) == null) {
            return;
        }
        event.setResult(this.computeResult(first, second));
    }

    private ItemStack computeResult(ItemStack first, ItemStack second) {
        EnchantStore.BookRef bookFirst = this.plugin.store().readBook(first);
        EnchantStore.BookRef bookSecond = this.plugin.store().readBook(second);
        if (bookFirst != null && bookSecond != null) {
            return this.mergeBooks(bookFirst, bookSecond);
        }
        if (bookFirst != null) {
            return this.applyToItem(second, bookFirst);
        }
        if (bookSecond != null) {
            return this.applyToItem(first, bookSecond);
        }
        return null;
    }

    private ItemStack mergeBooks(EnchantStore.BookRef a, EnchantStore.BookRef b) {
        if (!a.id.equals(b.id)) {
            return null;
        }
        CustomEnchant enchant = this.plugin.registry().get(a.id);
        if (enchant == null || !enchant.enabled()) {
            return null;
        }
        int base = Math.max(a.level, b.level);
        if (base >= enchant.maxLevel()) {
            return null;
        }
        return this.plugin.store().createBook(enchant.id(), Math.min(enchant.maxLevel(), base + 1));
    }

    private ItemStack applyToItem(ItemStack item, EnchantStore.BookRef book) {
        CustomEnchant enchant = this.plugin.registry().get(book.id);
        if (enchant == null || !enchant.enabled()) {
            return null;
        }
        if (!enchant.target().accepts(item)) {
            return null;
        }
        int current = this.plugin.store().level(item, enchant.id());
        if (current >= enchant.maxLevel()) {
            return null;
        }
        int newLevel = Math.min(enchant.maxLevel(), Math.max(book.level, current + 1));
        if (newLevel <= current) {
            return null;
        }
        ItemStack result = item.clone();
        if (!this.plugin.store().setLevel(result, enchant.id(), newLevel)) {
            return null;
        }
        return result;
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onInventoryClick(InventoryClickEvent event) {
        HumanEntity humanEntity = event.getWhoClicked();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        Inventory top = event.getView().getTopInventory();
        if (event.getClickedInventory() != top) {
            return;
        }
        if (top instanceof AnvilInventory) {
            AnvilInventory anvil = (AnvilInventory)top;
            this.handleAnvilTake(event, player, anvil);
        } else if (top instanceof GrindstoneInventory) {
            GrindstoneInventory grindstone = (GrindstoneInventory)top;
            this.handleGrindstone(event, player, grindstone);
        }
    }

    private void handleAnvilTake(InventoryClickEvent event, Player player, AnvilInventory inventory) {
        if (event.getRawSlot() != 2) {
            return;
        }
        ItemStack first = inventory.getItem(0);
        ItemStack second = inventory.getItem(1);
        if (this.plugin.store().readBook(first) == null && this.plugin.store().readBook(second) == null) {
            return;
        }
        event.setCancelled(true);
        ItemStack result = inventory.getItem(2);
        if (ApplyListener.isEmpty(result)) {
            result = this.computeResult(first, second);
        }
        if (ApplyListener.isEmpty(result)) {
            player.sendMessage(this.explainFailure(first, second));
            return;
        }
        int cost = Math.max(0, this.plugin.integer("settings.anvil-level-cost", 0));
        if (cost > 0 && player.getLevel() < cost) {
            player.sendMessage("§c经验等级不足：本次应用需要 " + cost + " 级。");
            return;
        }
        if (!event.isShiftClick() && !ApplyListener.isEmpty(event.getCursor())) {
            player.sendMessage("§c请先清空光标上的物品再取结果。");
            return;
        }
        if (cost > 0) {
            player.giveExpLevels(-cost);
        }
        this.deliver(player, result, event.isShiftClick(), event);
        inventory.setItem(0, null);
        inventory.setItem(1, null);
        inventory.setItem(2, null);
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.1f);
    }

    private void handleGrindstone(InventoryClickEvent event, Player player, GrindstoneInventory inventory) {
        if (event.getRawSlot() != 2) {
            return;
        }
        if (!this.plugin.flag("settings.grindstone-support", true)) {
            return;
        }
        ItemStack input = inventory.getItem(0);
        Map<String, Integer> data = this.plugin.store().read(input);
        if (data.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        if (!event.isShiftClick() && !ApplyListener.isEmpty(event.getCursor())) {
            player.sendMessage("§c请先清空光标上的物品再取结果。");
            return;
        }
        ItemStack cleaned = input.clone();
        this.plugin.store().clear(cleaned);
        this.stripVanillaEnchants(cleaned);
        boolean returnBooks = this.plugin.flag("settings.grindstone-returns-books", true);
        if (returnBooks) {
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                ItemStack book = this.plugin.store().createBook(entry.getKey(), entry.getValue());
                if (book == null) continue;
                HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{book});
                for (ItemStack rest : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), rest);
                }
            }
        }
        this.deliver(player, cleaned, event.isShiftClick(), event);
        inventory.setItem(0, null);
        inventory.setItem(1, null);
        inventory.setItem(2, null);
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.BLOCK_GRINDSTONE_USE, 0.8f, 1.0f);
        player.sendMessage(returnBooks ? "§7已剥离自定义附魔，附魔书已返还。" : "§7已剥离自定义附魔。");
    }

    private void stripVanillaEnchants(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        for (Map.Entry<Enchantment, Integer> entry : new ArrayList<Map.Entry<Enchantment, Integer>>(meta.getEnchants().entrySet())) {
            meta.removeEnchant((Enchantment)entry.getKey());
        }
        if (meta instanceof EnchantmentStorageMeta) {
            EnchantmentStorageMeta storage = (EnchantmentStorageMeta)meta;
            for (Map.Entry<Enchantment, Integer> entry : new ArrayList<Map.Entry<Enchantment, Integer>>(storage.getStoredEnchants().entrySet())) {
                storage.removeStoredEnchant((Enchantment)entry.getKey());
            }
        }
        item.setItemMeta(meta);
    }

    private void deliver(Player player, ItemStack item, boolean shiftClick, InventoryClickEvent event) {
        if (shiftClick) {
            HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{item});
            for (ItemStack rest : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        } else {
            event.setCursor(item);
        }
    }

    private String explainFailure(ItemStack first, ItemStack second) {
        CustomEnchant enchant;
        EnchantStore.BookRef a = this.plugin.store().readBook(first);
        EnchantStore.BookRef b = this.plugin.store().readBook(second);
        if (a != null && b != null) {
            return a.id.equals(b.id) ? this.plugin.message("max-level").replace("%enchant%", a.id) : "§c两本书的附魔种类不同，不能合并。";
        }
        EnchantStore.BookRef book = a != null ? a : b;
        ItemStack item = a != null ? second : first;
        CustomEnchant customEnchant = enchant = book == null ? null : this.plugin.registry().get(book.id);
        if (enchant == null) {
            return this.plugin.message("unknown-enchant").replace("%id%", book == null ? "?" : book.id);
        }
        if (!enchant.target().accepts(item)) {
            return this.plugin.message("invalid-target").replace("%enchant%", enchant.display());
        }
        return this.plugin.message("max-level").replace("%enchant%", enchant.display());
    }

    private static boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR || item.getAmount() <= 0;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=false)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!player.isSneaking()) {
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        EnchantStore.BookRef book = this.plugin.store().readBook(hand);
        if (book == null) {
            return;
        }
        ItemStack target = player.getInventory().getItemInOffHand();
        if (ApplyListener.isEmpty(target)) {
            return;
        }
        CustomEnchant enchant = this.plugin.registry().get(book.id);
        if (enchant == null || !enchant.enabled()) {
            return;
        }
        event.setCancelled(true);
        if (!enchant.target().accepts(target)) {
            player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
            return;
        }
        int current = this.plugin.store().level(target, enchant.id());
        if (current >= enchant.maxLevel()) {
            player.sendMessage(this.plugin.message("max-level").replace("%enchant%", enchant.display()));
            return;
        }
        int newLevel = Math.min(enchant.maxLevel(), Math.max(book.level, current + 1));
        if (newLevel <= current) {
            player.sendMessage(this.plugin.message("not-upgraded").replace("%enchant%", enchant.display()));
            return;
        }
        if (!this.plugin.store().setLevel(target, enchant.id(), newLevel)) {
            player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
            return;
        }
        player.getInventory().setItemInOffHand(target);
        if (this.plugin.flag("settings.consume-book-on-interact", true)) {
            ItemStack newHand = hand.clone();
            newHand.setAmount(newHand.getAmount() - 1);
            player.getInventory().setItemInMainHand(newHand.getAmount() > 0 ? newHand : new ItemStack(Material.AIR));
        }
        player.sendMessage(this.plugin.message("applied").replace("%enchant%", enchant.display()).replace("%level%", Roman.of(newLevel)));
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.2f);
    }
}

