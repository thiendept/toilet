package com.example.guiwrapper.core;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /leave - exits practice mode and restores old inventory/location.
 */
public class LeaveCommand implements CommandExecutor {

    private final PracticeManager practiceManager;

    public LeaveCommand(PracticeManager practiceManager) {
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
        return true;
    }
}

