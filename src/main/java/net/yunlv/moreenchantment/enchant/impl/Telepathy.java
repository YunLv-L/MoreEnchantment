/*
 * Decompiled with CFR 0.152.
 */
package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;

public final class Telepathy
extends CustomEnchant {
    public Telepathy(MoreEnchantment plugin) {
        super(plugin, "telepathy", "\u5fc3\u7075\u611f\u5e94", EnchantTarget.TOOL, 1);
    }

    @Override
    public String describe(int level) {
        return "\u65b9\u5757\u6389\u843d\u7269\u76f4\u63a5\u8fdb\u5165\u80cc\u5305\uff0c\u80cc\u5305\u6ee1\u65f6\u6389\u843d\u539f\u5730";
    }
}

