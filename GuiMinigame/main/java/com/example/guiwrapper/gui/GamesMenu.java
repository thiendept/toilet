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
import java.util.Arrays;
import java.util.List;

/**
 * Main /games menu.
 */
public final class GamesMenu {

    public static void open(Player player,
                             StatsService statsService,
                             PracticeManager practiceManager,
                             BedWarsApi bedWarsApi,
                             SkyWarsApi skyWarsApi) {

        Inventory inv = Bukkit.createInventory(null, 45, "§8» §9Trò chơi");

        inv.setItem(11, createMenuItem(Material.RED_BED, "§aBedWars", Arrays.asList("§7Click để tham gia BedWars")));
        inv.setItem(13, createMenuItem(Material.ENDER_EYE, "§bSkyWars", Arrays.asList("§7Click để tham gia SkyWars")));
        inv.setItem(15, createMenuItem(Material.SPYGLASS, "§eHide & Seek", Arrays.asList("§7Click để tham gia Hide & Seek")));
        inv.setItem(22, createMenuItem(Material.GLASS_PANE, "§e§l^MINIGAME", Arrays.asList("§7▼ SURVIVAL")));
        inv.setItem(31, createMenuItem(Material.NETHER_STAR, "§dSMP Tu Tiên", Arrays.asList("§7Click để tham gia SMP Tu Tiên")));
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
            case 11 -> joinBedWars(player);
            case 13 -> joinSkyWars(player);
            case 15 -> joinHideAndSeek(player);
            case 31 -> joinSMPTuTien(player);
            default -> {
            }
        }
    }

    private static void joinBedWars(Player player) {
        player.closeInventory();
        player.sendMessage("§aĐang chuyển tới Bedwar_lobby...");
        player.performCommand("mvtp Bedwar_lobby");
    }

    private static void joinSkyWars(Player player) {
        player.closeInventory();
        player.sendMessage("§aĐang chuyển tới lobby SkyWars...");
        player.performCommand("rsw lobby");
    }
    private static void joinHideAndSeek(Player player) {
        player.closeInventory();
        player.sendMessage("§aĐang chuyển tới lobby Hide And Seek...");
        player.performCommand("mvtp island");
    }
    private static void joinSMPTuTien(Player player) {
        player.closeInventory();
        player.sendMessage("§aĐang chuyển tới SMP tu tiên...");
        player.performCommand("mvtp tutien");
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

