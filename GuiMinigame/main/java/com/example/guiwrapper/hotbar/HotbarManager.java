package com.example.guiwrapper.hotbar;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import java.util.ArrayList;
import java.util.List;
import cat.freya.khs.Khs;
import cat.freya.khs.bukkit.KhsPlugin;
import cat.freya.khs.game.Game;
import cat.freya.khs.game.KhsMap;
import cat.freya.khs.game.Teams;
/**
 * Sets up the required 5 hotbar items.
 * Slot mapping:
 *  0 - Stats
 *  1 - Minigame
 *  2 - Tiện ích
 *  3 - Practice
 *  6 - Cửa hàng
 */
public final class HotbarManager {

    public static final int SLOT_STATS = 0;
    public static final int SLOT_GAMES = 1;
    public static final int SLOT_PRACTICE = 2;

    // Persistent keys to identify click targets.
    public static final String KEY_ID = "gmw-id";
    public static final String ID_STATS = "stats";
    public static final String ID_GAMES = "games";
    public static final String ID_UTILITIES = "utilities";
    public static final String ID_PRACTICE = "practice";
    public static final String ID_STORE = "store";
    public static final String ID_BEDWARS_STATS = "bedwars_stats";
    public static final String ID_BEDWARS_PLAY = "bedwars_play";
    public static final String ID_BEDWARS_LEAVE = "bedwars_leave";
    public static final String ID_HIDE_SEEK_CHOOSE_MAP = "hide_seek_choose_map";
    public static final String ID_HIDE_SEEK_MAP1 = "hide_seek_map1";
    public static final String ID_HIDE_SEEK_MAP2 = "hide_seek_map2";
    public static final String ID_HIDE_SEEK_HELP = "hide_seek_help";
    public static final String ID_HIDE_SEEK_INFO = "hide_seek_info";
    public static final String ID_HIDE_SEEK_RETURN_WORLD = "hide_seek_return_world";
    private HotbarManager() {}

    public static void giveRequiredItems(Player player) {
        PlayerInventory inv = player.getInventory();

        inv.setItem(SLOT_STATS, createItem(Material.PAPER, "§7Thông tin về BettaMC", List.of(
                "§8» §7Click trái/phải để xem thông tin riêng tư"
        ), ID_STATS));

        inv.setItem(SLOT_GAMES, createItem(Material.COMPASS, "§9Minigame", List.of(
                "§8» §7Click chuột phải để mở games"
        ), ID_GAMES));
        inv.setItem(SLOT_PRACTICE, createItem(Material.IRON_SWORD, "§ePractice", List.of(
                "§8» §7Click trái/phải để chơi practice"
        ), ID_PRACTICE));

        // Ensure hotbar update
        player.updateInventory();
    }

    public static void giveBedWarsLobbyItems(Player player) {
        PlayerInventory inv = player.getInventory();

        // Clear full inventory to avoid overlapping items from other worlds
        inv.clear();

        inv.setItem(0, createItem(Material.BOOK, "§7Thông tin BedWars", List.of(
            "§8» §7Click trái/phải để xem thông tin"
        ), ID_BEDWARS_STATS));

        inv.setItem(2, createItem(Material.NETHER_STAR, "§eTiện ích", List.of(
            "§8» §7Click trái/phải để mở gmenu"
        ), ID_UTILITIES));

        inv.setItem(4, createItem(Material.RED_BED, "§aChơi BedWars", List.of(
                "§8» §7Click để mở menu BedWars"
        ), ID_BEDWARS_PLAY));

        inv.setItem(6, createItem(Material.EMERALD, "§aCửa hàng", List.of(
                "§8» §7Click trái/phải để mở cửa hàng"
        ), ID_STORE));

        inv.setItem(8, createItem(Material.SLIME_BALL, "§cRời game", List.of(
                "§8» §7Click để quay về world"
        ), ID_BEDWARS_LEAVE));

        player.updateInventory();
    }

    public static void giveHideAndSeekLobbyItems(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();

        inv.setItem(0, createItem(Material.COMPASS, "§eChọn Map", List.of(
                "§7Mở menu lựa chọn map chính thức của Hide & Seek"
        ), ID_HIDE_SEEK_CHOOSE_MAP));
            event.setCancelled(true);
            HotbarManager.openHideAndSeekMapMenu(player);
            return;
}
        inv.setItem(1, createItem(Material.BOOK, "§aHướng dẫn", List.of(
                "§7Mở hướng dẫn Hide & Seek chính thức"
        ), ID_HIDE_SEEK_HELP));
        if (HotbarManager.isOurItem(
        event.getCurrentItem(),
        HotbarManager.ID_HIDE_SEEK_HELP)) {

        event.setCancelled(true);
        HotbarManager.openHideAndSeekHelp(player);
        return;
}
        inv.setItem(2, createItem(Material.SPYGLASS, "§bThông tin", List.of(
                "§7Xem thông tin chính thức của game"
        ), ID_HIDE_SEEK_INFO));
            if (HotbarManager.isOurItem(
        event.getCurrentItem(),
 kotlinx       HotbarManager.ID_HIDE_SEEK_INFO
             )) {
    event.setCancelled(true);

    if (event.getClickedInventory() != null
            && event.getClickedInventory().equals(event.getView().getBottomInventory())) {
        HotbarManager.openHideAndSeekInfo(player);
    }

    return;
}
        inv.setItem(8, createItem(Material.SLIME_BALL, "§cVề Lobby", List.of(
                "§7Quay về island lobby"
        ), ID_HIDE_SEEK_RETURN_WORLD));

        player.updateInventory();
    }
    private static Khs getHideAndSeek() {
    KhsPlugin plugin = (KhsPlugin) Bukkit.getPluginManager()
            .getPlugin("KenshinsHideAndSeek");

    if (plugin == null || !plugin.isEnabled()) {
        return null;
}

    return plugin.getKhs();
    }
    private static ItemStack createItem(Material material, String name, List<String> lore, String id) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(new ArrayList<>(lore));
            // Use persistent data container via ItemMeta#getPersistentDataContainer
            // Namespace cố định để tránh phụ thuộc tên plugin.
            meta.getPersistentDataContainer().set(
                    new org.bukkit.NamespacedKey("guiwrapper", KEY_ID),
                    org.bukkit.persistence.PersistentDataType.STRING,
                    id
            );
            item.setItemMeta(meta);
        }
        return item;
    }
    public static void openHideAndSeekInfo(Player player) {
    Inventory gui = Bukkit.createInventory(null, 45, "§8Thông tin Hide & Seek");

    Khs khs = getHideAndSeek();

    if (khs == null) {
        gui.setItem(22, createItem(
                Material.BARRIER,
                "§cHide & Seek",
                List.of(
                        "§7Không thể lấy thông tin",
                        "§7từ Hide & Seek."
                ),
                "hide_seek_info_error"
        ));

        gui.setItem(40, createItem(
                Material.BARRIER,
                "§cĐóng",
                List.of("§7Đóng menu"),
                "hide_seek_close"
        ));

        player.openInventory(gui);
        return;
    }

    Game game = khs.getGame();
    Teams teams = game.getTeams();

    int totalPlayers = teams.getUUIDs().size();
    int hiders = teams.getHiders().size();
    int seekers = teams.getSeekers().size();

    KhsMap currentMap = game.getMap();

    String currentMapName = "§7Không có";

    if (currentMap != null) {
        currentMapName = "§f" + currentMap.getName();
    }

    gui.setItem(10, createItem(
            Material.NAME_TAG,
            "§bTên game",
            List.of(
                    "§7Hide & Seek"
            ),
            "hide_seek_info_game"
    ));

    gui.setItem(12, createItem(
            Material.MAP,
            "§bSố lượng Map",
            List.of(
                    "§7Có §f" + khs.getMaps().size() + " §7map"
            ),
            "hide_seek_info_maps"
    ));

    gui.setItem(14, createItem(
            Material.COMPASS,
            "§bMap hiện tại",
            List.of(
                    "§7Map: " + currentMapName
            ),
            "hide_seek_info_current_map"
    ));

    gui.setItem(20, createItem(
            Material.PLAYER_HEAD,
            "§eNgười chơi",
            List.of(
                    "§7Đang tham gia: §f" + totalPlayers
            ),
            "hide_seek_info_players"
    ));

    gui.setItem(22, createItem(
            Material.SPYGLASS,
            "§aHider",
            List.of(
                    "§7Số Hider: §f" + hiders
            ),
            "hide_seek_info_hiders"
    ));

    gui.setItem(24, createItem(
            Material.IRON_SWORD,
            "§cSeeker",
            List.of(
                    "§7Số Seeker: §f" + seekers
            ),
            "hide_seek_info_seekers"
    ));

    gui.setItem(40, createItem(
            Material.BARRIER,
            "§cĐóng",
            List.of("§7Đóng menu"),
            "hide_seek_close"
    ));

    player.openInventory(gui);
}
    public static void openHideAndSeekMapMenu(Player player) {
    Inventory gui = Bukkit.createInventory(null, 45, "§8Chọn Map");

    // Map 1
    gui.setItem(20, createItem(
            Material.GRASS_BLOCK,
            "§aMap 1",
            List.of(
                    "§fmap1",
                    "",
                    "§eClick để tham gia"
            ),
            ID_HIDE_SEEK_MAP1
    ));

    // Map 2
    gui.setItem(24, createItem(
            Material.OAK_PLANKS,
            "§aMap 2",
            List.of(
                    "§fmap2",
                    "",
                    "§eClick để tham gia"
            ),
            ID_HIDE_SEEK_MAP2
    ));

    player.openInventory(gui);
}
public static void openHideAndSeekHelp(Player player) {
    Inventory gui = Bukkit.createInventory(null, 45, "§8Hướng dẫn Hide & Seek");

    gui.setItem(10, createItem(
            Material.PLAYER_HEAD,
            "§eHide & Seek là gì?",
            List.of(
                    "§7Một người chơi sẽ là §cSeeker",
                    "§7những người còn lại là §bHider.",
                    "",
                    "§7Hider phải §aẩn nấp",
                    "§7và tránh bị Seeker tìm thấy."
            ),
            "hide_seek_help_info"
    ));

    gui.setItem(12, createItem(
            Material.COMPASS,
            "§aCách chơi",
            List.of(
                    "§71. Chọn một map để tham gia.",
                    "§72. Chờ game bắt đầu.",
                    "§73. Hider tìm chỗ để ẩn.",
                    "§74. Seeker tìm và bắt Hider.",
                    "§75. Hết thời gian thì Hider thắng."
            ),
            "hide_seek_help_how_to_play"
    ));

    gui.setItem(14, createItem(
            Material.SPYGLASS,
            "§bHider",
            List.of(
                    "§7• Tìm vị trí để ẩn nấp.",
                    "§7• Không để Seeker phát hiện.",
                    "§7• Sống sót đến hết thời gian."
            ),
            "hide_seek_help_hider"
    ));

    gui.setItem(16, createItem(
            Material.IRON_SWORD,
            "§cSeeker",
            List.of(
                    "§7• Tìm những Hider đang ẩn.",
                    "§7• Đánh Hider để bắt họ.",
                    "§7• Bắt được càng nhiều càng tốt."
            ),
            "hide_seek_help_seeker"
    ));

    gui.setItem(40, createItem(
            Material.BARRIER,
            "§cĐóng",
            List.of(
                    "§7Click để đóng hướng dẫn."
            ),
            "hide_seek_help_close"
    ));

    player.openInventory(gui);
}
    public static boolean isOurItem(ItemStack item, String expectedId) {
        if (item == null || item.getType() == Material.AIR) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        // We don't know namespace here; try both common ones.
        for (String namespace : List.of("guiwrapper", "GuiMinigameWrapper")) {
            org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(namespace.toLowerCase(), KEY_ID);
            String val = meta.getPersistentDataContainer().get(key, org.bukkit.persistence.PersistentDataType.STRING);
            if (expectedId.equals(val)) return true;
        }
        return false;
    }

    public static String getOurId(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        for (String namespace : List.of("guiwrapper", "GuiMinigameWrapper")) {
            org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(namespace.toLowerCase(), KEY_ID);
            String val = meta.getPersistentDataContainer().get(key, org.bukkit.persistence.PersistentDataType.STRING);
            if (val != null) return val;
        }
        return null;
    }
}

