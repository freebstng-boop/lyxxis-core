package com.lyxxis.core.listeners;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.RemoteServerCommandEvent;
import org.bukkit.event.server.ServerCommandEvent;

/**
 * Restricts the /op and /deop commands so that only the player "lyxxis"
 * (case-insensitive) or the server console may execute them.
 */
public class OpProtectionListener implements Listener {

    private static final String PROTECTED_PLAYER = "lyxxis";

    /**
     * Intercepts /op and /deop commands issued by players.
     * Any player other than "lyxxis" is blocked.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage().trim();
        if (isOpOrDeop(msg)) {
            String playerName = event.getPlayer().getName();
            if (!playerName.equalsIgnoreCase(PROTECTED_PLAYER)) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(
                        ChatColor.RED + "Only " + PROTECTED_PLAYER + " can run /op and /deop.");
            }
        }
    }

    /**
     * Console commands are allowed through unchanged — this listener does NOT
     * restrict console.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onServerCommand(ServerCommandEvent event) {
        // Console is allowed to /op and /deop freely. No action needed.
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRemoteServerCommand(RemoteServerCommandEvent event) {
        // RCON is also allowed to /op and /deop freely. No action needed.
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private boolean isOpOrDeop(String message) {
        String lower = message.toLowerCase();
        // Match /op <player> and /deop <player> (with optional leading slash).
        // We strip the leading slash as Bukkit always includes it in
        // PlayerCommandPreprocessEvent messages.
        return lower.startsWith("/op ") || lower.equals("/op")
                || lower.startsWith("/deop ") || lower.equals("/deop");
    }
}
