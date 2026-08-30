package com.example.guiwrapper.hotbar;

import com.example.guiwrapper.economy.EconomyService;
import com.example.guiwrapper.gui.BedWarsMenu;
import com.example.guiwrapper.gui.BedWarsInfoMenu;
import com.example.guiwrapper.gui.GamesMenu;
import com.example.guiwrapper.gui.ShopMenu;
import com.example.guiwrapper.stats.StatsService;
import com.example.guiwrapper.core.PracticeManager;
import com.example.guiwrapper.api.BedWarsApi;
import com.example.guiwrapper.api.SkyWarsApi;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Right-click handler for the 3 required hotbar items.
 */
public class HotbarClickListener implements Listener {

    private final StatsService statsService;
    private final PracticeManager practiceManager;
    private final BedWarsApi bedWarsApi;
    private final SkyWarsApi skyWarsApi;
    private final EconomyService economyService;

    public HotbarClickListener(StatsService statsService,
                                PracticeManager practiceManager,
                                BedWarsApi bedWarsApi,
                                SkyWarsApi skyWarsApi,
                                EconomyService economyService) {
        this.statsService = statsService;
        this.practiceManager = practiceManager;
        this.bedWarsApi = bedWarsApi;
        this.skyWarsApi = skyWarsApi;
        this.economyService = economyService;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {

        if (e.getHand() != EquipmentSlot.HAND) return;
        Action action = e.getAction();
        if (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK
                && action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = e.getPlayer();
        ItemStack item = e.getItem();
        if (item == null) return;

        String id = HotbarManager.getOurId(item);
        if (id == null) return;

        e.setCancelled(true);

        switch (id) {
            case HotbarManager.ID_STATS -> {
                sendBettaInfo(player);
            }
            case HotbarManager.ID_GAMES -> {
                GamesMenu.open(player, statsService, practiceManager, bedWarsApi, skyWarsApi);
            }
            case HotbarManager.ID_UTILITIES -> {
                player.performCommand("gmenu main");
            }
            case HotbarManager.ID_PRACTICE -> {
                player.performCommand("prac lobby");
            }
            case HotbarManager.ID_STORE -> {
                ShopMenu.open(player);
            }
            case HotbarManager.ID_BEDWARS_STATS -> {
                BedWarsInfoMenu.open(player, statsService);
            }
            case HotbarManager.ID_BEDWARS_PLAY -> {
                BedWarsMenu.open(player, statsService, practiceManager, bedWarsApi, skyWarsApi);
            }
            case HotbarManager.ID_BEDWARS_LEAVE -> {
                player.performCommand("mvtp world");
            }
            case HotbarManager.ID_HIDE_SEEK_CHOOSE_TEAM -> {
                player.performCommand("hideandseek");
            }
            case HotbarManager.ID_HIDE_SEEK_HELP -> {
                player.performCommand("hideandseek help");
            }
            case HotbarManager.ID_HIDE_SEEK_INFO -> {
                player.performCommand("hideandseek");
            }
            case HotbarManager.ID_HIDE_SEEK_REWARD -> {
                player.performCommand("hideandseek");
            }
            case HotbarManager.ID_HIDE_SEEK_RETURN_WORLD -> {
                player.performCommand("mvtp world");
            }
        }
    }

    private void teleportToIslandLobby(Player player) {
        if (player == null) return;

        World world = Bukkit.getWorld("island");
        if (world == null) {
            player.sendMessage("§cKhông tìm thấy world island.");
            return;
        }

    }

    private static void sendBettaInfo(Player player) {
        player.sendMessage(new String[]{
                "§6§lTHÔNG TIN BETTAMC",
                "§7Mục đích:",
                "§fTôi tạo BettaMC vì muốn có một server Minecraft đơn giản,",
                "§fổn định và vui vẻ để mọi người có thể cùng chơi và trải nghiệm.",
                " ",
                "§7Luật:",
                "§f• Không hack, cheat hoặc sử dụng phần mềm gian lận.",
                "§f• Không lợi dụng bug để trục lợi.",
                "§f• Không spam, quảng cáo hoặc gây rối.",
                "§f• Không xúc phạm hoặc làm phiền người khác.",
                "§f• Không phá hoại hoặc lừa đảo.",
                "§f• Tôn trọng Staff và người chơi.",
                "§f• Vi phạm sẽ bị xử lý tùy theo mức độ."
        });
    }
}

