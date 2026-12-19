package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;

public final class Telepathy
extends CustomEnchant {
    public Telepathy(MoreEnchantment plugin) {
        super(plugin, "telepathy", "心灵感应", EnchantTarget.TOOL, 1);
    }

    @Override
    public String describe(int level) {
        return "方块掉落物直接进入背包，背包满时掉落原地";
    }
}

