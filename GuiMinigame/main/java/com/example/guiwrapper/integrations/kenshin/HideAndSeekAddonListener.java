package com.example.guiwrapper.integrations.kenshin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Bukkit event listener for Hide & Seek addon.
 * Handles:
 * - Hotbar setup on world/game change
 * - Custom item clicks (prevent default Kenshin message)
 * - Void protection on island lobby
 * - Fall damage cancellation
 */
public final class HideAndSeekAddonListener implements Listener {

    private final KenshinHook kenshin;

    public HideAndSeekAddonListener() {
        this.kenshin = KenshinHook.getInstance();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!HideAndSeekLobbyFeatures.isInIsland(player)) {
            return;
        }

        // Setup hotbar for island
        Bukkit.getScheduler().runTaskLater(
                Bukkit.getPluginManager().getPlugin("GuiMinigameWrapper"),
                () -> setupIslandLobby(player),
                1L
        );
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();

        if (HideAndSeekLobbyFeatures.isInIsland(player)) {
            // Entered island - setup addon features
            Bukkit.getScheduler().runTaskLater(
                    Bukkit.getPluginManager().getPlugin("GuiMinigameWrapper"),
                    () -> setupIslandLobby(player),
                    1L
            );
        } else {
            // Left island - cleanup addon features
            HideAndSeekLobbyFeatures.clearScoreboard(player);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        // Check if it's a Hide & Seek addon item
        if (!HideAndSeekLobbyFeatures.isHideAndSeekAddonItem(item)) {
            return;
        }

        // Cancel event so Kenshin doesn't process it
        event.setCancelled(true);

        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        String itemId = HideAndSeekLobbyFeatures.getHideAndSeekItemId(item);
        if (itemId == null) {
            return;
        }

        switch (itemId) {
            case "hs_choose_team" -> player.performCommand("hideandseek");
            case "hs_help" -> player.performCommand("hideandseek help");
            case "hs_info" -> player.performCommand("hideandseek");
            case "hs_reward" -> player.performCommand("hideandseek");
            case "hs_return" -> player.performCommand("mvtp world");
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Only protect on island lobby
        if (!HideAndSeekLobbyFeatures.isInIsland(player)) {
            return;
        }

        // Check if player is in actual H&S game (via Kenshin API)
        if (kenshin != null && kenshin.isInGame(player.getUniqueId())) {
            // Player is in game - don't protect (let Kenshin handle it)
            return;
        }

        // Player is in lobby - cancel fall damage only
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
        }

        // Cancel void damage and teleport
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
            HideAndSeekLobbyFeatures.teleportToLobby(player);
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        // Only protect on island lobby
        if (!HideAndSeekLobbyFeatures.isInIsland(player)) {
            return;
        }

        // Check if player is in actual H&S game
        if (kenshin != null && kenshin.isInGame(player.getUniqueId())) {
            // Player is in game - don't protect
            return;
        }

        // Player fell into void - teleport back
        if (player.getLocation().getY() <= 0.0D) {
            HideAndSeekLobbyFeatures.teleportToLobby(player);
        }
    }

    private void setupIslandLobby(Player player) {
        if (player == null || !HideAndSeekLobbyFeatures.isInIsland(player)) {
            return;
        }

        HideAndSeekLobbyFeatures.giveHideAndSeekHotbar(player);
        HideAndSeekLobbyFeatures.applyLobbyScoreboard(player);
    }
}
