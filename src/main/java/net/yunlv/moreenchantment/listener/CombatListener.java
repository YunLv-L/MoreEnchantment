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

   public CombatListener(MoreEnchantment var1) {
      this.plugin = var1;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onAttack(EntityDamageByEntityEvent var1) {
      if (!(var1.getDamager() instanceof Player var2) || this.plugin.internalDamage()) {
         return;
      }

      if (var1.getEntity() instanceof LivingEntity var9) {
         ItemStack var10 = var2.getInventory().getItemInMainHand();
         Map<String, Integer> var5 = this.plugin.store().read(var10);

         for (Entry var7 : var5.entrySet()) {
            CustomEnchant var8 = this.plugin.registry().get((String)var7.getKey());
            if (var8 != null && var8.enabled()) {
               var8.onAttack(var2, var9, (Integer)var7.getValue(), var1);
            }
         }

         FallTracker.clear(var2);
         return;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onDamaged(EntityDamageEvent var1) {
      if (!var1.isCancelled() && var1.getEntity() instanceof Player var2) {
         LinkedHashMap<String, Integer> var7 = new LinkedHashMap<>(this.plugin.store().armourLevels(var2.getInventory().getArmorContents()));
         this.mergeHand(var7, var2.getInventory().getItemInMainHand());
         this.mergeHand(var7, var2.getInventory().getItemInOffHand());

         for (Entry var5 : var7.entrySet()) {
            if (var1.isCancelled()) {
               return;
            }

            CustomEnchant var6 = this.plugin.registry().get((String)var5.getKey());
            if (var6 != null && var6.enabled()) {
               var6.onDamaged(var2, (Integer)var5.getValue(), var1);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onArrowLaunch(ProjectileLaunchEvent var1) {
      if (var1.getEntity().getType() != EntityType.TRIDENT) {
         if (var1.getEntity() instanceof Arrow var2 && var2.getShooter() instanceof Player var9) {
            ItemStack var10 = var9.getInventory().getItemInMainHand();
            Map<String, Integer> var5 = this.plugin.store().read(var10);
            if (!var5.isEmpty()) {
               this.plugin.store().write(var2, var5);

               for (Entry var7 : var5.entrySet()) {
                  CustomEnchant var8 = this.plugin.registry().get((String)var7.getKey());
                  if (var8 != null && var8.enabled()) {
                     var8.onArrowLaunch(var9, var2, (Integer)var7.getValue());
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
   public void onArrowHit(EntityDamageByEntityEvent var1) {
      if (var1.getDamager().getType() != EntityType.TRIDENT) {
         if (var1.getDamager() instanceof Arrow var2 && var1.getEntity() instanceof LivingEntity var9 && var2.getShooter() instanceof Player var10) {
            Map<String, Integer> var11 = this.plugin.store().read(var2);
            if (var11.isEmpty()) {
               var11 = this.plugin.store().read(var10.getInventory().getItemInMainHand());
            }

            for (Entry var7 : var11.entrySet()) {
               CustomEnchant var8 = this.plugin.registry().get((String)var7.getKey());
               if (var8 != null && var8.enabled()) {
                  var8.onArrowHit(var10, var2, var9, (Integer)var7.getValue(), var1);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTridentLaunch(ProjectileLaunchEvent var1) {
      if (var1.getEntity() instanceof Trident var2 && var2.getShooter() instanceof Player var3) {
         Map<String, Integer> var9 = this.plugin.store().read(this.tridentItem(var2));
         if (var9.isEmpty()) {
            var9 = this.plugin.store().read(var3.getInventory().getItemInMainHand());
         }

         if (var9.isEmpty()) {
            return;
         }

         this.plugin.store().write(var2, var9);

         for (Entry var6 : var9.entrySet()) {
            CustomEnchant var7 = this.plugin.registry().get((String)var6.getKey());
            if (var7 != null && var7.enabled()) {
               var7.onThrow(var3, var2, (Integer)var6.getValue());
            }
         }

         return;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTridentHit(EntityDamageByEntityEvent var1) {
      if (!(var1.getDamager() instanceof Trident var2) || !(var1.getEntity() instanceof LivingEntity var3)) {
         return;
      }

      if (var2.getShooter() instanceof Player var10) {
         Map<String, Integer> var11 = this.plugin.store().read(var2);
         if (var11.isEmpty()) {
            var11 = this.plugin.store().read(this.tridentItem(var2));
         }

         for (Entry var7 : var11.entrySet()) {
            CustomEnchant var8 = this.plugin.registry().get((String)var7.getKey());
            if (var8 != null && var8.enabled()) {
               var8.onThrowHit(var10, var2, var3, (Integer)var7.getValue(), var1);
            }
         }

         return;
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onTridentLand(ProjectileHitEvent var1) {
      if (!(var1.getEntity() instanceof Trident var2) || var1.getHitEntity() != null) {
         return;
      }

      if (var2.getShooter() instanceof Player var8) {
         Map<String, Integer> var9 = this.plugin.store().read(var2);
         if (var9.isEmpty()) {
            var9 = this.plugin.store().read(this.tridentItem(var2));
         }

         for (Entry var6 : var9.entrySet()) {
            CustomEnchant var7 = this.plugin.registry().get((String)var6.getKey());
            if (var7 != null && var7.enabled()) {
               var7.onThrowLand(var8, var2, (Integer)var6.getValue());
            }
         }

         return;
      }
   }

   private ItemStack tridentItem(Trident var1) {
      try {
         ItemStack var2 = var1.getItem();
         if (var2 != null) {
            return var2;
         }
      } catch (Throwable var3) {
      }

      return null;
   }

   private void mergeHand(Map<String, Integer> var1, ItemStack var2) {
      for (Entry var4 : this.plugin.store().read(var2).entrySet()) {
         var1.merge((String)var4.getKey(), (Integer)var4.getValue(), Math::max);
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onExpGain(PlayerExpChangeEvent var1) {
      Player var2 = var1.getPlayer();
      Map<String, Integer> var3 = this.plugin.store().read(var2.getInventory().getItemInMainHand());
      int var4 = var3.getOrDefault("expboost", 0);
      if (var4 > 0) {
         CustomEnchant var5 = this.plugin.registry().get("expboost");
         if (var5 != null && var5.enabled()) {
            var5.onExpGain(var2, var4, var1);
         }
      }
   }
}
