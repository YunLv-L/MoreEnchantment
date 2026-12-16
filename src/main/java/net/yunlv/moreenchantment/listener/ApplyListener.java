/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Sound
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.PrepareAnvilEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.AnvilInventory
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.listener;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.item.EnchantStore;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;

public final class ApplyListener
implements Listener {
    private final MoreEnchantment plugin;

    public ApplyListener(MoreEnchantment plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();
        ItemStack target = inventory.getItem(0);
        ItemStack bookItem = inventory.getItem(1);
        if (target == null || target.getType().isAir() || bookItem == null) {
            return;
        }
        EnchantStore.BookRef book = this.plugin.store().readBook(bookItem);
        if (book == null) {
            return;
        }
        CustomEnchant enchant = this.plugin.registry().get(book.id);
        if (enchant == null || !enchant.enabled()) {
            return;
        }
        EnchantStore.BookRef baseBook = this.plugin.store().readBook(target);
        if (baseBook != null) {
            if (!baseBook.id.equals(enchant.id()) || baseBook.level >= enchant.maxLevel()) {
                event.setResult(null);
                return;
            }
            int level = Math.min(enchant.maxLevel(), baseBook.level + 1);
            event.setResult(this.plugin.store().createBook(enchant.id(), level));
            return;
        }
        if (!enchant.target().accepts(target)) {
            event.setResult(null);
            return;
        }
        int current = this.plugin.store().level(target, enchant.id());
        if (current >= enchant.maxLevel()) {
            event.setResult(null);
            return;
        }
        int newLevel = Math.min(enchant.maxLevel(), current + 1);
        ItemStack result = target.clone();
        if (!this.plugin.store().apply(result, enchant.id(), newLevel)) {
            return;
        }
        event.setResult(result);
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().name().startsWith("RIGHT_CLICK")) {
            return;
        }
        Player player = event.getPlayer();
        if (!player.isSneaking()) {
            return;
        }
        EnchantStore.BookRef book = this.plugin.store().readBook(player.getInventory().getItemInMainHand());
        if (book == null) {
            return;
        }
        ItemStack target = player.getInventory().getItemInOffHand();
        if (target == null || target.getType().isAir()) {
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
        int newLevel = Math.min(enchant.maxLevel(), current + 1);
        if (!this.plugin.store().apply(target, enchant.id(), newLevel)) {
            player.sendMessage(this.plugin.message("invalid-target").replace("%enchant%", enchant.display()));
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (this.plugin.flag("settings.consume-book-on-interact", true)) {
            hand.setAmount(hand.getAmount() - 1);
        }
        player.sendMessage(this.plugin.message("applied").replace("%enchant%", enchant.display()).replace("%level%", String.valueOf(newLevel)));
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.2f);
    }
}

