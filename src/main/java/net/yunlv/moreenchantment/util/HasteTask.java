package net.yunlv.moreenchantment.util;

import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.impl.Haste;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

public final class HasteTask implements Runnable {
   private final MoreEnchantment plugin;
   private BukkitTask task;

   public HasteTask(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   public void start() {
      this.stop();
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this, 20L, 40L);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
         this.task = null;
      }
   }

   @Override
   public void run() {
      PotionEffectType haste = Compat.potion("HASTE", "FAST_DIGGING");
      if (haste != null) {
         CustomEnchant enchant = this.plugin.registry().get("haste");
         if (enchant != null && enchant.enabled() && enchant instanceof Haste hasteEnchant) {
            for (Player player : Bukkit.getOnlinePlayers()) {
               ItemStack hand = player.getInventory().getItemInMainHand();
               Map<String, Integer> data = this.plugin.store().read(hand);
               int level = data.getOrDefault("haste", 0);
               if (level > 0) {
                  int amplifier = hasteEnchant.amplifier(level);
                  PotionEffect current = player.getPotionEffect(haste);
                  if (current == null || current.getAmplifier() < amplifier) {
                     player.addPotionEffect(new PotionEffect(haste, hasteEnchant.durationTicks(), amplifier, true, false, false));
                  }
               }
            }
         }
      }
   }
}
