package com.example.guiwrapper.listener;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public final class IslandLobbyProtectionListener implements Listener {

    private static final String ISLAND_WORLD = "island";
    private static final double LOBBY_X = 11.521D;
    private static final double LOBBY_Y = 76.0D;
    private static final double LOBBY_Z = -13.06D;
    private static final float LOBBY_YAW = -5.0F;
    private static final float LOBBY_PITCH = -1.0F;

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!isIsland(player)) {
            return;
        }

        if (event.getCause() == EntityDamageEvent.DamageCause.FALL || event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
            if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
                teleportToIslandLobby(player);
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!isIsland(player)) {
            return;
        }

        if (player.getLocation().getY() <= 0.0D) {
            teleportToIslandLobby(player);
        }
    }

    private void teleportToIslandLobby(Player player) {
        World world = Bukkit.getWorld(ISLAND_WORLD);
        if (world == null) {
            return;
        }

        Location lobby = new Location(world, LOBBY_X, LOBBY_Y, LOBBY_Z, LOBBY_YAW, LOBBY_PITCH);
        if (player.getLocation().getWorld() == null || !player.getLocation().getWorld().getName().equalsIgnoreCase(ISLAND_WORLD)) {
            return;
        }

        player.teleport(lobby);
    }

    private boolean isIsland(Player player) {
        return player != null && player.getWorld() != null && player.getWorld().getName().equalsIgnoreCase(ISLAND_WORLD);
    }
}
