package com.example.guiwrapper.gui;

import com.example.guiwrapper.api.BedWarsStats;
import com.example.guiwrapper.stats.StatsService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public final class BedWarsInfoMenu {

    private static final String TITLE = "§8» §aThông tin BedWars";

    private BedWarsInfoMenu() {}

    public static void open(Player player, StatsService statsService) {
        Inventory inventory = Bukkit.createInventory(null, 27, TITLE);
        inventory.setItem(13, createPlayerHead(player, statsService));
        inventory.setItem(15, createPartyItem());
        player.openInventory(inventory);
    }

    public static void handleClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);
        if (event.getRawSlot() != 15 || event.getCurrentItem() == null
                || event.getCurrentItem().getType() != Material.ITEM_FRAME) return;

        player.sendMessage(new String[]{
                "§6§lTHÔNG TIN PARTY BEDWARS",
                "§e/bwparty invite <tên_người_chơi> §7- Mời người chơi vào party",
                "§e/bwparty kick <tên_người_chơi> §7- Đuổi người chơi khỏi party",
                "§e/bwparty disband §7- Giải tán party",
                "§e/bwparty accept §7- Chấp nhận lời mời party",
                "§e/bwparty decline §7- Từ chối lời mời hiện tại",
                "§e/bwparty leave §7- Rời party hiện tại",
                "§e/bwparty open §7- Mở party công khai, không cần lời mời",
                "§e/bwparty private §7- Chỉ cho phép party của bạn vào game riêng"
        });
    }

    private static ItemStack createPlayerHead(Player player, StatsService statsService) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        if (meta == null) return item;

        meta.setDisplayName("§f" + player.getName());
        BedWarsStats stats = statsService.getBedWarsStats(player).orElse(new BedWarsStats(0, 0, 0));
        meta.setLore(List.of(
                "§8» §7Thắng: §e" + stats.wins(),
                "§8» §7Kills: §e" + stats.kills(),
                "§8» §7Giường phá: §e" + stats.bedsBroken()
        ));
        meta.setOwningPlayer(player);
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createPartyItem() {
        ItemStack item = new ItemStack(Material.ITEM_FRAME);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§bParty BedWars");
            meta.setLore(new ArrayList<>(List.of(
                    "§8» §7Click trái/phải để xem lệnh party"
            )));
            item.setItemMeta(meta);
        }
        return item;
    }
}