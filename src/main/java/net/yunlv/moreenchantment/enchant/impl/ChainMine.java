/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.MiningPipeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ChainMine
extends CustomEnchant {
    public ChainMine(MoreEnchantment plugin) {
        super(plugin, "chainmine", "\u8fde\u9501\u6316\u6398", EnchantTarget.TOOL, 3);
    }

    @Override
    public String describe(int level) {
        int perLevel = this.integer("blocks-per-level", 8);
        int max = Math.min(this.integer("max-blocks", 48), perLevel * level);
        return "\u7834\u574f\u77ff\u77f3/\u539f\u6728\u65f6\u8fde\u5e26\u7834\u574f " + max + " \u4e2a\u76f8\u90bb\u540c\u79cd\u65b9\u5757";
    }

    @Override
    public void onBlockBreak(Player player, Block block, int level, List<ItemStack> extraDrops) {
        Material material = block.getType();
        if (!this.chainable(material)) {
            return;
        }
        int limit = Math.min(this.integer("max-blocks", 48), this.integer("blocks-per-level", 8) * level);
        Location origin = block.getLocation();
        ItemStack tool = player.getInventory().getItemInMainHand();
        HashSet<Block> visited = new HashSet<Block>();
        ArrayList<Block> queue = new ArrayList<Block>();
        visited.add(block);
        queue.add(block);
        int broken = 0;
        block0: while (!queue.isEmpty() && broken < limit) {
            Block current = (Block)queue.remove(queue.size() - 1);
            for (Block neighbour : this.neighbours(current)) {
                if (neighbour.getType() != material || visited.contains(neighbour)) continue;
                visited.add(neighbour);
                if (neighbour.getLocation().distanceSquared(origin) > 36.0) continue;
                extraDrops.addAll(MiningPipeline.breakBlock(player, neighbour, tool));
                if (++broken >= limit) continue block0;
                queue.add(neighbour);
            }
        }
    }

    private boolean chainable(Material material) {
        if (!this.flag("only-ore-and-wood", true)) {
            return true;
        }
        String name = material.name();
        return name.endsWith("_ORE") || name.equals("ANCIENT_DEBRIS") || name.endsWith("_LOG") || name.endsWith("_WOOD");
    }

    private List<Block> neighbours(Block block) {
        ArrayList<Block> list = new ArrayList<Block>(6);
        list.add(block.getRelative(1, 0, 0));
        list.add(block.getRelative(-1, 0, 0));
        list.add(block.getRelative(0, 1, 0));
        list.add(block.getRelative(0, -1, 0));
        list.add(block.getRelative(0, 0, 1));
        list.add(block.getRelative(0, 0, -1));
        return list;
    }
}

