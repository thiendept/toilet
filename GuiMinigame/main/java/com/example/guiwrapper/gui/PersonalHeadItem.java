package com.example.guiwrapper.gui;

import com.example.guiwrapper.api.BedWarsStats;
import com.example.guiwrapper.api.SkyWarsStats;
import com.example.guiwrapper.stats.StatsService;
import com.mojang.authlib.GameProfile;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Player head item showing personal stats in lore.
 * Note: skull owner profile injection uses reflection for compatibility.
 */
public final class PersonalHeadItem {

    private PersonalHeadItem() {}

    public static ItemStack create(Player player, StatsService statsService) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta == null) return head;

        // Display name
        meta.setDisplayName("§f" + player.getName());

        // Lore stats
        List<String> lore = new ArrayList<>();
        lore.add("§8» §7BedWars");

        Optional<BedWarsStats> bw = statsService.getBedWarsStats(player);
        int bwWins = bw.map(BedWarsStats::wins).orElse(0);
        int bwKills = bw.map(BedWarsStats::kills).orElse(0);
        int bwBeds = bw.map(BedWarsStats::bedsBroken).orElse(0);

        lore.add("§6Wins: §e" + bwWins);
        lore.add("§fKills: §e" + bwKills);
        lore.add("§cBedsBroken: §e" + bwBeds);

        lore.add(" ");
        lore.add("§8» §7SkyWars");

        Optional<SkyWarsStats> sw = statsService.getSkyWarsStats(player);
        int swWins = sw.map(SkyWarsStats::wins).orElse(0);
        int swKills = sw.map(SkyWarsStats::kills).orElse(0);
        int swPlayed = sw.map(SkyWarsStats::gamesPlayed).orElse(0);

        lore.add("§6Wins: §e" + swWins);
        lore.add("§fKills: §e" + swKills);
        lore.add("§bGames: §e" + swPlayed);

        meta.setLore(lore);

        // Set skull owner
        try {
            // Paper 1.26: use setOwningPlayer if available
            meta.setOwningPlayer(player);
        } catch (Throwable ignored) {
            // Fallback reflection
            try {
                Field profileField = meta.getClass().getDeclaredField("profile");
                profileField.setAccessible(true);
                GameProfile profile = new GameProfile(UUID.randomUUID(), player.getName());
                profileField.set(meta, profile);
            } catch (Throwable ignored2) {
            }
        }

        head.setItemMeta(meta);
        return head;
    }
}

