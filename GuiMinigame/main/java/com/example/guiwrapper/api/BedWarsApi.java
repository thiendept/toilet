package com.example.guiwrapper.api;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.Optional;

/** Adapter for the optional BedWars 0.2.44 statistics API. */
public class BedWarsApi {

    private final JavaPlugin plugin;
    private final boolean enabled;

    public BedWarsApi(JavaPlugin plugin, boolean enabled) {
        this.plugin = plugin;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        if (enabled) {
            return true;
        }

        Plugin bedwars = plugin.getServer().getPluginManager().getPlugin("BedWars");
        return bedwars != null;
    }

    public Optional<BedWarsStats> getStats(Player player) {
        if (!enabled) return Optional.empty();

        Plugin bedwars = plugin.getServer().getPluginManager().getPlugin("BedWars");
        if (bedwars == null) return Optional.empty();

        try {
            Object statisticsManager = invoke(bedwars, "getStatisticsManager");
            if (statisticsManager == null) return Optional.empty();
            Object statistic = invoke(statisticsManager, "getStatistic", player.getUniqueId());
            if (statistic == null) return Optional.empty();

            int wins = invokeInt(statistic, "getWins");
            int kills = invokeInt(statistic, "getKills");
            int bedsBroken = invokeInt(statistic, "getDestroyedBeds");
            return Optional.of(new BedWarsStats(wins, kills, bedsBroken));
        } catch (Throwable t) {
            plugin.getLogger().warning("Không thể đọc thống kê BedWars: " + t.getMessage());
        }

        return Optional.empty();
    }

    private Object invoke(Object target, String methodName, Object... args) throws ReflectiveOperationException {
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(methodName) || method.getParameterCount() != args.length) continue;
            return method.invoke(target, args);
        }
        throw new NoSuchMethodException(methodName);
    }

    private int invokeInt(Object target, String methodName) throws ReflectiveOperationException {
        Object value = invoke(target, methodName);
        if (!(value instanceof Number number)) throw new IllegalStateException(methodName + " không trả về số");
        return number.intValue();
    }
}

