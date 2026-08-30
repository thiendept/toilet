package com.example.guiwrapper.core;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /leavegame
 * Exit the practice mode and return to the minigame GUI.
 */
public class LeaveGameCommand implements CommandExecutor {

    private final PracticeManager practiceManager;

    public LeaveGameCommand(PracticeManager practiceManager) {
        this.practiceManager = practiceManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command must be run by a player.");
            return true;
        }

        if (!practiceManager.isInPractice(player)) {
            player.sendMessage("§cBạn không đang ở chế độ practice.");
            return true;
        }

        practiceManager.leave(player);
        // Return to practice menu placeholder (minigame GUI can be wired later).
        practiceManager.openPracticeMenu(player);
        return true;
    }
}

