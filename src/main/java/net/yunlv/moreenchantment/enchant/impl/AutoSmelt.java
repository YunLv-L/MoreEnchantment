/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.FurnaceRecipe
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.Recipe
 */
package net.yunlv.moreenchantment.enchant.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

public final class AutoSmelt
extends CustomEnchant {
    private Map<Material, ItemStack> recipes;

    public AutoSmelt(MoreEnchantment plugin) {
        super(plugin, "autosmelt", "\u81ea\u52a8\u7194\u70bc", EnchantTarget.TOOL, 1);
    }

    @Override
    public String describe(int level) {
        return "\u65b9\u5757\u6389\u843d\u7269\u81ea\u52a8\u6309\u7194\u7089\u914d\u65b9\u7194\u70bc\uff08\u5982\u94c1\u77ff\u2192\u94c1\u952d\u3001\u539f\u6728\u2192\u6728\u70ad\uff09";
    }

    @Override
    public List<ItemStack> modifyDrops(Player player, Block block, int level, List<ItemStack> drops) {
        if (drops.isEmpty()) {
            return drops;
        }
        Map<Material, ItemStack> table = this.table();
        ArrayList<ItemStack> result = new ArrayList<ItemStack>(drops.size());
        for (ItemStack drop : drops) {
            ItemStack smelted = table.get(drop.getType());
            if (smelted == null) {
                result.add(drop);
                continue;
            }
            ItemStack copy = smelted.clone();
            copy.setAmount(drop.getAmount());
            result.add(copy);
        }
        return result;
    }

    private Map<Material, ItemStack> table() {
        if (this.recipes != null) {
            return this.recipes;
        }
        HashMap<Material, ItemStack> map = new HashMap<Material, ItemStack>();
        Iterator iterator = Bukkit.recipeIterator();
        while (iterator.hasNext()) {
            ItemStack output;
            FurnaceRecipe furnace;
            ItemStack input;
            Recipe recipe = (Recipe)iterator.next();
            if (!(recipe instanceof FurnaceRecipe) || (input = (furnace = (FurnaceRecipe)recipe).getInput()) == null || input.getType() == Material.AIR || (output = furnace.getResult()).getType() == input.getType()) continue;
            map.putIfAbsent(input.getType(), output);
        }
        this.recipes = map;
        return map;
    }
}

