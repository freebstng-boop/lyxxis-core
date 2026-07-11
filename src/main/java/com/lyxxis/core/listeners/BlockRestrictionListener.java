package com.lyxxis.core.listeners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prevents players from breaking blocks, placing blocks, interacting with the
 * world, or spawning entities unless they have activated the bypass.
 */
public class BlockRestrictionListener implements Listener {

    /** UUIDs of players who have activated the bypass. */
    private final Set<UUID> bypassedPlayers = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Map<UUID, Long> lastRestrictionMessage = new ConcurrentHashMap<>();
    private static final long MESSAGE_COOLDOWN_MS = 1500L;

    // -------------------------------------------------------------------------
    // Bypass management
    // -------------------------------------------------------------------------

    public void addBypass(Player player) {
        bypassedPlayers.add(player.getUniqueId());
    }

    public void removeBypass(Player player) {
        UUID id = player.getUniqueId();
        bypassedPlayers.remove(id);
        lastRestrictionMessage.remove(id);
    }

    public boolean hasBypass(Player player) {
        return bypassedPlayers.contains(player.getUniqueId());
    }

    // -------------------------------------------------------------------------
    // Event handlers
    // -------------------------------------------------------------------------

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!hasBypass(player)) {
            event.setCancelled(true);
            sendCooldownMessage(player, ChatColor.RED
                    + "You cannot break blocks. Use /bypassblockrestriction to unlock.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!hasBypass(player)) {
            event.setCancelled(true);
            sendCooldownMessage(player, ChatColor.RED
                    + "You cannot place blocks. Use /bypassblockrestriction to unlock.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!hasBypass(player)) {
            event.setCancelled(true);
            sendCooldownMessage(player, ChatColor.RED
                    + "Interactions are restricted. Use /bypassblockrestriction to unlock.");
        }
    }

    private void sendCooldownMessage(Player player, String message) {
        long now = System.currentTimeMillis();
        UUID id = player.getUniqueId();
        long last = lastRestrictionMessage.getOrDefault(id, 0L);
        if (now - last >= MESSAGE_COOLDOWN_MS) {
            player.sendMessage(message);
            lastRestrictionMessage.put(id, now);
        }
    }
}
