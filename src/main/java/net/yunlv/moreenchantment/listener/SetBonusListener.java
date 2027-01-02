package net.yunlv.moreenchantment.listener;

import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

/**
 * 1.5 元素套装结算：攻击端加成、受击端减伤。
 * 放在 HIGH，先于 CombatListener 的 HIGHEST 结算，避免和内部伤害互相干扰。
 */
public final class SetBonusListener implements Listener {
   private final MoreEnchantment plugin;

   public SetBonusListener(MoreEnchantment plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onAttack(EntityDamageByEntityEvent event) {
      if (this.plugin.internalDamage() || !this.plugin.elements().enabled()) {
         return;
      } else if (!(event.getDamager() instanceof Player)) {
         return;
      } else {
         Player attacker = (Player)event.getDamager();
         double mult = this.plugin.elements().damageMultiplier(attacker);
         if (mult > 0.0) {
            event.setDamage(event.getDamage() * (1.0 + mult));
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onDamaged(EntityDamageEvent event) {
      if (this.plugin.internalDamage() || !this.plugin.elements().enabled()) {
         return;
      } else if (!(event.getEntity() instanceof Player)) {
         return;
      } else {
         Player victim = (Player)event.getEntity();
         double reduction = this.plugin.elements().damageReduction(victim);
         if (reduction > 0.0) {
            event.setDamage(event.getDamage() * (1.0 - reduction));
         }
      }
   }
}
