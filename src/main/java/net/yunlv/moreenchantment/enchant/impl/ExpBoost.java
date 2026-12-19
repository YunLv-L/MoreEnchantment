package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerExpChangeEvent;

public final class ExpBoost
extends CustomEnchant {
    public ExpBoost(MoreEnchantment plugin) {
        super(plugin, "expboost", "经验加成", EnchantTarget.TOOL, 3);
    }

    @Override
    public String describe(int level) {
        return "获得的经验 +" + Math.round(this.num("percent-per-level", 0.2) * (double)level * 100.0) + "%";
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

