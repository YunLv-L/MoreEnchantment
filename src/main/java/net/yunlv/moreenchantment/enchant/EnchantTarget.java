/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.enchant;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum EnchantTarget {
    WEAPON,
    TOOL,
    ARMOR,
    BOW,
    ANY;


    public boolean accepts(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        Material material = item.getType();
        String name = material.name();
        return switch (this) {
            default -> throw new IncompatibleClassChangeError();
            case ANY -> true;
            case WEAPON -> {
                if (name.endsWith("_SWORD") || name.endsWith("_AXE")) {
                    yield true;
                }
                yield false;
            }
            case TOOL -> {
                if (name.endsWith("_PICKAXE") || name.endsWith("_AXE") || name.endsWith("_SHOVEL") || name.endsWith("_HOE")) {
                    yield true;
                }
                yield false;
            }
            case ARMOR -> {
                if (name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS") || material == Material.ELYTRA) {
                    yield true;
                }
                yield false;
            }
            case BOW -> material == Material.BOW || material == Material.CROSSBOW;
        };
    }

    public String displayName() {
        return switch (this) {
            default -> throw new IncompatibleClassChangeError();
            case WEAPON -> "\u6b66\u5668";
            case TOOL -> "\u5de5\u5177";
            case ARMOR -> "\u62a4\u7532";
            case BOW -> "\u5f13\u5f29";
            case ANY -> "\u4efb\u610f";
        };
    }
}

