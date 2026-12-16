/*
 * Decompiled with CFR 0.152.
 */
package net.yunlv.moreenchantment.util;

public final class Roman {
    private static final String[] NUMERALS = new String[]{"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII", "XIII", "XIV", "XV"};

    private Roman() {
    }

    public static String of(int level) {
        if (level >= 0 && level < NUMERALS.length) {
            return NUMERALS[level];
        }
        return String.valueOf(level);
    }
}

