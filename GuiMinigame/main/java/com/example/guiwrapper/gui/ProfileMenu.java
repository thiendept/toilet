package com.example.guiwrapper.gui;

import com.example.guiwrapper.economy.EconomyService;
import com.example.guiwrapper.profile.ProfileService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ProfileMenu {

    public static void open(Player player, EconomyService economyService) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8» §dTrang Cá Nhân");

        Map<String,Integer> purchases = ProfileService.loadPurchases(player);

        // Speed slot
        int speedLevel = purchases.getOrDefault("speed", 0);
        inv.setItem(11, createProfileItem(Material.POTION, "§aSpeed", List.of("§7Level: " + speedLevel, "§7Left: equip, Right: upgrade")));

        int jumpLevel = purchases.getOrDefault("jump", 0);
        inv.setItem(15, createProfileItem(Material.POTION, "§bJump", List.of("§7Level: " + jumpLevel, "§7Left: equip, Right: upgrade")));

        player.openInventory(inv);
    }

    public static void handleClick(InventoryClickEvent e, Player player, EconomyService economyService) {
        e.setCancelled(true);
        if (e.getCurrentItem() == null || e.getCurrentItem().getType().isAir()) return;

        int slot = e.getRawSlot();
        boolean left = e.getClick().isLeftClick();
        boolean right = e.getClick().isRightClick();

        if (slot == 11) {
            handlePotionAction(player, economyService, "speed", left, right);
        } else if (slot == 15) {
            handlePotionAction(player, economyService, "jump", left, right);
        }
    }

    private static void handlePotionAction(Player player, EconomyService economyService, String key, boolean left, boolean right) {
        int level = ProfileService.getPotionLevel(player, key);
        if (left) {
            if (level <= 0) {
                player.sendMessage("§cBạn chưa mua " + key + "!");
                return;
            }
            // equip via server command
            int cmdLevel = level - 1; // 0 for I, 1 for II
            String effect = key.equals("speed") ? "speed" : "jump_boost";
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "effect give " + player.getName() + " " + effect + " infinite " + cmdLevel);
            player.sendMessage("§aĐã áp dụng " + (key.equals("speed") ? "Speed" : "Jump Boost") + " cấp " + level);
            return;
        }
        if (right) {
            // upgrade
            if (level >= 2) {
                player.sendMessage("§cĐã đạt max cấp.");
                return;
            }
            double cost = (key.equals("speed") ? 50 : 50) * 1.5; // simple upgrade cost
            if (!economyService.isEnabled() || !economyService.hasBalance(player, cost)) {
                player.sendMessage("§cBạn không đủ tiền để nâng cấp.");
                return;
            }
            boolean ok = economyService.withdraw(player, cost);
            if (!ok) {
                player.sendMessage("§cKhông thể trừ tiền.");
                return;
            }
            ProfileService.setPotionLevel(player, key, level + 1);
            player.sendMessage("§aNâng cấp thành công " + key + " lên cấp " + (level + 1));
        }
    }

    private static ItemStack createProfileItem(Material material, String name, List<String> lore) {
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
