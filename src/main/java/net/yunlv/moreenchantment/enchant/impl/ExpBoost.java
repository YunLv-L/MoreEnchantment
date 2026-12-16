/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerExpChangeEvent
 */
package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerExpChangeEvent;

public final class ExpBoost
extends CustomEnchant {
    public ExpBoost(MoreEnchantment plugin) {
        super(plugin, "expboost", "\u7ecf\u9a8c\u52a0\u6210", EnchantTarget.TOOL, 3);
    }

    @Override
    public String describe(int level) {
        return "\u83b7\u5f97\u7684\u7ecf\u9a8c +" + Math.round(this.num("percent-per-level", 0.2) * (double)level * 100.0) + "%";
    }

    @Override
    public void onExpGain(Player player, int level, PlayerExpChangeEvent event) {
        int amount = event.getAmount();
        if (amount <= 0) {
            return;
        }
        int bonus = (int)Math.round((double)amount * this.num("percent-per-level", 0.2) * (double)level);
        if (bonus > 0) {
            event.setAmount(amount + bonus);
        }
    }
}

