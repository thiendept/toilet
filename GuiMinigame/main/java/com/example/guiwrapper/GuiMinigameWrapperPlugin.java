package com.example.guiwrapper;

import com.example.guiwrapper.economy.EconomyService;
import com.example.guiwrapper.hotbar.HotbarManager;
import com.example.guiwrapper.hotbar.HotbarRestoreListener;
import com.example.guiwrapper.core.LeaveCommand;
import com.example.guiwrapper.api.BedWarsApi;
import com.example.guiwrapper.api.SkyWarsApi;
import com.example.guiwrapper.core.PracticeManager;
import com.example.guiwrapper.hotbar.HotbarClickListener;
import com.example.guiwrapper.gui.GamesMenu;
import com.example.guiwrapper.gui.GuiInventoryListener;
import com.example.guiwrapper.integrations.kenshin.HideAndSeekAddonListener;
import com.example.guiwrapper.listener.IslandLobbyProtectionListener;
import com.example.guiwrapper.stats.StatsService;
import com.example.guiwrapper.util.PluginChecks;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin entry.
 * This plugin is ONLY a GUI wrapper + practice mode.
 */
public final class GuiMinigameWrapperPlugin extends JavaPlugin {

    private BedWarsApi bedWarsApi;
    private SkyWarsApi skyWarsApi;
    private StatsService statsService;
    private PracticeManager practiceManager;
    private EconomyService economyService;

    @Override
    public void onEnable() {
        // Plugin checks
        saveDefaultConfig();
        boolean bedwarsPresent = PluginChecks.isPluginPresent(this, "BedWars");
        boolean skywarsPresent = PluginChecks.isPluginPresent(this, "MythicSkywars");

        bedWarsApi = new BedWarsApi(this, bedwarsPresent);
        skyWarsApi = new SkyWarsApi(this, skywarsPresent);

        statsService = new StatsService(bedWarsApi, skyWarsApi);
        practiceManager = new PracticeManager(this);
        economyService = EconomyService.create(this, null);

        if (economyService != null && economyService.isEnabled()) {
            getLogger().info("Economy integration active: " + economyService.getProviderName());
        } else {
            getLogger().info("No compatible economy provider found for shop purchases.");
        }

        Bukkit.getPluginManager().registerEvents(practiceManager, this);
        Bukkit.getPluginManager().registerEvents(
                new GuiInventoryListener(statsService, practiceManager, bedWarsApi, skyWarsApi, economyService),
                this
        );
        Bukkit.getPluginManager().registerEvents(
                new HotbarRestoreListener(this, practiceManager),
                this
        );
        Bukkit.getPluginManager().registerEvents(
                new HotbarClickListener(statsService, practiceManager, bedWarsApi, skyWarsApi, economyService),
                this
        );
        Bukkit.getPluginManager().registerEvents(new IslandLobbyProtectionListener(), this);
        Bukkit.getPluginManager().registerEvents(new HideAndSeekAddonListener(), this);

        // Give hotbar items on enable to everyone online.
        Bukkit.getOnlinePlayers().forEach(com.example.guiwrapper.hotbar.HotbarManager::giveRequiredItems);


        getCommand("games").setExecutor(this::onCommand);
        getCommand("stats").setExecutor(this::onCommand);
        getCommand("setspawn").setExecutor(this::onCommand);
        getCommand("leave").setExecutor(new com.example.guiwrapper.core.LeaveCommand(practiceManager));
        getCommand("leavegame").setExecutor(new com.example.guiwrapper.core.LeaveGameCommand(practiceManager));



    }

    @Override
    public void onDisable() {
        if (practiceManager != null) {
            practiceManager.shutdown();
        }
    }

    public Location getLobbySpawn() {
        if (!getConfig().contains("lobby-spawn.world")) return null;
        String worldName = getConfig().getString("lobby-spawn.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        return new Location(
                world,
                getConfig().getDouble("lobby-spawn.x"),
                getConfig().getDouble("lobby-spawn.y"),
                getConfig().getDouble("lobby-spawn.z"),
                (float) getConfig().getDouble("lobby-spawn.yaw"),
                (float) getConfig().getDouble("lobby-spawn.pitch")
        );
    }

    public void setLobbySpawn(Location location) {
        if (location == null || location.getWorld() == null) return;
        getConfig().set("lobby-spawn.world", location.getWorld().getName());
        getConfig().set("lobby-spawn.x", location.getX());
        getConfig().set("lobby-spawn.y", location.getY());
        getConfig().set("lobby-spawn.z", location.getZ());
        getConfig().set("lobby-spawn.yaw", location.getYaw());
        getConfig().set("lobby-spawn.pitch", location.getPitch());
        saveConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command must be run by a player.");
            return true;
        }

        return switch (command.getName().toLowerCase()) {
            case "games" -> {
                GamesMenu.open(player, statsService, practiceManager, bedWarsApi, skyWarsApi);
                yield true;
            }
            case "stats" -> {
                String targetName = args.length >= 1 ? args[0] : player.getName();
                Player target = Bukkit.getPlayerExact(targetName);
                if (target == null) {
                    player.sendMessage("§cNgười chơi không online: " + targetName);
                    yield true;
                }
                statsService.sendStats(player, target);
                yield true;
            }
            case "setspawn" -> {
                if (args.length == 1 && args[0].equalsIgnoreCase("lobby")) {
                    setLobbySpawn(player.getLocation());
                    player.sendMessage("§aLobby spawn đã được lưu vào config.yml.");
                } else {
                    player.sendMessage("§cUsage: /setspawn lobby");
                }
                yield true;
            }
            default -> false;
        };
    }
}

