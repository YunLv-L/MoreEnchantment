package net.yunlv.moreenchantment.enchant;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.impl.AbyssalFang;
import net.yunlv.moreenchantment.enchant.impl.Aftershock;
import net.yunlv.moreenchantment.enchant.impl.AutoSmelt;
import net.yunlv.moreenchantment.enchant.impl.Bastion;
import net.yunlv.moreenchantment.enchant.impl.BlastGuard;
import net.yunlv.moreenchantment.enchant.impl.Bleed;
import net.yunlv.moreenchantment.enchant.impl.ChainMine;
import net.yunlv.moreenchantment.enchant.impl.Critical;
import net.yunlv.moreenchantment.enchant.impl.Dodge;
import net.yunlv.moreenchantment.enchant.impl.Enduring;
import net.yunlv.moreenchantment.enchant.impl.Execute;
import net.yunlv.moreenchantment.enchant.impl.ExpBoost;
import net.yunlv.moreenchantment.enchant.impl.ExplosiveArrow;
import net.yunlv.moreenchantment.enchant.impl.FortunePlus;
import net.yunlv.moreenchantment.enchant.impl.Frenzy;
import net.yunlv.moreenchantment.enchant.impl.Frost;
import net.yunlv.moreenchantment.enchant.impl.FrostArrow;
import net.yunlv.moreenchantment.enchant.impl.GuardianAngel;
import net.yunlv.moreenchantment.enchant.impl.Haste;
import net.yunlv.moreenchantment.enchant.impl.HeartPierce;
import net.yunlv.moreenchantment.enchant.impl.Homing;
import net.yunlv.moreenchantment.enchant.impl.Impact;
import net.yunlv.moreenchantment.enchant.impl.Lifesteal;
import net.yunlv.moreenchantment.enchant.impl.Momentum;
import net.yunlv.moreenchantment.enchant.impl.Multishot;
import net.yunlv.moreenchantment.enchant.impl.PoisonBlade;
import net.yunlv.moreenchantment.enchant.impl.Potential;
import net.yunlv.moreenchantment.enchant.impl.Quake;
import net.yunlv.moreenchantment.enchant.impl.Reflect;
import net.yunlv.moreenchantment.enchant.impl.Rend;
import net.yunlv.moreenchantment.enchant.impl.Shield;
import net.yunlv.moreenchantment.enchant.impl.Shockwave;
import net.yunlv.moreenchantment.enchant.impl.Skewer;
import net.yunlv.moreenchantment.enchant.impl.Snipe;
import net.yunlv.moreenchantment.enchant.impl.Sunder;
import net.yunlv.moreenchantment.enchant.impl.Skyrend;
import net.yunlv.moreenchantment.enchant.impl.Tidepull;
import net.yunlv.moreenchantment.enchant.impl.TritonWard;
import net.yunlv.moreenchantment.enchant.impl.Tsunami;
import net.yunlv.moreenchantment.enchant.impl.Telepathy;
import net.yunlv.moreenchantment.enchant.impl.Thrust;
import net.yunlv.moreenchantment.enchant.impl.Thunder;
import net.yunlv.moreenchantment.enchant.impl.Whirl;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.inventory.ItemStack;

public final class EnchantRegistry {
   private final MoreEnchantment plugin;
   private final Map<String, CustomEnchant> byId = new LinkedHashMap<>();

   public EnchantRegistry(MoreEnchantment plugin) {
      this.plugin = plugin;
      this.register(new Lifesteal(plugin));
      this.register(new Critical(plugin));
      this.register(new Thunder(plugin));
      this.register(new PoisonBlade(plugin));
      this.register(new Frost(plugin));
      this.register(new Bleed(plugin));
      this.register(new Execute(plugin));
      this.register(new Frenzy(plugin));
      this.register(new Dodge(plugin));
      this.register(new Reflect(plugin));
      this.register(new GuardianAngel(plugin));
      this.register(new Bastion(plugin));
      this.register(new Shield(plugin));
      this.register(new BlastGuard(plugin));
      this.register(new ExplosiveArrow(plugin));
      this.register(new Homing(plugin));
      this.register(new Snipe(plugin));
      this.register(new Multishot(plugin));
      this.register(new FrostArrow(plugin));
      this.register(new ChainMine(plugin));
      this.register(new AutoSmelt(plugin));
      this.register(new Telepathy(plugin));
      this.register(new ExpBoost(plugin));
      this.register(new FortunePlus(plugin));
      this.register(new Haste(plugin));
      this.register(new Enduring(plugin));
      if (Compat.hasMace()) {
         this.register(new Quake(plugin));
         this.register(new Sunder(plugin));
         this.register(new Shockwave(plugin));
         this.register(new Aftershock(plugin));
         this.register(new Momentum(plugin));
         this.register(new Potential(plugin));
         this.register(new Impact(plugin));
      }

      if (Compat.materialExists("TRIDENT")) {
         this.register(new Tidepull(plugin));
         this.register(new Skyrend(plugin));
         this.register(new Tsunami(plugin));
         this.register(new AbyssalFang(plugin));
         this.register(new TritonWard(plugin));
      }

      if (Compat.materialExists("WOODEN_SPEAR")) {
         this.register(new Thrust(plugin));
         this.register(new Skewer(plugin));
         this.register(new Rend(plugin));
         this.register(new Whirl(plugin));
         this.register(new HeartPierce(plugin));
      }
   }

   public void register(CustomEnchant enchant) {
      this.byId.put(enchant.id(), enchant);
   }

   public CustomEnchant get(String id) {
      return id == null ? null : this.byId.get(id.toLowerCase(Locale.ROOT));
   }

   public Collection<CustomEnchant> all() {
      return this.byId.values();
   }

   public List<CustomEnchant> enabled() {
      List<CustomEnchant> list = new ArrayList<>();

      for (CustomEnchant enchant : this.byId.values()) {
         if (enchant.enabled()) {
            list.add(enchant);
         }
      }

      return list;
   }

   public List<CustomEnchant> forItem(ItemStack item) {
      List<CustomEnchant> list = new ArrayList<>();

      for (CustomEnchant enchant : this.byId.values()) {
         if (enchant.enabled() && enchant.target().accepts(item)) {
            list.add(enchant);
         }
      }

      return list;
   }
}
