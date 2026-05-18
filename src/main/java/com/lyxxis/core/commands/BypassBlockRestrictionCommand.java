package com.lyxxis.core.commands;

import com.lyxxis.core.listeners.BlockRestrictionListener;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BypassBlockRestrictionCommand implements CommandExecutor {

    private final BlockRestrictionListener restrictionListener;

    public BypassBlockRestrictionCommand(BlockRestrictionListener restrictionListener) {
        this.restrictionListener = restrictionListener;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("lyxxiscore.bypass.blockrestriction")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to bypass block restrictions.");
            return true;
        }

        if (restrictionListener.hasBypass(player)) {
            restrictionListener.removeBypass(player);
            player.sendMessage(ChatColor.YELLOW + "Block restriction bypass " + ChatColor.RED + "disabled" + ChatColor.YELLOW + ".");
        } else {
            restrictionListener.addBypass(player);
            player.sendMessage(ChatColor.YELLOW + "Block restriction bypass " + ChatColor.GREEN + "enabled" + ChatColor.YELLOW + ".");
        }
        return true;
    }
}
