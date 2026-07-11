package com.lyxxis.core.commands;

import com.lyxxis.core.LyxxisCore;
import com.lyxxis.core.managers.WarpManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WarpCommand implements TabExecutor {

    private final LyxxisCore plugin;

    public WarpCommand(LyxxisCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        WarpManager wm = plugin.getWarpManager();
        String cmd = command.getName().toLowerCase();

        switch (cmd) {
            case "setwarp" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can use /setwarp.");
                    return true;
                }
                if (!player.hasPermission("lyxxiscore.warp.set")) {
                    player.sendMessage(ChatColor.RED + "You don't have permission to set warps.");
                    return true;
                }
                if (args.length < 1) {
                    player.sendMessage(ChatColor.RED + "Usage: /setwarp <name>");
                    return true;
                }
                String name = args[0];
                wm.setWarp(name, player.getLocation());
                player.sendMessage(ChatColor.GREEN + "Warp '" + name + "' has been set.");
            }
            case "warp" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can use /warp.");
                    return true;
                }
                if (!player.hasPermission("lyxxiscore.warp.use")) {
                    player.sendMessage(ChatColor.RED + "You don't have permission to use warps.");
                    return true;
                }
                if (args.length < 1) {
                    player.sendMessage(ChatColor.RED + "Usage: /warp <name>");
                    return true;
                }
                String name = args[0];
                if (!wm.warpExists(name)) {
                    player.sendMessage(ChatColor.RED + "Warp '" + name + "' does not exist.");
                    return true;
                }
                WarpManager.WarpData data = wm.getWarp(name);
                if (data == null) {
                    player.sendMessage(ChatColor.RED + "Warp '" + name + "' is unavailable right now.");
                    return true;
                }
                if (!data.isOpen()) {
                    player.sendMessage(ChatColor.RED + "Warp '" + name + "' is currently closed.");
                    return true;
                }
                player.teleport(data.getLocation());
                player.sendMessage(ChatColor.GREEN + "Teleported to warp '" + name + "'.");
            }
            case "delwarp" -> {
                if (!sender.hasPermission("lyxxiscore.warp.delete")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to delete warps.");
                    return true;
                }
                if (args.length < 1) {
                    sender.sendMessage(ChatColor.RED + "Usage: /delwarp <name>");
                    return true;
                }
                String name = args[0];
                if (wm.deleteWarp(name)) {
                    sender.sendMessage(ChatColor.GREEN + "Warp '" + name + "' has been deleted.");
                } else {
                    sender.sendMessage(ChatColor.RED + "Warp '" + name + "' does not exist.");
                }
            }
            case "closewarp" -> {
                if (!sender.hasPermission("lyxxiscore.warp.close")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to close warps.");
                    return true;
                }
                if (args.length < 1) {
                    sender.sendMessage(ChatColor.RED + "Usage: /closewarp <name>");
                    return true;
                }
                String name = args[0];
                if (wm.closeWarp(name)) {
                    sender.sendMessage(ChatColor.GREEN + "Warp '" + name + "' is now closed.");
                } else {
                    sender.sendMessage(ChatColor.RED + "Warp '" + name + "' does not exist.");
                }
            }
            case "openwarp" -> {
                if (!sender.hasPermission("lyxxiscore.warp.open")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to open warps.");
                    return true;
                }
                if (args.length < 1) {
                    sender.sendMessage(ChatColor.RED + "Usage: /openwarp <name>");
                    return true;
                }
                String name = args[0];
                if (wm.openWarp(name)) {
                    sender.sendMessage(ChatColor.GREEN + "Warp '" + name + "' is now open.");
                } else {
                    sender.sendMessage(ChatColor.RED + "Warp '" + name + "' does not exist.");
                }
            }
            default -> {
                sender.sendMessage(ChatColor.RED + "Unknown warp command.");
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }

        String cmd = command.getName().toLowerCase();
        if (!(cmd.equals("warp") || cmd.equals("delwarp") || cmd.equals("openwarp") || cmd.equals("closewarp"))) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase();
        List<String> matches = new ArrayList<>();
        for (String warp : plugin.getWarpManager().getWarpNames()) {
            if (warp.startsWith(prefix)) {
                matches.add(warp);
            }
        }
        return matches;
    }
}
