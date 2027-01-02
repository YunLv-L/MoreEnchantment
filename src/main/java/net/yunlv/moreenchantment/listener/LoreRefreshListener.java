package net.yunlv.moreenchantment.listener;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.util.LoreRefresher;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class LoreRefreshListener implements Listener {
   private final MoreEnchantment plugin;

   public LoreRefreshListener(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onJoin(PlayerJoinEvent event) {
      if (this.plugin.flag("settings.refresh-lore-on-join", true)) {
         Player player = event.getPlayer();
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (player.isOnline()) {
               LoreRefresher refresher = new LoreRefresher(this.plugin);
               int count = refresher.refresh(player);
               if (count > 0) {
                  this.plugin.getLogger().info("刷新了 " + player.getName() + " 的 " + count + " 件附魔物品 lore。");
               }
            }
         }, 2L);
      }
   }
}
