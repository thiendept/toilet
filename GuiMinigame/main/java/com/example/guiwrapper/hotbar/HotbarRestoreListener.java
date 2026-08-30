package com.example.guiwrapper.hotbar;

import com.example.guiwrapper.core.PracticeManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public final class HotbarRestoreListener implements Listener {

    private final Plugin plugin;
    private final PracticeManager practiceManager;

    public HotbarRestoreListener(Plugin plugin, PracticeManager practiceManager) {
        this.plugin = plugin;
        this.practiceManager = practiceManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (practiceManager != null && practiceManager.isInPractice(player)) return;

        // If lobby spawn is configured, teleport player there on join
        if (plugin instanceof JavaPlugin jp && jp.getConfig().contains("lobby-spawn.world")) {
            String worldName = jp.getConfig().getString("lobby-spawn.world", "world");
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                Location lobby = new Location(
                        world,
                        jp.getConfig().getDouble("lobby-spawn.x"),
                        jp.getConfig().getDouble("lobby-spawn.y"),
                        jp.getConfig().getDouble("lobby-spawn.z"),
                        (float) jp.getConfig().getDouble("lobby-spawn.yaw"),
                        (float) jp.getConfig().getDouble("lobby-spawn.pitch")
                );
                player.teleport(lobby);
                giveRequiredHotbarLater(player);
                return;
            }
        }

        if (player.getWorld() != null && isBedWarsLobbyWorld(player.getWorld().getName())) {
            giveBedWarsLobbyHotbarLater(player);
            clearHideAndSeekScoreboard(player);
        } else if (player.getWorld() != null && isIslandLobbyWorld(player.getWorld().getName())) {
            giveHideAndSeekLobbyHotbarLater(player);
            applyHideAndSeekLobbyScoreboard(player);
        } else if (player.getWorld() != null && isGuiWorld(player.getWorld().getName())) {
            giveRequiredHotbarLater(player);
            applyWorldTablist(player);
            clearHideAndSeekScoreboard(player);
        } else {
            removeGuiHotbarLater(player);
            clearTablist(player);
            clearHideAndSeekScoreboard(player);
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (event.getRespawnLocation() != null && event.getRespawnLocation().getWorld() != null &&
                isIslandLobbyWorld(event.getRespawnLocation().getWorld().getName())) {
            giveHideAndSeekLobbyHotbarLater(event.getPlayer());
            applyHideAndSeekLobbyScoreboard(event.getPlayer());
        } else if (event.getRespawnLocation() != null && event.getRespawnLocation().getWorld() != null &&
                isGuiWorld(event.getRespawnLocation().getWorld().getName())) {
            giveRequiredHotbarLater(event.getPlayer());
            applyWorldTablist(event.getPlayer());
            clearHideAndSeekScoreboard(event.getPlayer());
        } else {
            removeGuiHotbarLater(event.getPlayer());
            clearTablist(event.getPlayer());
            clearHideAndSeekScoreboard(event.getPlayer());
        }
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        if (event.getPlayer() == null) return;

        String newWorld = event.getPlayer().getWorld() != null ? event.getPlayer().getWorld().getName() : "";
        if (isBedWarsLobbyWorld(newWorld)) {
            giveBedWarsLobbyHotbarLater(event.getPlayer());
            clearTablist(event.getPlayer());
            clearHideAndSeekScoreboard(event.getPlayer());
        } else if (isIslandLobbyWorld(newWorld)) {
            giveHideAndSeekLobbyHotbarLater(event.getPlayer());
            clearTablist(event.getPlayer());
            applyHideAndSeekLobbyScoreboard(event.getPlayer());
        } else if (isGuiWorld(newWorld)) {
            giveRequiredHotbarLater(event.getPlayer());
            applyWorldTablist(event.getPlayer());
            clearHideAndSeekScoreboard(event.getPlayer());
        } else {
            removeGuiHotbarLater(event.getPlayer());
            clearTablist(event.getPlayer());
            clearHideAndSeekScoreboard(event.getPlayer());
        }
    }

    private void giveRequiredHotbarLater(Player player) {
        if (practiceManager != null && practiceManager.isInPractice(player)) {
            return;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                player.getInventory().clear();
                HotbarManager.giveRequiredItems(player);
            }
        }.runTaskLater(plugin, 1L);
    }

    private void applyWorldTablist(Player player) {
        if (player == null) {
            return;
        }

        String header = "§6§lBettaMC";
        String footer = "§7Chào mừng bạn đến với thế giới §aworld";
        sendTablist(player, header, footer);
    }

    private void clearTablist(Player player) {
        if (player == null) {
            return;
        }

        sendTablist(player, "", "");
    }

    private void sendTablist(Player player, String header, String footer) {
        try {
            Class<?> playerClass = player.getClass();
            java.lang.reflect.Method method = playerClass.getMethod("sendPlayerListHeaderFooter", String.class, String.class);
            method.invoke(player, header, footer);
            return;
        } catch (ReflectiveOperationException ignored) {
            // Fall through to try the Adventure Component signature.
        }

        try {
            Class<?> playerClass = player.getClass();
            java.lang.reflect.Method method = playerClass.getMethod("sendPlayerListHeaderFooter", Component.class, Component.class);
            Component headerComponent = LegacyComponentSerializer.legacySection().deserialize(header);
            Component footerComponent = LegacyComponentSerializer.legacySection().deserialize(footer);
            method.invoke(player, headerComponent, footerComponent);
        } catch (ReflectiveOperationException ignored) {
            // Fallback: ignore if the server implementation does not support either method.
        }
    }

    private void giveBedWarsLobbyHotbarLater(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                HotbarManager.giveBedWarsLobbyItems(player);
            }
        }.runTaskLater(plugin, 1L);
    }

    private void giveHideAndSeekLobbyHotbarLater(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                HotbarManager.giveHideAndSeekLobbyItems(player);
            }
        }.runTaskLater(plugin, 1L);
    }

    private void applyHideAndSeekLobbyScoreboard(Player player) {
        if (player == null || player.getWorld() == null || !isIslandLobbyWorld(player.getWorld().getName())) {
            return;
        }

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            return;
        }

        Scoreboard board = manager.getNewScoreboard();
        Objective objective = board.registerNewObjective("hs_lobby_board", "dummy", "§e§lHIDE & SEEK");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        java.util.List<String> lines = java.util.List.of(
                "§e§lHIDE & SEEK",
                " ",
                "§7Online: §f" + Bukkit.getOnlinePlayers().size(),
                " ",
                "§7Rank: §f" + resolveRank(player),
                "§7Level: §f" + player.getLevel(),
                " ",
                "§eHIDE & SEEK",
                "§7▶ Chọn game bằng NPC",
                " ",
                "§7Coins: §e" + resolveCoins(player),
                " ",
                "§ewww.yourserver.com"
        );

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String safeLine = line.length() > 40 ? line.substring(0, 40) : line;
            objective.getScore(safeLine).setScore(lines.size() - i);
        }

        player.setScoreboard(board);
    }

    private void clearHideAndSeekScoreboard(Player player) {
        if (player == null) {
            return;
        }
        player.setScoreboard(Bukkit.getScoreboardManager() != null ? Bukkit.getScoreboardManager().getNewScoreboard() : player.getScoreboard());
    }

    private String resolveRank(Player player) {
        if (player == null) {
            return "Player";
        }

        try {
            Class<?> luckPermsClass = Class.forName("net.luckperms.api.LuckPerms");
            if (luckPermsClass != null) {
                org.bukkit.plugin.Plugin plugin = Bukkit.getPluginManager().getPlugin("LuckPerms");
                if (plugin != null) {
                    Object api = plugin.getClass().getMethod("getApiInstance").invoke(plugin);
                    if (api != null) {
                        Object user = api.getClass().getMethod("getUser", java.util.UUID.class).invoke(api, player.getUniqueId());
                        if (user != null) {
                            Object group = user.getClass().getMethod("getPrimaryGroup").invoke(user);
                            if (group instanceof String s && !s.isBlank()) {
                                return s;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return "Player";
    }

    private int resolveCoins(Player player) {
        if (player == null) {
            return 0;
        }

        try {
            if (Bukkit.getPluginManager().getPlugin("ExcellentEconomy") != null) {
                Object api = Bukkit.getPluginManager().getPlugin("ExcellentEconomy").getClass().getMethod("getAPI").invoke(Bukkit.getPluginManager().getPlugin("ExcellentEconomy"));
                if (api != null) {
                    Object value = api.getClass().getMethod("getBalance", org.bukkit.entity.Player.class, String.class).invoke(api, player, "default");
                    if (value instanceof Number num) {
                        return num.intValue();
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return 0;
    }

    private void removeGuiHotbarLater(Player player) {
        if (practiceManager != null && practiceManager.isInPractice(player)) {
            return;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
                    if (HotbarManager.getOurId(player.getInventory().getItem(slot)) != null) {
                        player.getInventory().setItem(slot, null);
                    }
                }
            }
        }.runTaskLater(plugin, 1L);
    }

    private boolean isBedWarsLobbyWorld(String worldName) {
        return "Bedwar_lobby".equalsIgnoreCase(worldName);
    }

    private boolean isIslandLobbyWorld(String worldName) {
        return "island".equalsIgnoreCase(worldName);
    }

    private boolean isGuiWorld(String worldName) {
        return "world".equalsIgnoreCase(worldName);
    }
}
