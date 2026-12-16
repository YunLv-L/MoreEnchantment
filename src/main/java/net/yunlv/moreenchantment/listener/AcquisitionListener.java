/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.AbstractVillager
 *  org.bukkit.entity.Villager
 *  org.bukkit.entity.Villager$Profession
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.enchantment.EnchantItemEvent
 *  org.bukkit.event.entity.VillagerAcquireTradeEvent
 *  org.bukkit.event.world.LootGenerateEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.MerchantRecipe
 */
package net.yunlv.moreenchantment.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import org.bukkit.Material;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;

public final class AcquisitionListener
implements Listener {
    private final MoreEnchantment plugin;

    public AcquisitionListener(MoreEnchantment plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onEnchantItem(EnchantItemEvent event) {
        if (!this.plugin.flag("sources.enchanting-table.enabled", true)) {
            return;
        }
        ItemStack item = event.getItem();
        List<CustomEnchant> pool = this.plugin.registry().forItem(item);
        if (pool.isEmpty()) {
            return;
        }
        double chance = this.plugin.num("sources.enchanting-table.chance", 0.25);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        CustomEnchant enchant = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        int maxLevel = Math.max(1, Math.min(this.plugin.integer("sources.enchanting-table.max-level", 1), enchant.maxLevel()));
        int level = 1 + ThreadLocalRandom.current().nextInt(maxLevel);
        this.plugin.store().apply(item, enchant.id(), level);
    }

    @EventHandler(priority=EventPriority.NORMAL)
    public void onVillagerTrade(VillagerAcquireTradeEvent event) {
        if (!this.plugin.flag("sources.villager-trade.enabled", true)) {
            return;
        }
        AbstractVillager abstractVillager = event.getEntity();
        if (!(abstractVillager instanceof Villager)) {
            return;
        }
        Villager villager = (Villager)abstractVillager;
        if (villager.getProfession() != Villager.Profession.LIBRARIAN) {
            return;
        }
        double chance = this.plugin.num("sources.villager-trade.chance", 0.2);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        List<CustomEnchant> pool = this.plugin.registry().enabled();
        if (pool.isEmpty()) {
            return;
        }
        CustomEnchant enchant = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        int level = 1 + ThreadLocalRandom.current().nextInt(Math.max(1, Math.min(2, enchant.maxLevel())));
        ItemStack book = this.plugin.store().createBook(enchant.id(), level);
        if (book == null) {
            return;
        }
        int min = Math.max(1, this.plugin.integer("sources.villager-trade.min-price", 8));
        int max = Math.max(min, this.plugin.integer("sources.villager-trade.max-price", 32));
        int price = min + ThreadLocalRandom.current().nextInt(max - min + 1);
        MerchantRecipe recipe = new MerchantRecipe(book, 4);
        recipe.addIngredient(new ItemStack(Material.EMERALD, price));
        event.setRecipe(recipe);
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onLootGenerate(LootGenerateEvent event) {
        if (!this.plugin.flag("sources.chest-loot.enabled", true)) {
            return;
        }
        double chance = this.plugin.num("sources.chest-loot.chance", 0.1);
        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }
        List<CustomEnchant> pool = this.plugin.registry().enabled();
        if (pool.isEmpty()) {
            return;
        }
        CustomEnchant enchant = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        int level = 1 + ThreadLocalRandom.current().nextInt(Math.max(1, Math.min(2, enchant.maxLevel())));
        ItemStack book = this.plugin.store().createBook(enchant.id(), level);
        if (book == null) {
            return;
        }
        ArrayList<ItemStack> loot = new ArrayList<ItemStack>(event.getLoot());
        loot.add(book);
        event.setLoot(loot);
    }
}

