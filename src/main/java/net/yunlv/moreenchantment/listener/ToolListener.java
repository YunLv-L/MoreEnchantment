/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.GameMode
 *  org.bukkit.block.Block
 *  org.bukkit.block.Container
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.MiningPipeline;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

public final class ToolListener
implements Listener {
    private static final List<String> TOOL_ENCHANTS = List.of("chainmine", "autosmelt", "telepathy", "fortune");
    private final MoreEnchantment plugin;

    public ToolListener(MoreEnchantment plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        CustomEnchant chain;
        if (MiningPipeline.busy()) {
            return;
        }
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        Block block = event.getBlock();
        if (block.getState() instanceof Container) {
            return;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        Map<String, Integer> data = this.plugin.store().read(tool);
        if (data.isEmpty()) {
            return;
        }
        boolean takeover = false;
        for (String id : TOOL_ENCHANTS) {
            if (!data.containsKey(id)) continue;
            takeover = true;
            break;
        }
        if (!takeover) {
            return;
        }
        List<ItemStack> drops = new ArrayList<ItemStack>();
        if (event.isDropItems()) {
            drops.addAll(block.getDrops(tool, (Entity)player));
        }
        event.setDropItems(false);
        int chainLevel = data.getOrDefault("chainmine", 0);
        if (chainLevel > 0 && (chain = this.plugin.registry().get("chainmine")) != null && chain.enabled()) {
            ArrayList<ItemStack> extra = new ArrayList<ItemStack>();
            chain.onBlockBreak(player, block, chainLevel, extra);
            drops.addAll(extra);
        }
        drops = this.modify(player, block, data, drops);
        this.distribute(player, block, data, drops);
    }

    private List<ItemStack> modify(Player player, Block block, Map<String, Integer> data, List<ItemStack> drops) {
        LinkedHashMap<String, Integer> ordered = new LinkedHashMap<String, Integer>(data);
        List<ItemStack> current = drops;
        for (Map.Entry entry : ordered.entrySet()) {
            CustomEnchant enchant = this.plugin.registry().get((String)entry.getKey());
            if (enchant == null || !enchant.enabled()) continue;
            current = enchant.modifyDrops(player, block, (Integer)entry.getValue(), current);
        }
        return current;
    }

    private void distribute(Player player, Block block, Map<String, Integer> data, List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return;
        }
        boolean telepathy = data.containsKey("telepathy");
        for (ItemStack drop : drops) {
            if (drop == null || drop.getType().isAir() || drop.getAmount() <= 0) continue;
            if (telepathy) {
                HashMap leftover = player.getInventory().addItem(new ItemStack[]{drop});
                for (ItemStack rest : leftover.values()) {
                    block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), rest);
                }
                continue;
            }
            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), drop);
        }
    }
}

