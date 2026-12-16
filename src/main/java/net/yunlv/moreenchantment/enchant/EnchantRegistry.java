/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package net.yunlv.moreenchantment.enchant;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.yunlv.moreenchantment.MoreEnchantment;
import net.yunlv.moreenchantment.enchant.CustomEnchant;
import net.yunlv.moreenchantment.enchant.impl.AutoSmelt;
import net.yunlv.moreenchantment.enchant.impl.ChainMine;
import net.yunlv.moreenchantment.enchant.impl.Critical;
import net.yunlv.moreenchantment.enchant.impl.Dodge;
import net.yunlv.moreenchantment.enchant.impl.ExpBoost;
import net.yunlv.moreenchantment.enchant.impl.ExplosiveArrow;
import net.yunlv.moreenchantment.enchant.impl.FortunePlus;
import net.yunlv.moreenchantment.enchant.impl.GuardianAngel;
import net.yunlv.moreenchantment.enchant.impl.Homing;
import net.yunlv.moreenchantment.enchant.impl.Lifesteal;
import net.yunlv.moreenchantment.enchant.impl.PoisonBlade;
import net.yunlv.moreenchantment.enchant.impl.Reflect;
import net.yunlv.moreenchantment.enchant.impl.Telepathy;
import net.yunlv.moreenchantment.enchant.impl.Thunder;
import org.bukkit.inventory.ItemStack;

public final class EnchantRegistry {
    private final MoreEnchantment plugin;
    private final Map<String, CustomEnchant> byId = new LinkedHashMap<String, CustomEnchant>();

    public EnchantRegistry(MoreEnchantment plugin) {
        this.plugin = plugin;
        this.register(new Lifesteal(plugin));
        this.register(new Critical(plugin));
        this.register(new Thunder(plugin));
        this.register(new PoisonBlade(plugin));
        this.register(new Dodge(plugin));
        this.register(new Reflect(plugin));
        this.register(new GuardianAngel(plugin));
        this.register(new ExplosiveArrow(plugin));
        this.register(new Homing(plugin));
        this.register(new ChainMine(plugin));
        this.register(new AutoSmelt(plugin));
        this.register(new Telepathy(plugin));
        this.register(new ExpBoost(plugin));
        this.register(new FortunePlus(plugin));
    }

    private void register(CustomEnchant enchant) {
        this.byId.put(enchant.id(), enchant);
    }

    public CustomEnchant get(String id) {
        if (id == null) {
            return null;
        }
        return this.byId.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<CustomEnchant> all() {
        return this.byId.values();
    }

    public List<CustomEnchant> enabled() {
        ArrayList<CustomEnchant> list = new ArrayList<CustomEnchant>();
        for (CustomEnchant enchant : this.byId.values()) {
            if (!enchant.enabled()) continue;
            list.add(enchant);
        }
        return list;
    }

    public List<CustomEnchant> forItem(ItemStack item) {
        ArrayList<CustomEnchant> list = new ArrayList<CustomEnchant>();
        for (CustomEnchant enchant : this.byId.values()) {
            if (!enchant.enabled() || !enchant.target().accepts(item)) continue;
            list.add(enchant);
        }
        return list;
    }
}

