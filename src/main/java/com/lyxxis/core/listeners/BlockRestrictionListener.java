package com.lyxxis.core.listeners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Collections;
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

    // -------------------------------------------------------------------------
    // Bypass management
    // -------------------------------------------------------------------------

    public void addBypass(Player player) {
        bypassedPlayers.add(player.getUniqueId());
    }

    public void removeBypass(Player player) {
        bypassedPlayers.remove(player.getUniqueId());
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
            player.sendMessage(ChatColor.RED + "You cannot break blocks. Use /bypassblockrestriction to unlock.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!hasBypass(player)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You cannot place blocks. Use /bypassblockrestriction to unlock.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!hasBypass(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntitySpawn(EntitySpawnEvent event) {
        // Only block spawning triggered by a player (e.g. spawn eggs, dispensers driven by players)
        // We check if any non-bypassed player triggered this by listening to the cause via damage source.
        // For simplicity we cancel mob spawns caused by players who haven't bypassed.
        // This is handled in PlayerInteractEvent (spawn eggs are items used via interact).
        // Entity spawns from the world/natural/plugins are allowed here.
        // We only need to cancel entity spawns caused directly by a player action.
        // Since Bukkit does not directly associate EntitySpawnEvent with a player,
        // spawn-egg usage is already blocked via onPlayerInteract above (right-click is cancelled).
        // Nothing additional needed here for general spawning; leave this handler as a safety hook.
    }
}
