/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class FortunePlus
extends CustomEnchant {
    public FortunePlus(MoreEnchantment plugin) {
        super(plugin, "fortune", "\u5e78\u8fd0\u77ff\u5de5", EnchantTarget.TOOL, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(1.0, this.num("chance-per-level", 0.1) * (double)level);
        return "\u6bcf\u4efd\u6389\u843d\u7269\u6709 " + Math.round(chance * 100.0) + "% \u6982\u7387\u7ffb\u500d";
    }

    @Override
    public List<ItemStack> modifyDrops(Player player, Block block, int level, List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return drops;
        }
        double chance = Math.min(1.0, this.num("chance-per-level", 0.1) * (double)level);
        ArrayList<ItemStack> result = new ArrayList<ItemStack>(drops.size() * 2);
        for (ItemStack drop : drops) {
            result.add(drop);
            if (!(ThreadLocalRandom.current().nextDouble() < chance)) continue;
            result.add(drop.clone());
        }
        return result;
    }
}

