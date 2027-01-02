package net.yunlv.moreenchantment.listener;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.util.FallTracker;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.inventory.ItemStack;

public final class CombatListener implements Listener {
   private final MoreEnchantment plugin;

   public CombatListener(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onAttack(EntityDamageByEntityEvent event) {
      if (!(event.getDamager() instanceof Player attacker) || this.plugin.internalDamage()) {
         return;
      }

      if (event.getEntity() instanceof LivingEntity victim) {
         ItemStack var10 = attacker.getInventory().getItemInMainHand();
         Map<String, Integer> data = this.plugin.store().read(var10);

         for (Entry<String, Integer> entry : data.entrySet()) {
            CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
            if (enchant != null && enchant.enabled()) {
               enchant.onAttack(attacker, victim, entry.getValue(), event);
            }
         }

         FallTracker.clear(attacker);
         return;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onDamaged(EntityDamageEvent event) {
      if (!event.isCancelled()) {
         if (event.getEntity() instanceof Player victim) {
            Map<String, Integer> data = new LinkedHashMap<>(
               this.plugin.store().armourLevels(victim.getInventory().getArmorContents())
            );
            this.mergeHand(data, victim.getInventory().getItemInMainHand());
            this.mergeHand(data, victim.getInventory().getItemInOffHand());

            for (Entry<String, Integer> entry : data.entrySet()) {
               if (event.isCancelled()) {
                  return;
               }

               CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
               if (enchant != null && enchant.enabled()) {
                  enchant.onDamaged(victim, entry.getValue(), event);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onArrowLaunch(ProjectileLaunchEvent event) {
      if (event.getEntity().getType() == EntityType.TRIDENT) {
         return;
      }

      if (event.getEntity() instanceof Arrow arrow) {
         if (arrow.getShooter() instanceof Player shooter) {
            ItemStack var10 = shooter.getInventory().getItemInMainHand();
            Map<String, Integer> data = this.plugin.store().read(var10);
            if (!data.isEmpty()) {
               this.plugin.store().write(arrow, data);

               for (Entry<String, Integer> entry : data.entrySet()) {
                  CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
                  if (enchant != null && enchant.enabled()) {
                     enchant.onArrowLaunch(shooter, arrow, entry.getValue());
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onArrowHit(EntityDamageByEntityEvent event) {
      if (event.getDamager().getType() == EntityType.TRIDENT) {
         return;
      }

      if (event.getDamager() instanceof Arrow arrow) {
         if (event.getEntity() instanceof LivingEntity victim) {
            if (arrow.getShooter() instanceof Player shooter) {
               Map<String, Integer> data = this.plugin.store().read(arrow);
               if (data.isEmpty()) {
                  data = this.plugin.store().read(shooter.getInventory().getItemInMainHand());
               }

               for (Entry<String, Integer> entry : data.entrySet()) {
                  CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
                  if (enchant != null && enchant.enabled()) {
                     enchant.onArrowHit(shooter, arrow, victim, entry.getValue(), event);
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTridentLaunch(ProjectileLaunchEvent event) {
      if (!(event.getEntity() instanceof Trident trident) || !(trident.getShooter() instanceof Player thrower)) {
         return;
      }

      Map<String, Integer> data = this.plugin.store().read(this.tridentItem(trident));
      if (data.isEmpty()) {
         data = this.plugin.store().read(thrower.getInventory().getItemInMainHand());
      }

      if (data.isEmpty()) {
         return;
      }

      this.plugin.store().write(trident, data);

      for (Entry<String, Integer> entry : data.entrySet()) {
         CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
         if (enchant != null && enchant.enabled()) {
            enchant.onThrow(thrower, trident, entry.getValue());
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTridentHit(EntityDamageByEntityEvent event) {
      if (!(event.getDamager() instanceof Trident trident) || !(event.getEntity() instanceof LivingEntity victim)) {
         return;
      }

      if (!(trident.getShooter() instanceof Player thrower)) {
         return;
      }

      Map<String, Integer> data = this.plugin.store().read(trident);
      if (data.isEmpty()) {
         data = this.plugin.store().read(this.tridentItem(trident));
      }

      for (Entry<String, Integer> entry : data.entrySet()) {
         CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
         if (enchant != null && enchant.enabled()) {
            enchant.onThrowHit(thrower, trident, victim, entry.getValue(), event);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onTridentLand(ProjectileHitEvent event) {
      if (!(event.getEntity() instanceof Trident trident) || event.getHitEntity() != null) {
         return;
      }

      if (!(trident.getShooter() instanceof Player thrower)) {
         return;
      }

      Map<String, Integer> data = this.plugin.store().read(trident);
      if (data.isEmpty()) {
         data = this.plugin.store().read(this.tridentItem(trident));
      }

      for (Entry<String, Integer> entry : data.entrySet()) {
         CustomEnchant enchant = this.plugin.registry().get(entry.getKey());
         if (enchant != null && enchant.enabled()) {
            enchant.onThrowLand(thrower, trident, entry.getValue());
         }
      }
   }

   private ItemStack tridentItem(Trident trident) {
      try {
         ItemStack item = trident.getItem();
         if (item != null) {
            return item;
         }
      } catch (Throwable var3) {
      }

      return null;
   }

   private void mergeHand(Map<String, Integer> target, ItemStack item) {
      for (Entry<String, Integer> entry : this.plugin.store().read(item).entrySet()) {
         target.merge(entry.getKey(), entry.getValue(), Math::max);
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onExpGain(PlayerExpChangeEvent event) {
      Player player = event.getPlayer();
      Map<String, Integer> data = this.plugin.store().read(player.getInventory().getItemInMainHand());
      int level = data.getOrDefault("expboost", 0);
      if (level > 0) {
         CustomEnchant enchant = this.plugin.registry().get("expboost");
         if (enchant != null && enchant.enabled()) {
            enchant.onExpGain(player, level, event);
         }
      }
   }
}
