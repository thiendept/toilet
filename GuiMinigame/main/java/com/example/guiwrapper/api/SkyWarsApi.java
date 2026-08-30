package com.example.guiwrapper.api;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Compatibility adapter for SkyWarsReloaded.
 *
 * Uses reflection to avoid hard compile-time dependency.
 */
public class SkyWarsApi {

    private final JavaPlugin plugin;
    private final boolean enabled;

    public SkyWarsApi(JavaPlugin plugin, boolean enabled) {
        this.plugin = plugin;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        if (enabled) {
            return true;
        }

        Plugin skywars = plugin.getServer().getPluginManager().getPlugin("MythicSkywars");
        return skywars != null;
    }

    public Optional<SkyWarsStats> getStats(Player player) {
        if (!isEnabled()) return Optional.empty();

        Plugin skywars = plugin.getServer().getPluginManager().getPlugin("MythicSkywars");
        
        if (skywars == null) return Optional.empty();

        try {
            Method winsMethod = findMethod(skywars, "getWins", Player.class);
            Method killsMethod = findMethod(skywars, "getKills", Player.class);
            Method playedMethod = findMethod(skywars, "getGamesPlayed", Player.class);

            if (winsMethod != null && killsMethod != null && playedMethod != null) {
                int wins = (int) winsMethod.invoke(skywars, player);
                int kills = (int) killsMethod.invoke(skywars, player);
                int gamesPlayed = (int) playedMethod.invoke(skywars, player);
                return Optional.of(new SkyWarsStats(wins, kills, gamesPlayed));
            }

            Method statsMethod = findMethod(skywars, "getStats", Player.class);
            if (statsMethod != null) {
                Object statsObj = statsMethod.invoke(skywars, player);
                if (statsObj != null) {
                    int wins = (int) invokeInt(statsObj, "getWins");
                    int kills = (int) invokeInt(statsObj, "getKills");
                    int gamesPlayed = (int) invokeInt(statsObj, "getGamesPlayed");
                    return Optional.of(new SkyWarsStats(wins, kills, gamesPlayed));
                }
            }

        } catch (Throwable t) {
            plugin.getLogger().warning("Failed to read MythicSkywars stats via reflection: " + t.getMessage());
        }

        return getStatsFromFiles(player);
    }

    private Optional<SkyWarsStats> getStatsFromFiles(Player player) {
        Plugin skywars = plugin.getServer().getPluginManager().getPlugin("MythicSkywars");
        if (!(skywars instanceof JavaPlugin skywarsPlugin)) return Optional.empty();

        File dataFolder = skywarsPlugin.getDataFolder();
        File statsFile = new File(dataFolder, "player_data/" + player.getUniqueId().toString() + ".yml");
        if (!statsFile.exists()) return Optional.empty();

        YamlConfiguration config = YamlConfiguration.loadConfiguration(statsFile);
        int wins = getInt(config, "wins");
        int kills = getInt(config, "kills");
        int gamesPlayed = getInt(config, "gamesPlayed");
        if (gamesPlayed == 0) gamesPlayed = getInt(config, "games-played");
        if (gamesPlayed == 0) gamesPlayed = getInt(config, "games_played");

        return Optional.of(new SkyWarsStats(wins, kills, gamesPlayed));
    }

    private Method findMethod(Plugin plugin, String name, Class<?>... params) {
        try {
            return plugin.getClass().getMethod(name, params);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private int invokeInt(Object obj, String methodName) {
        try {
            Method m = obj.getClass().getMethod(methodName);
            Object r = m.invoke(obj);
            if (r instanceof Number n) return n.intValue();
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private int getInt(YamlConfiguration config, String key) {
        return config.getInt(key, 0);
    }
}

