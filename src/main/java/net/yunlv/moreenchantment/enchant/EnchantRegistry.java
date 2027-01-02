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
import net.yunlv.moreenchantment.enchant.impl.Skyrend;
import net.yunlv.moreenchantment.enchant.impl.Snipe;
import net.yunlv.moreenchantment.enchant.impl.Sunder;
import net.yunlv.moreenchantment.enchant.impl.Telepathy;
import net.yunlv.moreenchantment.enchant.impl.Thrust;
import net.yunlv.moreenchantment.enchant.impl.Thunder;
import net.yunlv.moreenchantment.enchant.impl.Tidepull;
import net.yunlv.moreenchantment.enchant.impl.TritonWard;
import net.yunlv.moreenchantment.enchant.impl.Tsunami;
import net.yunlv.moreenchantment.enchant.impl.Whirl;
import net.yunlv.moreenchantment.util.Compat;
import org.bukkit.inventory.ItemStack;

public final class EnchantRegistry {
   private final MoreEnchantment plugin;
   private final Map<String, CustomEnchant> byId = new LinkedHashMap<>();

   public EnchantRegistry(MoreEnchantment var1) {
      this.plugin = var1;
      this.register(new Lifesteal(var1));
      this.register(new Critical(var1));
      this.register(new Thunder(var1));
      this.register(new PoisonBlade(var1));
      this.register(new Frost(var1));
      this.register(new Bleed(var1));
      this.register(new Execute(var1));
      this.register(new Frenzy(var1));
      this.register(new Dodge(var1));
      this.register(new Reflect(var1));
      this.register(new GuardianAngel(var1));
      this.register(new Bastion(var1));
      this.register(new Shield(var1));
      this.register(new BlastGuard(var1));
      this.register(new ExplosiveArrow(var1));
      this.register(new Homing(var1));
      this.register(new Snipe(var1));
      this.register(new Multishot(var1));
      this.register(new FrostArrow(var1));
      this.register(new ChainMine(var1));
      this.register(new AutoSmelt(var1));
      this.register(new Telepathy(var1));
      this.register(new ExpBoost(var1));
      this.register(new FortunePlus(var1));
      this.register(new Haste(var1));
      this.register(new Enduring(var1));
      if (Compat.hasMace()) {
         this.register(new Quake(var1));
         this.register(new Sunder(var1));
         this.register(new Shockwave(var1));
         this.register(new Aftershock(var1));
         this.register(new Momentum(var1));
         this.register(new Potential(var1));
         this.register(new Impact(var1));
      }

      if (Compat.materialExists("TRIDENT")) {
         this.register(new Tidepull(var1));
         this.register(new Skyrend(var1));
         this.register(new Tsunami(var1));
         this.register(new AbyssalFang(var1));
         this.register(new TritonWard(var1));
      }

      if (Compat.materialExists("WOODEN_SPEAR")) {
         this.register(new Thrust(var1));
         this.register(new Skewer(var1));
         this.register(new Rend(var1));
         this.register(new Whirl(var1));
         this.register(new HeartPierce(var1));
      }
   }

   private void register(CustomEnchant var1) {
      this.byId.put(var1.id(), var1);
   }

   public CustomEnchant get(String var1) {
      return var1 == null ? null : this.byId.get(var1.toLowerCase(Locale.ROOT));
   }

   public Collection<CustomEnchant> all() {
      return this.byId.values();
   }

   public List<CustomEnchant> enabled() {
      ArrayList var1 = new ArrayList();

      for (CustomEnchant var3 : this.byId.values()) {
         if (var3.enabled()) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public List<CustomEnchant> forItem(ItemStack var1) {
      ArrayList var2 = new ArrayList();

      for (CustomEnchant var4 : this.byId.values()) {
         if (var4.enabled() && var4.target().accepts(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }
}
