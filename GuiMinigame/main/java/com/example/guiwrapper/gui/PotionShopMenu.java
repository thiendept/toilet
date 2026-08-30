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
import java.util.Locale;

public final class PotionShopMenu {

    public static void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8» §2Potions");

        inv.setItem(10, createPotionItem(Material.POTION, "§aSpeed I", List.of(
                "§7Giá: 50", "§7Click để mua"
        ), "speed1"));
        inv.setItem(12, createPotionItem(Material.POTION, "§aSpeed II", List.of(
                "§7Giá: 75", "§7Click để mua"
        ), "speed2"));
        inv.setItem(14, createPotionItem(Material.POTION, "§bJump I", List.of(
                "§7Giá: 50", "§7Click để mua"
        ), "jump1"));
        inv.setItem(16, createPotionItem(Material.POTION, "§bJump II", List.of(
                "§7Giá: 75", "§7Click để mua"
        ), "jump2"));

        player.openInventory(inv);
    }

    public static void handleClick(InventoryClickEvent e, Player player, EconomyService economyService) {
        e.setCancelled(true);
        if (e.getCurrentItem() == null || e.getCurrentItem().getType() == Material.AIR) return;

        String displayName = e.getCurrentItem().getItemMeta() == null ? "" : e.getCurrentItem().getItemMeta().getDisplayName();
        if (displayName == null) displayName = "";

        switch (e.getRawSlot()) {
            case 10 -> purchasePotion(player, economyService, "speed1", 50, "speed 1");
            case 12 -> purchasePotion(player, economyService, "speed2", 75, "speed 2");
            case 14 -> purchasePotion(player, economyService, "jump1", 50, "jump 1");
            case 16 -> purchasePotion(player, economyService, "jump2", 75, "jump 2");
            default -> {
            }
        }
    }

    private static void purchasePotion(Player player, EconomyService economyService, String potion, double cost, String display) {
        if (economyService == null || !economyService.isEnabled()) {
            player.sendMessage("§cCửa hàng tạm thời không khả dụng vì không tìm thấy hệ thống economy.");
            return;
        }

        if (!economyService.hasBalance(player, cost)) {
            player.sendMessage("§cBạn không đủ money để mua " + display + ". Cần " + cost + " money.");
            return;
        }

        boolean success = economyService.withdraw(player, cost);
        if (!success) {
            player.sendMessage("§cKhông thể trừ money của bạn. Vui lòng thử lại sau.");
            return;
        }

        // Record purchase in profile instead of giving a physical potion
        String base = potion.startsWith("speed") ? "speed" : "jump";
        int level = potion.endsWith("2") ? 2 : 1;
        com.example.guiwrapper.profile.ProfileService.setPotionLevel(player, base, level);
        player.sendMessage("§aBạn đã mua thành công " + display + " với giá " + cost + " money. Vào Trang Cá Nhân để dùng hoặc nâng cấp.");
        player.closeInventory();
    }

    private static ItemStack createPotionItemForPurchase(String potion) {
        Material material = Material.POTION;
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof org.bukkit.inventory.meta.PotionMeta potionMeta) {
            switch (potion) {
                case "speed1" -> potionMeta.setBasePotionData(new org.bukkit.potion.PotionData(org.bukkit.potion.PotionType.SWIFTNESS, false, false));
                case "speed2" -> potionMeta.setBasePotionData(new org.bukkit.potion.PotionData(org.bukkit.potion.PotionType.STRONG_SWIFTNESS, false, false));
                case "jump1" -> potionMeta.setBasePotionData(new org.bukkit.potion.PotionData(org.bukkit.potion.PotionType.LEAPING, false, false));
                case "jump2" -> potionMeta.setBasePotionData(new org.bukkit.potion.PotionData(org.bukkit.potion.PotionType.STRONG_LEAPING, false, false));
                default -> potionMeta.setBasePotionData(new org.bukkit.potion.PotionData(org.bukkit.potion.PotionType.FIRE_RESISTANCE, false, false));
            }
            potionMeta.setDisplayName("§dPotion " + potion.toUpperCase(Locale.ROOT));
            potionMeta.setLore(List.of("§7Potion mua từ cửa hàng"));
            item.setItemMeta(potionMeta);
        }
        return item;
    }

    private static ItemStack createPotionItem(Material material, String name, List<String> lore, String id) {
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
