package com.example.guiwrapper.profile;

import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public final class ProfileService {

    private static final String KEY = "gmw-profile";

    private ProfileService() {}

    public static Map<String, Integer> loadPurchases(Player player) {
        String raw = player.getPersistentDataContainer().get(new org.bukkit.NamespacedKey("guiwrapper", KEY), PersistentDataType.STRING);
        Map<String, Integer> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        String[] parts = raw.split(";");
        for (String p : parts) {
            String[] kv = p.split(":");
            if (kv.length != 2) continue;
            try {
                map.put(kv[0], Integer.parseInt(kv[1]));
            } catch (NumberFormatException ignored) {}
        }
        return map;
    }

    public static void savePurchases(Player player, Map<String, Integer> map) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String,Integer> e : map.entrySet()) {
            if (!first) sb.append(';');
            first = false;
            sb.append(e.getKey()).append(':').append(e.getValue());
        }
        player.getPersistentDataContainer().set(new org.bukkit.NamespacedKey("guiwrapper", KEY), PersistentDataType.STRING, sb.toString());
    }

    public static int getPotionLevel(Player player, String basePotion) {
        return loadPurchases(player).getOrDefault(basePotion, 0);
    }

    public static void setPotionLevel(Player player, String basePotion, int level) {
        Map<String,Integer> map = loadPurchases(player);
        map.put(basePotion, level);
        savePurchases(player, map);
    }
}
