package com.lyxxis.core.listeners;

import com.lyxxis.core.LyxxisCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Manages the block restriction bypass on player join/quit.
 * On join:  bypass is NOT granted (restriction is active by default).
 * On quit:  bypass is removed so returning players start restricted again.
 */
public class PlayerSessionListener implements Listener {

    private final LyxxisCore plugin;

    public PlayerSessionListener(LyxxisCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Ensure the player's bypass state is cleared on every join.
        plugin.getBlockRestrictionListener().removeBypass(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Clean up so the set doesn't grow unbounded.
        plugin.getBlockRestrictionListener().removeBypass(event.getPlayer());
    }
}
