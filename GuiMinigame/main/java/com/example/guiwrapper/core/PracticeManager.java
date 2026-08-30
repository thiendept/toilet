package com.example.guiwrapper.core;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;



import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Practice mode manager.
 * - Saves old inventory + location before entering practice.
 * - /leave command restores state after practice.
 *
 * Gameplay is simplified placeholders (bridge/TNT + aerial PvP) because
 * BedWars/SkyWars practice maps integration is not available via API.
 */
public class PracticeManager implements Listener {

    private final JavaPlugin plugin;

    // We keep snapshot per player.
    private final Map<UUID, Snapshot> snapshots = new HashMap<>();
    private final Map<UUID, PracticeType> active = new HashMap<>();

    public PracticeManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void shutdown() {
        // best-effort restore
        for (UUID id : snapshots.keySet()) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) restore(p);
        }
        snapshots.clear();
        active.clear();
    }

    public void openPracticeMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§ePractice");

        inv.setItem(10, menuItem(Material.IRON_INGOT, "§6Practice BedWars", new String[]{"§7Bridge + ném TNT"}));
        inv.setItem(12, menuItem(Material.IRON_SWORD, "§bPractice SkyWars", new String[]{"§7PvP trên không"}));
        player.openInventory(inv);
    }

    public void startPracticeBedWars(Player player) {
        enter(player, PracticeType.BEDWARS);
        // Mini-game setup (simplified)

        player.getInventory().clear();
        player.getInventory().addItem(new ItemStack(Material.IRON_BLOCK, 32));
        player.getInventory().addItem(new ItemStack(Material.TNT, 16));
        player.getInventory().addItem(new ItemStack(Material.FLINT_AND_STEEL));

        player.teleport(getBedwarsSpawn());
        player.setHealth(20.0);
        player.setFoodLevel(20);

        player.sendMessage("§aBắt đầu Practice BedWars!");
    }

    public void startPracticeSkyWars(Player player) {
        enter(player, PracticeType.SKYwars);
        // Mini-game setup (simplified)

        player.getInventory().clear();
        player.getInventory().addItem(new ItemStack(Material.DIAMOND_SWORD));
        player.getInventory().addItem(new ItemStack(Material.BOW));
        player.getInventory().addItem(new ItemStack(Material.ARROW, 32));

        player.teleport(getSkywarsSpawn());
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setFallDistance(0);
        player.sendMessage("§aBắt đầu Practice SkyWars!");
    }

    private void enter(Player player, PracticeType type) {
        // Save snapshot once.
        if (!snapshots.containsKey(player.getUniqueId())) {
            Snapshot snap = new Snapshot(player.getLocation().clone(), player.getInventory().getContents().clone(), player.getFoodLevel(), player.getHealth());
            snapshots.put(player.getUniqueId(), snap);
        }
        active.put(player.getUniqueId(), type);
        // Ensure hotbar items are not kept as-is when entering practice.
        // (Inventory will be overwritten in startPractice* anyway.)

    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        if (e.getView() == null) return;
        if (e.getCurrentItem() == null) return;

        // If clicking type items in menu
        if (e.getView().getTitle().contains("Practice")) {
            e.setCancelled(true);
            String name = e.getCurrentItem().getItemMeta() != null ? e.getCurrentItem().getItemMeta().getDisplayName() : "";
            if (name.contains("BedWars")) {
                startPracticeBedWars(player);
            } else if (name.contains("SkyWars")) {
                startPracticeSkyWars(player);
            }
        }
    }


    // Command /leave is required; we can register via plugin.yml later in main.
    public void leave(Player player) {
        restore(player);
        player.sendMessage("§cBạn đã rời khỏi trận practice! (mất đồ trong practice)");

    }




    private void restore(Player player) {
        UUID id = player.getUniqueId();
        Snapshot snap = snapshots.remove(id);
        active.remove(id);
        if (snap == null) {
            // still reset basic state
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
            return;
        }

        // Teleport back
        player.teleport(snap.location);

        // Restore inventory
        PlayerInventory inv = player.getInventory();
        inv.setContents(snap.contents);

        // Restore health/hunger
        player.setHealth(Math.min(20.0, snap.health));
        player.setFoodLevel(Math.min(20, snap.food));

    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (isImmortalWorld(player)) {
            event.setCancelled(true);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.setSaturation(20f);
            if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
                Location safeSpawn = getSafeSpawnForWorld(player);
                if (safeSpawn != null) {
                    player.teleport(safeSpawn);
                } else {
                    player.teleport(player.getWorld().getSpawnLocation());
                }
                player.setFallDistance(0f);
            }
            return;
        }

        // Practice mode: prevent damage entirely
        if (!isInPractice(player)) return;

        event.setCancelled(true);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (isImmortalWorld(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (isImmortalWorld(player) || isInPractice(player)) {
            event.setCancelled(true);
            player.setFoodLevel(20);
        }
    }

    private ItemStack menuItem(Material mat, String name, String[] lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(java.util.List.of(lore));
            it.setItemMeta(meta);
        }
        return it;
    }

    private Location getBedwarsSpawn() {
        // Fallback: world spawn (placeholder). Replace with real small map coordinates.
        return Bukkit.getWorlds().get(0).getSpawnLocation();
    }

    private Location getSkywarsSpawn() {
        // Fallback: world spawn.
        return Bukkit.getWorlds().get(0).getSpawnLocation().add(50, 20, 0);
    }

    private Location getLobbySpawnOrDefault() {
        String lobbyWorld = plugin.getConfig().getString("lobby-spawn.world", "world");
        World world = Bukkit.getWorld(lobbyWorld);
        if (world != null && plugin.getConfig().contains("lobby-spawn.world")) {
            return new Location(
                    world,
                    plugin.getConfig().getDouble("lobby-spawn.x"),
                    plugin.getConfig().getDouble("lobby-spawn.y"),
                    plugin.getConfig().getDouble("lobby-spawn.z"),
                    (float) plugin.getConfig().getDouble("lobby-spawn.yaw"),
                    (float) plugin.getConfig().getDouble("lobby-spawn.pitch")
            );
        }
        return Bukkit.getWorlds().get(0).getSpawnLocation();
    }

    private Location getSafeSpawnForWorld(Player player) {
        if (player.getWorld() == null) return null;

        String worldName = player.getWorld().getName();
        String configKey = "lobby-spawn";
        if ("Bedwar_lobby".equalsIgnoreCase(worldName)) {
            configKey = "bedwar-lobby-spawn";
        }

        if (!plugin.getConfig().contains(configKey + ".world")) {
            return null;
        }

        String targetWorldName = plugin.getConfig().getString(configKey + ".world", worldName);
        World targetWorld = Bukkit.getWorld(targetWorldName);
        if (targetWorld == null) {
            return null;
        }

        return new Location(
                targetWorld,
                plugin.getConfig().getDouble(configKey + ".x"),
                plugin.getConfig().getDouble(configKey + ".y"),
                plugin.getConfig().getDouble(configKey + ".z"),
                (float) plugin.getConfig().getDouble(configKey + ".yaw"),
                (float) plugin.getConfig().getDouble(configKey + ".pitch")
        );
    }

    private boolean isImmortalWorld(Player player) {
        if (player.getWorld() == null) return false;

        String worldName = player.getWorld().getName();
        List<String> immortalWorlds = plugin.getConfig().getStringList("immortal-worlds");
        if (!immortalWorlds.isEmpty()) {
            for (String immortalWorld : immortalWorlds) {
                if (worldName.equalsIgnoreCase(immortalWorld)) {
                    return true;
                }
            }
        }

        String immortalWorld = plugin.getConfig().getString("immortal-world", "");
        return !immortalWorld.isBlank() && worldName.equalsIgnoreCase(immortalWorld);
    }

    private enum PracticeType { BEDWARS, SKYwars }

    private static final class Snapshot {
        private final Location location;
        private final ItemStack[] contents;
        private final int food;
        private final double health;

        private Snapshot(Location location, ItemStack[] contents, int food, double health) {
            this.location = location;
            this.contents = contents;
            this.food = food;
            this.health = health;
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        if (!isInPractice(p)) return;
        // Best-effort restore so state doesn't survive across rejoin.
        restore(p);
    }

    // Exposed for command use
    public boolean isInPractice(Player p) {
        return active.containsKey(p.getUniqueId());
    }
}


