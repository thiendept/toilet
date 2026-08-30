package com.example.guiwrapper.gui;

import com.example.guiwrapper.api.BedWarsApi;
import com.example.guiwrapper.api.SkyWarsApi;
import com.example.guiwrapper.core.PracticeManager;
import com.example.guiwrapper.stats.StatsService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class BedWarsMenu {

    public static void open(Player player,
                            StatsService statsService,
                            PracticeManager practiceManager,
                            BedWarsApi bedWarsApi,
                            SkyWarsApi skyWarsApi) {

        Inventory inv = Bukkit.createInventory(null, 9, "§8» §aBedWars");

        inv.setItem(1, createMenuItem(Material.DIAMOND_SWORD, "§a1v1", List.of(
                "§7Click để vào chế độ 1v1"
        )));
        inv.setItem(4, createMenuItem(Material.DIAMOND_HELMET, "§b2v2", List.of(
                "§7Click để vào chế độ 2v2"
        )));
        inv.setItem(7, createMenuItem(Material.IRON_HELMET, "§c4v4", List.of(
                "§7Click để vào chế độ 4v4"
        )));
        inv.setItem(8, createMenuItem(Material.ARROW, "§eQuay lại", List.of(
                "§7Trở về menu chính"
        )));

        player.openInventory(inv);
    }

    public static void handleClick(InventoryClickEvent e,
                                   Player player,
                                   StatsService statsService,
                                   PracticeManager practiceManager,
                                   BedWarsApi bedWarsApi,
                                   SkyWarsApi skyWarsApi) {
        e.setCancelled(true);
        if (e.getCurrentItem() == null || e.getCurrentItem().getType().isAir()) return;

        switch (e.getRawSlot()) {
            case 1 -> join1v1(player);
            case 4 -> join2v2(player);
            case 7 -> join4v4(player);
            case 8 -> GamesMenu.open(player, statsService, practiceManager, bedWarsApi, skyWarsApi);
            default -> {
            }
        }
    }

    private static void join1v1(Player player) {
        player.closeInventory();
        player.sendMessage("§aĐang tham gia 1v1...");
        player.performCommand("bw join bw_1v1_map");
    }
    private static void join2v2(Player player) {
    player.closeInventory();
    player.sendMessage("§aĐang tham gia 2v2...");
    player.performCommand("bw join bw_2v2_map");
    }
     private static void join4v4(Player player) {
     player.closeInventory();
     player.sendMessage("§aĐang tham gia 4v4...");
     player.performCommand("bw join test");
    }

    private static ItemStack createMenuItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(new ArrayList<>(lore));
            item.setItemMeta(meta);
        }
        return item;
    }
}
