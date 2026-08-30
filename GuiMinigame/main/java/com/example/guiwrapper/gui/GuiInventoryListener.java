package com.example.guiwrapper.gui;

import com.example.guiwrapper.api.BedWarsApi;
import com.example.guiwrapper.api.SkyWarsApi;
import com.example.guiwrapper.core.PracticeManager;
import com.example.guiwrapper.economy.EconomyService;
import com.example.guiwrapper.gui.ShopMenu;
import com.example.guiwrapper.gui.PotionShopMenu;
import com.example.guiwrapper.gui.ProfileMenu;
import com.example.guiwrapper.hotbar.HotbarManager;
import com.example.guiwrapper.stats.StatsService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public final class GuiInventoryListener implements Listener {

    private final StatsService statsService;
    private final PracticeManager practiceManager;
    private final BedWarsApi bedWarsApi;
    private final SkyWarsApi skyWarsApi;
    private final EconomyService economyService;

    public GuiInventoryListener(StatsService statsService,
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
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        if (e.getView() == null || e.getView().getTitle() == null) return;

        if (isProtectedGuiItem(e.getCurrentItem()) || isProtectedGuiItem(e.getCursor())) {
            e.setCancelled(true);
            return;
        }

        String title = e.getView().getTitle();
        if (title.contains("Thông tin BedWars")) {
            BedWarsInfoMenu.handleClick(e, player);
        } else if (title.contains("Trò chơi")) {
            GamesMenu.handleClick(e, player, statsService, practiceManager, bedWarsApi, skyWarsApi);
        } else if (title.contains("BedWars")) {
            BedWarsMenu.handleClick(e, player, statsService, practiceManager, bedWarsApi, skyWarsApi);
        } else if (title.contains("Cửa hàng")) {
            ShopMenu.handleClick(e, player, economyService);
        } else if (title.contains("Trang Cá Nhân") || title.contains("Cá Nhân")) {
            ProfileMenu.handleClick(e, player, economyService);
        } else if (title.contains("Potions") || title.contains("Potion")) {
            // Handle potion shop clicks and prevent moving shop items
            PotionShopMenu.handleClick(e, player, economyService);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent e) {
        if (e.getView() == null || e.getView().getTitle() == null) return;
        if (isProtectedGuiItem(e.getCursor())) {
            e.setCancelled(true);
            return;
        }

        String title = e.getView().getTitle();
        if (title.contains("Trò chơi") || title.contains("BedWars") || title.contains("SkyWars") || title.contains("Cửa hàng") || title.contains("Potions") || title.contains("Potion") || title.contains("Trang Cá Nhân") || title.contains("Cá Nhân")) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent e) {
        if (isProtectedGuiItem(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cBạn không thể ném đồ GUI.");
        }
    }

    private static boolean isProtectedGuiItem(ItemStack item) {
        return HotbarManager.getOurId(item) != null;
    }
}
