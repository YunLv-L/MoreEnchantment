package net.yunlv.moreenchantment.enchant.impl;

import java.util.concurrent.ThreadLocalRandom;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemDamageEvent;

public final class Enduring extends CustomEnchant {
   public Enduring(MoreEnchantment plugin) {
      super(plugin, "enduring", "耐久守护", EnchantTarget.TOOL, 3);
   }

   private double chance(int level) {
      return Math.min(this.num("max-chance", 0.75), this.num("chance-per-level", 0.22) * (double)level);
   }

   @Override
   public String describe(int level) {
      return Math.round(this.chance(level) * 100.0) + "% 概率免除本次耐久消耗";
   }

   @Override
   public void onItemDamage(Player player, int level, PlayerItemDamageEvent event) {
      if (ThreadLocalRandom.current().nextDouble() < this.chance(level)) {
         event.setCancelled(true);
      }
   }
}
