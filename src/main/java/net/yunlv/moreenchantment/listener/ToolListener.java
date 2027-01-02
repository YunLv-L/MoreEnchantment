package net.yunlv.moreenchantment.listener;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.MiningPipeline;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;

public final class ToolListener implements Listener {
   private static final List<String> TOOL_ENCHANTS = List.of("chainmine", "autosmelt", "telepathy", "fortune");
   private final MoreEnchantment plugin;

   public ToolListener(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onItemDamage(PlayerItemDamageEvent event) {
      ItemStack item = event.getItem();
      if (item != null && !item.getType().isAir()) {
         Map<String, Integer> data = this.plugin.store().read(item);
         if (!data.isEmpty()) {
            for (Entry<String, Integer> entry : data.entrySet()) {
               CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
               if (enchant != null && enchant.enabled()) {
                  enchant.onItemDamage(event.getPlayer(), entry.getValue(), event);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockBreak(BlockBreakEvent event) {
      if (!MiningPipeline.busy()) {
         Player player = event.getPlayer();
         if (player.getGameMode() != GameMode.CREATIVE) {
            Block block = event.getBlock();
            if (!(block.getState() instanceof Container)) {
               ItemStack tool = player.getInventory().getItemInMainHand();
               Map<String, Integer> data = this.plugin.store().read(tool);
               if (!data.isEmpty()) {
                  boolean takeover = false;

                  for (String id : TOOL_ENCHANTS) {
                     if (data.containsKey(id)) {
                        takeover = true;
                        break;
                     }
                  }

                  if (takeover) {
                     List<ItemStack> drops = new ArrayList<>();
                     if (event.isDropItems()) {
                        drops.addAll(block.getDrops(tool, player));
                     }

                     event.setDropItems(false);
                     int chainLevel = data.getOrDefault("chainmine", 0);
                     if (chainLevel > 0) {
                        CustomEnchant chain = this.plugin.registry().get("chainmine");
                        if (chain != null && chain.enabled()) {
                           List<ItemStack> extra = new ArrayList<>();
                           chain.onBlockBreak(player, block, chainLevel, extra);
                           drops.addAll(extra);
                        }
                     }

                     drops = this.modify(player, block, data, drops);
                     this.distribute(player, block, data, drops);
                  }
               }
            }
         }
      }
   }

   private List<ItemStack> modify(Player player, Block block, Map<String, Integer> data, List<ItemStack> drops) {
      Map<String, Integer> ordered = new LinkedHashMap<>(data);
      List<ItemStack> current = drops;

      for (Entry<String, Integer> entry : ordered.entrySet()) {
         CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
         if (enchant != null && enchant.enabled()) {
            current = enchant.modifyDrops(player, block, entry.getValue(), current);
         }
      }

      return current;
   }

   private void distribute(Player player, Block block, Map<String, Integer> data, List<ItemStack> drops) {
      if (!drops.isEmpty()) {
         boolean telepathy = data.containsKey("telepathy");

         for (ItemStack drop : drops) {
            if (drop != null && !drop.getType().isAir() && drop.getAmount() > 0) {
               if (telepathy) {
                  Map<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{drop});

                  for (ItemStack rest : leftover.values()) {
                     block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), rest);
                  }
               } else {
                  block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), drop);
               }
            }
         }
      }
   }
}
