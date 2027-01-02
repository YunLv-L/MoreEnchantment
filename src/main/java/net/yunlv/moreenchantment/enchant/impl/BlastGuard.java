package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public final class BlastGuard extends CustomEnchant {
   public BlastGuard(MoreEnchantment plugin) {
      super(plugin, "blastguard", "抗爆", EnchantTarget.ARMOR, 5);
   }

   private double reduction(int level) {
      return Math.min(this.num("max-reduction", 0.6), this.num("reduction-per-level", 0.12) * (double)level);
   }

   @Override
   public String describe(int level) {
      return "爆炸 / 弹射物 / 摔落伤害 -" + Math.round(this.reduction(level) * 100.0) + "%";
   }

   @Override
   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
      switch (event.getCause()) {
         case ENTITY_EXPLOSION:
         case BLOCK_EXPLOSION:
         case PROJECTILE:
         case FALL:
            event.setDamage(event.getDamage() * (1.0 - this.reduction(level)));
      }
   }
}
