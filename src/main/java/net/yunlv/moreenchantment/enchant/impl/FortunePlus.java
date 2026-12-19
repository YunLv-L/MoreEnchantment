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
        super(plugin, "fortune", "幸运矿工", EnchantTarget.TOOL, 3);
    }

    @Override
    public String describe(int level) {
        double chance = Math.min(1.0, this.num("chance-per-level", 0.1) * (double)level);
        return "每份掉落物有 " + Math.round(chance * 100.0) + "% 概率翻倍";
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

