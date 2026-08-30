package com.example.guiwrapper.stats;

import com.example.guiwrapper.api.BedWarsApi;
import com.example.guiwrapper.api.BedWarsStats;
import com.example.guiwrapper.api.SkyWarsApi;
import com.example.guiwrapper.api.SkyWarsStats;
import com.example.guiwrapper.core.PracticeManager;
import com.example.guiwrapper.gui.GamesMenu;
import org.bukkit.entity.Player;

import java.util.Optional;

/**
 * Aggregates stats from external minigame plugins.
 */
public class StatsService {

    private final BedWarsApi bedWarsApi;
    private final SkyWarsApi skyWarsApi;

    public StatsService(BedWarsApi bedWarsApi, SkyWarsApi skyWarsApi) {
        this.bedWarsApi = bedWarsApi;
        this.skyWarsApi = skyWarsApi;
    }

    public Optional<BedWarsStats> getBedWarsStats(Player player) {
        return bedWarsApi.getStats(player);
    }

    public Optional<SkyWarsStats> getSkyWarsStats(Player player) {
        return skyWarsApi.getStats(player);
    }

    public void sendStats(Player viewer, Player target) {
        // BedWars
        Optional<BedWarsStats> bw = getBedWarsStats(target);
        int bwWins = bw.map(BedWarsStats::wins).orElse(0);
        int bwKills = bw.map(BedWarsStats::kills).orElse(0);
        int bwBeds = bw.map(BedWarsStats::bedsBroken).orElse(0);

        // SkyWars
        Optional<SkyWarsStats> sw = getSkyWarsStats(target);
        int swWins = sw.map(SkyWarsStats::wins).orElse(0);
        int swKills = sw.map(SkyWarsStats::kills).orElse(0);
        int swPlayed = sw.map(SkyWarsStats::gamesPlayed).orElse(0);

        viewer.sendMessage("§8» §7Thống kê của §f" + target.getName());
        viewer.sendMessage("§8» §6BedWars: §eWins=" + bwWins + " §fKills=" + bwKills + " §fBedsBroken=" + bwBeds);
        viewer.sendMessage("§8» §bSkyWars: §eWins=" + swWins + " §fKills=" + swKills + " §fGamesPlayed=" + swPlayed);
    }
}

