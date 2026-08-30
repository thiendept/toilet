package com.example.guiwrapper.util;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginChecks {
    private PluginChecks() {}

    public static boolean isPluginPresent(JavaPlugin plugin, String pluginName) {
        PluginManager pm = plugin.getServer().getPluginManager();
        Plugin p = pm.getPlugin(pluginName);
        return p != null;
    }
}

