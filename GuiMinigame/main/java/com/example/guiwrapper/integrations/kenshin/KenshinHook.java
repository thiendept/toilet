package com.example.guiwrapper.integrations.kenshin;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

/**
 * Wrapper to safely access Kenshin Hide & Seek public API.
 * Provides methods to check game state and player status.
 */
public final class KenshinHook {

    private static final String KENSHIN_PLUGIN_NAME = "KenshinsHideAndSeek";
    private Object khsInstance; // cat.freya.khs.Khs
    private Object gameInstance; // cat.freya.khs.game.Game
    private Object teamsInstance; // cat.freya.khs.game.Teams

    private KenshinHook(Object khs, Object game, Object teams) {
        this.khsInstance = khs;
        this.gameInstance = game;
        this.teamsInstance = teams;
    }

    /**
     * Get KenshinHook instance if Kenshin is loaded.
     */
    public static KenshinHook getInstance() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(KENSHIN_PLUGIN_NAME);
        if (plugin == null) {
            return null;
        }

        try {
            Object khsInstance = getKhsInstance(plugin);
            if (khsInstance == null) return null;

            Object gameInstance = khsInstance.getClass().getMethod("getGame").invoke(khsInstance);
            if (gameInstance == null) return null;

            Object teamsInstance = gameInstance.getClass().getMethod("getTeams").invoke(gameInstance);
            if (teamsInstance == null) return null;

            return new KenshinHook(khsInstance, gameInstance, teamsInstance);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Get Kenshin Game Status.
     * Values: LOBBY, HIDING, SEEKING, FINISHED
     */
    public GameStatus getGameStatus() {
        if (gameInstance == null) return null;

        try {
            Object statusObj = gameInstance.getClass().getMethod("getStatus").invoke(gameInstance);
            if (statusObj == null) return null;

            String statusName = statusObj.toString();
            return GameStatus.valueOf(statusName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Check if player is a hider.
     */
    public boolean isHider(UUID playerUuid) {
        if (teamsInstance == null || playerUuid == null) return false;

        try {
            Boolean result = (Boolean) teamsInstance.getClass()
                    .getMethod("isHider", UUID.class)
                    .invoke(teamsInstance, playerUuid);
            return result != null && result;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Check if player is a seeker.
     */
    public boolean isSeeker(UUID playerUuid) {
        if (teamsInstance == null || playerUuid == null) return false;

        try {
            Boolean result = (Boolean) teamsInstance.getClass()
                    .getMethod("isSeeker", UUID.class)
                    .invoke(teamsInstance, playerUuid);
            return result != null && result;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Check if player is a spectator.
     */
    public boolean isSpectator(UUID playerUuid) {
        if (teamsInstance == null || playerUuid == null) return false;

        try {
            Boolean result = (Boolean) teamsInstance.getClass()
                    .getMethod("isSpectator", UUID.class)
                    .invoke(teamsInstance, playerUuid);
            return result != null && result;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Check if player is in any Hide & Seek team (hider/seeker/spectator).
     */
    public boolean isInGame(UUID playerUuid) {
        return isHider(playerUuid) || isSeeker(playerUuid) || isSpectator(playerUuid);
    }

    /**
     * Get current H&S map.
     */
    public Object getCurrentMap() {
        if (gameInstance == null) return null;

        try {
            return gameInstance.getClass().getMethod("getMap").invoke(gameInstance);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getKhsInstance(Plugin plugin) {
        try {
            Object bukkit = plugin.getClass().getMethod("getKhs").invoke(plugin);
            return bukkit;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public enum GameStatus {
        LOBBY, HIDING, SEEKING, FINISHED
    }
}
