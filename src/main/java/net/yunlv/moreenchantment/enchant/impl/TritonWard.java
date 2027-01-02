package net.yunlv.moreenchantment.enchant.impl;

import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

public final class TritonWard extends CustomEnchant {
   public TritonWard(MoreEnchantment plugin) {
      super(plugin, "tritonward", "海神庇护", EnchantTarget.TRIDENT, 5);
   }

   private double reduction(int level, boolean wet) {
      double base = Math.min(this.num("max-reduction", 0.15), this.num("reduction-per-level", 0.03) * (double)level);
      return wet ? Math.min(this.num("max-wet-reduction", 0.3), base * this.num("wet-multiplier", 2.0)) : base;
   }

   @Override
   public String describe(int level) {
      return "手持三叉戟时受到伤害 -" + Math.round(this.reduction(level, false) * 100.0) + "%，水中或雨中 -"
         + Math.round(this.reduction(level, true) * 100.0)
         + "%，并把 "
         + String.format("%.1f", this.num("reflect-per-level", 0.5) * (double)level)
         + " 点伤害反弹给近战攻击者";
   }

   @Override
   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
      boolean wet = this.isWet(victim);
      double cut = this.reduction(level, wet);
      if (cut > 0.0) {
         event.setDamage(event.getDamage() * (1.0 - cut));
      }

      Particle particle = Compat.particle("BUBBLE_POP", "SPLASH", "WATER_SPLASH");
      if (particle != null) {
         victim.getWorld().spawnParticle(particle, victim.getLocation().add(0.0, 1.0, 0.0), wet ? 18 : 8, 0.35, 0.5, 0.35, 0.02);
      }

      if (!(event instanceof org.bukkit.event.entity.EntityDamageByEntityEvent byEntity)) {
         return;
      }

      if (!(byEntity.getDamager() instanceof LivingEntity attacker) || attacker.equals(victim)) {
         return;
      }

      double reflect = this.num("reflect-per-level", 0.5) * (double)level;
      if (reflect <= 0.0) {
         return;
      }

      if (!this.plugin.cooldowns().tryUse(victim.getUniqueId(), "tritonward", (long)this.integer("reflect-cooldown-seconds", 2))) {
         return;
      }

      this.plugin.runInternal(() -> attacker.damage(reflect, victim));
      victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_TRIDENT_HIT, 0.8F, 0.7F);
   }

   private boolean isWet(Player player) {
      Location location = player.getLocation();
      Material in = location.getBlock().getType();
      if (in == Material.WATER || location.clone().add(0.0, 1.0, 0.0).getBlock().getType() == Material.WATER) {
         return true;
      }

      if (!player.getWorld().hasStorm()) {
         return false;
      }

      return player.getWorld().getHighestBlockYAt(location) <= location.getBlockY();
   }
}
