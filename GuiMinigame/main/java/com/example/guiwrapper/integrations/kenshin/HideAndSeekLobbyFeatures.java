package com.example.guiwrapper.integrations.kenshin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.List;

/**
 * Hide & Seek lobby features addon.
 * Handles custom hotbar, scoreboard, and teleport logic for island lobby.
 */
public final class HideAndSeekLobbyFeatures {

    private static final String ISLAND_WORLD = "island";
    private static final double LOBBY_X = 11.521D;
    private static final double LOBBY_Y = 76.0D;
    private static final double LOBBY_Z = -13.06D;
    private static final float LOBBY_YAW = -5.0F;
    private static final float LOBBY_PITCH = -1.0F;

    private static final String ITEM_ID_NAMESPACE = "hs_addon";
    private static final String ITEM_ID_KEY = "hs_item_id";

    private HideAndSeekLobbyFeatures() {}

    /**
     * Get island lobby location.
     */
    public static Location getLobbyLocation() {
        World world = Bukkit.getWorld(ISLAND_WORLD);
        if (world == null) return null;
        return new Location(world, LOBBY_X, LOBBY_Y, LOBBY_Z, LOBBY_YAW, LOBBY_PITCH);
    }

    /**
     * Check if player is in island world.
     */
    public static boolean isInIsland(Player player) {
        return player != null && player.getWorld() != null 
                && player.getWorld().getName().equalsIgnoreCase(ISLAND_WORLD);
    }

    /**
     * Teleport player to island lobby.
     */
    public static void teleportToLobby(Player player) {
        Location lobby = getLobbyLocation();
        if (lobby != null && player != null) {
            player.teleport(lobby);
        }
    }

    /**
     * Give Hide & Seek lobby hotbar to player.
     */
    public static void giveHideAndSeekHotbar(Player player) {
        if (player == null || !isInIsland(player)) {
            return;
        }

        player.getInventory().clear();

        player.getInventory().setItem(0, createHsItem(Material.COMPASS, "§eChọn đội", "hs_choose_team"));
        player.getInventory().setItem(1, createHsItem(Material.BOOK, "§aHướng dẫn", "hs_help"));
        player.getInventory().setItem(2, createHsItem(Material.SPYGLASS, "§bThông tin", "hs_info"));
        player.getInventory().setItem(3, createHsItem(Material.GOLD_NUGGET, "§6Phần thưởng", "hs_reward"));
        player.getInventory().setItem(8, createHsItem(Material.SLIME_BALL, "§cVề Lobby", "hs_return"));

        player.updateInventory();
    }

    /**
     * Apply Hide & Seek lobby scoreboard.
     */
    public static void applyLobbyScoreboard(Player player) {
        if (player == null || !isInIsland(player)) {
            return;
        }

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;

        Scoreboard board = manager.getNewScoreboard();
        Objective objective = board.registerNewObjective("hs_lobby", "dummy", "§e§lHIDE & SEEK");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        List<String> lines = List.of(
                "§e§lBettaMC",
                " ",
                "§7Online: §f" + Bukkit.getOnlinePlayers().size(),
                " ",
                "§7Rank: §fPlayer",
                "§7Level: §f" + player.getLevel(),
                " ",
                " ",
                "§7Coins: §e0",
                " ",
                "§ebettamc.nvnmc.asia:26085"
        );

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String safeLine = line.length() > 40 ? line.substring(0, 40) : line;
            objective.getScore(safeLine).setScore(lines.size() - i);
        }

        player.setScoreboard(board);
    }

    /**
     * Clear Hide & Seek scoreboard.
     */
    public static void clearScoreboard(Player player) {
        if (player == null) return;

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager != null) {
            player.setScoreboard(manager.getNewScoreboard());
        }
    }

    /**
     * Check if item is a Hide & Seek addon item.
     */
    public static boolean isHideAndSeekAddonItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        try {
            org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(ITEM_ID_NAMESPACE, ITEM_ID_KEY);
            String id = meta.getPersistentDataContainer().get(key, org.bukkit.persistence.PersistentDataType.STRING);
            return id != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Get Hide & Seek addon item ID.
     */
    public static String getHideAndSeekItemId(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        try {
            org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(ITEM_ID_NAMESPACE, ITEM_ID_KEY);
            return meta.getPersistentDataContainer().get(key, org.bukkit.persistence.PersistentDataType.STRING);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ItemStack createHsItem(Material material, String displayName, String id) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(displayName);
            meta.setLore(List.of("§8Kenshin H&S Addon"));

            try {
                org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(ITEM_ID_NAMESPACE, ITEM_ID_KEY);
                meta.getPersistentDataContainer().set(key, org.bukkit.persistence.PersistentDataType.STRING, id);
            } catch (Throwable ignored) {
            }

            item.setItemMeta(meta);
        }

        return item;
    }
}
