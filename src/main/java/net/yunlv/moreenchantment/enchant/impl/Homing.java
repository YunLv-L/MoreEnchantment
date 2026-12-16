/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Player
 */
package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;

public final class Homing
extends CustomEnchant {
    public Homing(MoreEnchantment plugin) {
        super(plugin, "homing", "\u8ffd\u8e2a\u7bad", EnchantTarget.BOW, 3);
    }

    @Override
    public String describe(int level) {
        return "\u7bad\u77e2\u81ea\u52a8\u8ffd\u8e2a " + this.integer("range", 14) + " \u683c\u5185\u6700\u8fd1\u7684\u76ee\u6807\uff08\u8f6c\u5411\u5f3a\u5ea6 " + Math.round(Math.min(0.35, this.num("turn-per-level", 0.06) * (double)level) * 100.0) + "%\uff09";
    }

    @Override
    public void onArrowLaunch(Player shooter, Arrow arrow, int level) {
        this.plugin.homingArrows().track(arrow, shooter, level, this.num("turn-per-level", 0.06), this.integer("range", 14));
    }
}

