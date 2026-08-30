package com.example.guiwrapper.gui;

import com.example.guiwrapper.economy.EconomyService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class ShopMenu {

    public static void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8» §aCửa hàng");

        inv.setItem(11, createMenuItem(Material.NAME_TAG, "§bRanks", List.of(
                "§7Click trái/phải để mở rank menu"
        )));
        inv.setItem(13, createMenuItem(Material.PLAYER_HEAD, "§6Trang Cá Nhân", List.of(
                "§7Xem và dùng các potion bạn đã mua"
        )));
        inv.setItem(15, createMenuItem(Material.POTION, "§aPotions", List.of(
                "§7Click trái/phải để mở cửa hàng potion"
        )));

        player.openInventory(inv);
    }

    public static void handleClick(InventoryClickEvent e, Player player, EconomyService economyService) {
        e.setCancelled(true);
        if (e.getCurrentItem() == null || e.getCurrentItem().getType().isAir()) return;

        switch (e.getRawSlot()) {
            case 11 -> openRanks(player);
            case 13 -> openProfile(player, economyService);
            case 15 -> PotionShopMenu.open(player);
            default -> {
            }
        }
    }

    private static void openProfile(Player player, EconomyService economyService) {
        ProfileMenu.open(player, economyService);
    }

    private static void openRanks(Player player) {
        player.closeInventory();
        player.performCommand("axrankmenu");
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
