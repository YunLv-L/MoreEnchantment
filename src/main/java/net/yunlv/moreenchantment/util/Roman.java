package net.yunlv.moreenchantment.util;

public final class Roman {
   private static final String[] NUMERALS = new String[]{"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII", "XIII", "XIV", "XV"};

   private Roman() {
   }

   public static String of(int level) {
      return level >= 0 && level < NUMERALS.length ? NUMERALS[level] : String.valueOf(level);
   }
}
