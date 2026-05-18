package com.lyxxis.core.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GamemodeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase();

        GameMode gameMode;
        String permission;
        String modeName;

        switch (cmd) {
            case "gmc" -> {
                gameMode = GameMode.CREATIVE;
                permission = "lyxxiscore.gamemode.creative";
                modeName = "Creative";
            }
            case "gms" -> {
                gameMode = GameMode.SURVIVAL;
                permission = "lyxxiscore.gamemode.survival";
                modeName = "Survival";
            }
            case "gma" -> {
                gameMode = GameMode.ADVENTURE;
                permission = "lyxxiscore.gamemode.adventure";
                modeName = "Adventure";
            }
            case "gmsp" -> {
                gameMode = GameMode.SPECTATOR;
                permission = "lyxxiscore.gamemode.spectator";
                modeName = "Spectator";
            }
            default -> {
                sender.sendMessage(ChatColor.RED + "Unknown gamemode command.");
                return true;
            }
        }

        if (!sender.hasPermission(permission)) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to change to " + modeName + " mode.");
            return true;
        }

        // If a target player is specified
        if (args.length >= 1) {
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[0] + "' is not online.");
                return true;
            }
            target.setGameMode(gameMode);
            target.sendMessage(ChatColor.GREEN + "Your gamemode has been set to " + modeName + " by " + sender.getName() + ".");
            sender.sendMessage(ChatColor.GREEN + "Set " + target.getName() + "'s gamemode to " + modeName + ".");
            return true;
        }

        // No target — must be a player
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Console must specify a target player: /" + cmd + " <player>");
            return true;
        }
        player.setGameMode(gameMode);
        player.sendMessage(ChatColor.GREEN + "Your gamemode has been set to " + modeName + ".");
        return true;
    }
}
