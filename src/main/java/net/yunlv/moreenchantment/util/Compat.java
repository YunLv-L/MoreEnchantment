package net.yunlv.moreenchantment.util;

import java.lang.reflect.Method;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.potion.PotionEffectType;

/**
 * 跨版本兼容层：旧版本（1.20~1.21）里被改名的枚举常量改为反射按名探测，
 * 名称在新旧服务端都能找到；只依赖 1.20.1 起就存在的 API。
 */
public final class Compat {
    private static Attribute maxHealth;
    private static Attribute armor;

    private Compat() {
    }

    public static Particle particle(String... candidates) {
        for (String name : candidates) {
            try {
                return Particle.valueOf(name);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }

    public static PotionEffectType potion(String... candidates) {
        for (String name : candidates) {
            PotionEffectType byRegistry = potionByRegistry(name);
            if (byRegistry != null) {
                return byRegistry;
            }
            try {
                Object value = PotionEffectType.class.getField(name).get(null);
                if (value instanceof PotionEffectType) {
                    return (PotionEffectType) value;
                }
            } catch (ReflectiveOperationException ignored) {
            }
            try {
                PotionEffectType type = PotionEffectType.getByName(name);
                if (type != null) {
                    return type;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static PotionEffectType potionByRegistry(String name) {
        try {
            Class<?> registryClass = Class.forName("org.bukkit.Registry");
            Object registry = null;
            for (String field : new String[]{"EFFECT", "POTION_EFFECT_TYPE"}) {
                try {
                    registry = registryClass.getField(field).get(null);
                    break;
                } catch (ReflectiveOperationException ignored) {
                }
            }
            if (registry == null) {
                return null;
            }
            Method get = registryClass.getMethod("get", NamespacedKey.class);
            Object value = get.invoke(registry, NamespacedKey.minecraft(name.toLowerCase(Locale.ROOT)));
            return value instanceof PotionEffectType ? (PotionEffectType) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasMace() {
        return Material.matchMaterial("MACE") != null;
    }

    public static Attribute armor() {
        if (armor == null) {
            armor = attribute("ARMOR", "GENERIC_ARMOR");
        }
        return armor;
    }

    private static Attribute attribute(String... candidates) {
        for (String name : candidates) {
            try {
                Object value = Attribute.class.getField(name).get(null);
                if (value instanceof Attribute) {
                    return (Attribute) value;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    public static boolean materialExists(String name) {
        return Material.matchMaterial(name) != null;
    }

    public static Attribute maxHealth() {
        if (maxHealth == null) {
            maxHealth = attribute("MAX_HEALTH", "GENERIC_MAX_HEALTH");
        }
        return maxHealth;
    }
}
