package net.yunlv.moreenchantment.telemetry;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.Callable;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * bStats 内置统计：Metrics.java 是 bStats 官方单文件版（只改了 package 行），不依赖 bStats 独立插件。
 * service-id 为 0 或 enabled=false 时完全不上报。
 */
public final class BStats {

    private static Metrics metrics;

    private BStats() {
    }

    public static void start(JavaPlugin plugin) {
        boolean enabled = plugin.getConfig().getBoolean("telemetry.bstats.enabled", false);
        int serviceId = plugin.getConfig().getInt("telemetry.bstats.service-id", 0);
        if (!enabled || serviceId <= 0) {
            plugin.getLogger().info("bStats 统计未启用（telemetry.bstats.enabled=false 或 service-id=0）");
            return;
        }
        try {
            metrics = new Metrics(plugin, serviceId);
            metrics.addCustomChart(new Metrics.SimplePie("enchant_count", enchantCount(plugin)));
            metrics.addCustomChart(new Metrics.SimplePie("server_impl", implName()));
            metrics.addCustomChart(new Metrics.SimplePie("mc_version", mcVersion()));
            if (plugin.getConfig().contains("settings.point-budget")) {
                metrics.addCustomChart(new Metrics.SimplePie("point_budget", () ->
                        plugin.getConfig().getBoolean("settings.point-budget.enabled", false) ? "on" : "off"));
            }
            if (plugin.getConfig().contains("elements")) {
                metrics.addCustomChart(new Metrics.SimplePie("element_sets", () ->
                        plugin.getConfig().getBoolean("elements.enabled", true) ? "on" : "off"));
            }
            plugin.getLogger().info("bStats 统计已启用（service id " + serviceId + "）");
        } catch (Throwable t) {
            plugin.getLogger().warning("bStats 初始化失败：" + t);
        }
    }

    private static Callable<String> enchantCount(JavaPlugin plugin) {
        return () -> {
            try {
                Method registryGetter = plugin.getClass().getMethod("registry");
                Object registry = registryGetter.invoke(plugin);
                if (registry != null) {
                    Method all = registry.getClass().getMethod("all");
                    Object value = all.invoke(registry);
                    if (value instanceof Collection) {
                        return String.valueOf(((Collection<?>) value).size());
                    }
                    if (value instanceof Map) {
                        return String.valueOf(((Map<?, ?>) value).size());
                    }
                }
            } catch (Throwable ignored) {
            }
            return "0";
        };
    }

    private static Callable<String> implName() {
        return () -> {
            try {
                return Bukkit.getName();
            } catch (Throwable t) {
                return "unknown";
            }
        };
    }

    private static Callable<String> mcVersion() {
        return () -> {
            try {
                return Bukkit.getMinecraftVersion();
            } catch (Throwable t) {
                return "unknown";
            }
        };
    }

    public static void shutdown() {
        if (metrics == null) {
            return;
        }
        try {
            metrics.shutdown();
        } catch (Throwable ignored) {
        }
        metrics = null;
    }
}
