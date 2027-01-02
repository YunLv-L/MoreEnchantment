package net.yunlv.moreenchantment.enchant;

import java.util.ArrayList;
import java.util.List;
import net.yunlv.moreenchantment.MoreEnchantment;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

/**
 * 由 yml 驱动的附魔。行为全部来自 DynamicSpec.actions，不写 Java 也能加附魔。
 * 支持动作：damage / ignite / knockback / heal / potion / reduce / reflect / drops / exp / durability
 */
public final class DynamicEnchant extends CustomEnchant {
   private final DynamicSpec spec;

   public DynamicEnchant(MoreEnchantment plugin, DynamicSpec spec) {
      super(plugin, spec.id, spec.display, spec.target, spec.maxLevel);
      this.spec = spec;
   }

   public DynamicSpec spec() {
      return this.spec;
   }

   @Override
   public int tier() {
      return this.spec.tier;
   }

   @Override
   public boolean enabled() {
      return this.spec.enabled && super.enabled();
   }

   @Override
   public String describe(int level) {
      List<String> parts = new ArrayList<>();
      double bonus = this.value("damage", "bonus-per-level", 0.0) * level;
      double mult = this.value("damage", "multiplier-per-level", 0.0) * level;
      if (bonus > 0.0) {
         parts.add("额外伤害 +" + fmt(bonus));
      }
      if (mult > 0.0) {
         parts.add("伤害 +" + pct(mult));
      }
      if (this.spec.has("ignite")) {
         parts.add("点燃 " + fmt(this.value("ignite", "seconds-per-level", 0.0) * level) + " 秒");
      }
      if (this.spec.has("knockback")) {
         parts.add("击退 +" + fmt(this.value("knockback", "strength-per-level", 0.0) * level));
      }
      if (this.spec.has("heal")) {
         parts.add("吸血 " + pct(this.value("heal", "percent-per-level", 0.0) * level));
      }
      if (this.spec.has("potion")) {
         String type = this.spec.text("potion", "type", "?");
         int amplifier = (int)Math.round(this.spec.num("potion", "amplifier", 0.0));
         double seconds = this.spec.num("potion", "duration-seconds", 3.0) + this.value("potion", "duration-per-level", 0.0) * level;
         parts.add("命中施加 " + type + " " + roman(amplifier + 1) + "（" + fmt(seconds) + "s）");
      }
      if (this.spec.has("reduce")) {
         parts.add("受伤 -" + pct(this.value("reduce", "percent-per-level", 0.0) * level));
      }
      if (this.spec.has("reflect")) {
         parts.add("反震 " + fmt(this.value("reflect", "damage-per-level", 0.0) * level) + " 点");
      }
      if (this.spec.has("drops")) {
         parts.add("掉落 +" + pct(this.value("drops", "multiplier-per-level", 0.0) * level));
      }
      if (this.spec.has("exp")) {
         parts.add("经验 +" + pct(this.value("exp", "multiplier-per-level", 0.0) * level));
      }
      if (this.spec.has("durability")) {
         parts.add(pct(this.value("durability", "chance-per-level", 0.0) * level) + " 概率不掉耐久");
      }

      String head = this.spec.description.isEmpty() ? this.spec.display : this.spec.description.replace("{level}", String.valueOf(level));
      return parts.isEmpty() ? head : head + "：" + String.join("，", parts);
   }

   @Override
   public void onAttack(Player attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
      double bonus = this.value("damage", "bonus-per-level", 0.0) * level;
      double mult = Math.min(2.0, this.value("damage", "multiplier-per-level", 0.0) * level);
      double damage = event.getDamage();
      if (mult > 0.0) {
         damage *= 1.0 + mult;
      }

      if (bonus > 0.0) {
         damage += bonus;
      }

      if (damage > event.getDamage()) {
         event.setDamage(damage);
      }

      if (this.spec.has("ignite")) {
         int ticks = (int)Math.round(this.value("ignite", "seconds-per-level", 0.0) * level * 20.0);
         if (ticks > 0) {
            victim.setFireTicks(Math.max(victim.getFireTicks(), ticks));
         }
      }

      if (this.spec.has("knockback")) {
         double strength = Math.min(2.0, this.value("knockback", "strength-per-level", 0.0) * level);
         double lift = this.spec.num("knockback", "lift", 0.2);
         Vector direction = attacker.getLocation().getDirection().setY(0.0).normalize().multiply(strength);
         victim.setVelocity(victim.getVelocity().multiply(0.4).add(direction).setY(lift));
      }

      if (this.spec.has("heal")) {
         double percent = Math.min(0.6, this.value("heal", "percent-per-level", 0.0) * level);
         double health = Math.min(attacker.getMaxHealth(), attacker.getHealth() + damage * percent);
         if (health > attacker.getHealth()) {
            attacker.setHealth(health);
         }
      }

      if (this.spec.has("potion")) {
         double chance = Math.min(1.0, this.spec.num("potion", "chance", 1.0));
         if (Math.random() <= chance) {
            this.applyPotion(victim, level);
         }
      }
   }

   @Override
   public void onDamaged(Player victim, int level, EntityDamageEvent event) {
      if (this.spec.has("reduce")) {
         double percent = Math.min(0.6, this.value("reduce", "percent-per-level", 0.0) * level);
         if (percent > 0.0) {
            event.setDamage(event.getDamage() * (1.0 - percent));
         }
      }

      if (this.spec.has("reflect") && event instanceof EntityDamageByEntityEvent) {
         Entity damager = ((EntityDamageByEntityEvent)event).getDamager();
         if (damager instanceof LivingEntity && !damager.equals(victim)) {
            double amount = this.value("reflect", "damage-per-level", 0.0) * level;
            if (amount > 0.0) {
               LivingEntity target = (LivingEntity)damager;
               this.plugin.runInternal(() -> target.damage(amount, victim));
            }
         }
      }
   }

   @Override
   public List<ItemStack> modifyDrops(Player player, Block block, int level, List<ItemStack> drops) {
      double bonus = Math.min(2.0, this.value("drops", "multiplier-per-level", 0.0) * level);
      if (bonus <= 0.0 || drops == null) {
         return drops;
      }

      for (ItemStack drop : drops) {
         if (drop == null) {
            continue;
         }

         double extra = drop.getAmount() * bonus;
         int whole = (int)extra;
         if (Math.random() < extra - whole) {
            whole++;
         }

         if (whole > 0) {
            drop.setAmount(drop.getAmount() + whole);
         }
      }

      return drops;
   }

   @Override
   public void onItemDamage(Player player, int level, PlayerItemDamageEvent event) {
      double chance = Math.min(0.8, this.value("durability", "chance-per-level", 0.0) * level);
      if (chance > 0.0 && Math.random() < chance) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onExpGain(Player player, int level, PlayerExpChangeEvent event) {
      double mult = Math.min(2.0, this.value("exp", "multiplier-per-level", 0.0) * level);
      if (mult > 0.0) {
         event.setAmount((int)Math.round(event.getAmount() * (1.0 + mult)));
      }
   }

   private void applyPotion(LivingEntity victim, int level) {
      String name = this.spec.text("potion", "type", "");
      PotionEffectType type = name.isEmpty() ? null : PotionEffectType.getByName(name.trim().toUpperCase(java.util.Locale.ROOT));
      if (type == null) {
         return;
      }

      int amplifier = Math.max(0, Math.min(9, (int)Math.round(this.spec.num("potion", "amplifier", 0.0))));
      double seconds = this.spec.num("potion", "duration-seconds", 3.0) + this.value("potion", "duration-per-level", 0.0) * level;
      int ticks = (int)Math.round(Math.max(1.0, seconds) * 20.0);
      victim.addPotionEffect(new PotionEffect(type, ticks, amplifier, false, true, true));
   }

   private double value(String action, String key, double def) {
      return this.spec.num(action, key, def);
   }

   private static String fmt(double value) {
      return value == Math.floor(value) ? String.valueOf((long)value) : String.format(java.util.Locale.ROOT, "%.1f", value);
   }

   private static String pct(double value) {
      return String.format(java.util.Locale.ROOT, "%.0f%%", value * 100.0);
   }

   private static String roman(int value) {
      return net.yunlv.moreenchantment.util.Roman.of(Math.max(1, value));
   }
}
