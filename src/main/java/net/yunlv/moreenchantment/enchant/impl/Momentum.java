package net.yunlv.moreenchantment.enchant.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.EnchantTarget;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class Momentum extends CustomEnchant {
   private final Map<UUID, Momentum.State> states = new HashMap<>();

   public Momentum(MoreEnchantment plugin) {
      super(plugin, "momentum", "蓄势", EnchantTarget.MACE, 5);
   }

   @Override
   public String describe(int level) {
      return "连续命中同一目标，每层伤害 +"
         + Math.round(this.num("bonus-per-stack-per-level", 0.05) * (double)level * 100.0)
         + "%（最多 "
         + this.integer("max-stacks", 5)
         + " 层）";
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      UUID id = attacker.getUniqueId();
      long now = System.currentTimeMillis();
      long window = (long)this.integer("reset-millis", 5000);
      Momentum.State state = this.states.computeIfAbsent(id, key -> new Momentum.State());
      boolean sameTarget = state.target != null && state.target.equals(victim.getUniqueId()) && now - state.lastHit <= window;
      state.stacks = sameTarget ? Math.min(this.integer("max-stacks", 5), state.stacks + 1) : 1;
      state.target = victim.getUniqueId();
      state.lastHit = now;
      if (state.stacks > 1) {
         double bonus = this.num("bonus-per-stack-per-level", 0.05) * (double)level * (double)(state.stacks - 1);
         event.setDamage(event.getDamage() * (1.0 + bonus));
      }
   }

   public void forget(UUID player) {
      this.states.remove(player);
   }

   private static final class State {
      private UUID target;
      private int stacks;
      private long lastHit;

      private State() {
      }
   }
}
