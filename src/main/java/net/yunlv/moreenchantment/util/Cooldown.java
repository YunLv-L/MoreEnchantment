package net.yunlv.moreenchantment.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Cooldown {
   private final Map<String, Long> expiry = new ConcurrentHashMap<>();

   public Cooldown() {
   }

   public boolean tryUse(UUID player, String key, long cooldownSeconds) {
      if (cooldownSeconds <= 0L) {
         return true;
      } else {
         long now = System.currentTimeMillis();
         String id = player + ":" + key;
         Long until = this.expiry.get(id);
         if (until != null && until > now) {
            return false;
         } else {
            this.expiry.put(id, now + cooldownSeconds * 1000L);
            return true;
         }
      }
   }

   public long remainingSeconds(UUID player, String key) {
      Long until = this.expiry.get(player + ":" + key);
      return until == null ? 0L : Math.max(0L, (until - System.currentTimeMillis()) / 1000L);
   }

   public void clear() {
      this.expiry.clear();
   }
}
