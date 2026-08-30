package com.example.guiwrapper.gui;

import com.example.guiwrapper.api.BedWarsApi;
import com.example.guiwrapper.api.BedWarsStats;
import com.example.guiwrapper.api.SkyWarsApi;
import com.example.guiwrapper.api.SkyWarsStats;
import com.mojang.authlib.GameProfile;
import org.bukkit.Material;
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
 */
public final class PersonalHeadItem {

    private PersonalHeadItem() {}

    public static ItemStack create(Player player, BedWarsApi bedWarsApi, SkyWarsApi skyWarsApi) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta == null) return head;

        meta.setDisplayName("§f" + player.getName());

        List<String> lore = new ArrayList<>();

        lore.add("§8» §7BedWars");
        Optional<BedWarsStats> bw = bedWarsApi.getStats(player);
        lore.add("§6Wins: §e" + bw.map(BedWarsStats::wins).orElse(0));
        lore.add("§fKills: §e" + bw.map(BedWarsStats::kills).orElse(0));
        lore.add("§cBedsBroken: §e" + bw.map(BedWarsStats::bedsBroken).orElse(0));

        lore.add(" ");
        lore.add("§8» §7SkyWars");

        Optional<SkyWarsStats> sw = skyWarsApi.getStats(player);
        lore.add("§6Wins: §e" + sw.map(SkyWarsStats::wins).orElse(0));
        lore.add("§fKills: §e" + sw.map(SkyWarsStats::kills).orElse(0));
        lore.add("§bGames: §e" + sw.map(SkyWarsStats::gamesPlayed).orElse(0));

        meta.setLore(lore);

        // Paper 1.26 supports setOwningPlayer
        try {
            meta.setOwningPlayer(player);
        } catch (Throwable ignored) {
            // Fallback: reflection profile injection
            try {
                Field profileField = meta.getClass().getDeclaredField("profile");
                profileField.setAccessible(true);
                GameProfile profile = new GameProfile(UUID.randomUUID(), player.getName());
                profileField.set(meta, profile);
            } catch (Throwable ignored2) {
                // ignore
            }
        }

        head.setItemMeta(meta);
        return head;
    }
}

