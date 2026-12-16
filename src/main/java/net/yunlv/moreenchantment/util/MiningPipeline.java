/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.util;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

public final class MiningPipeline {
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private MiningPipeline() {
    }

    public static boolean busy() {
        return DEPTH.get() > 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<ItemStack> breakBlock(Player player, Block block, ItemStack tool) {
        DEPTH.set(DEPTH.get() + 1);
        try {
            BlockBreakEvent event = new BlockBreakEvent(block, player);
            Bukkit.getPluginManager().callEvent((Event)event);
            if (event.isCancelled()) {
                ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
                return arrayList;
            }
            ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
            if (event.isDropItems() && player.getGameMode() != GameMode.CREATIVE) {
                drops.addAll(block.getDrops(tool, (Entity)player));
            }
            block.setType(Material.AIR, true);
            ArrayList<ItemStack> arrayList = drops;
            return arrayList;
        }
        finally {
            DEPTH.set(DEPTH.get() - 1);
        }
    }
}

