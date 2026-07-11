package com.lyxxis.core.managers;

import com.lyxxis.core.LyxxisCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.Set;

public class WarpManager {

    private final LyxxisCore plugin;
    private File warpsFile;
    private FileConfiguration warpsConfig;

    /** In-memory warp store: name -> WarpData */
    private final Map<String, WarpData> warps = new HashMap<>();

    public WarpManager(LyxxisCore plugin) {
        this.plugin = plugin;
        loadWarps();
    }

    // -------------------------------------------------------------------------
    // Data class
    // -------------------------------------------------------------------------

    public static class WarpData {
        private final Location location;
        private boolean open;

        public WarpData(Location location, boolean open) {
            this.location = location;
            this.open = open;
        }

        public Location getLocation() { return location; }
        public boolean isOpen() { return open; }
        public void setOpen(boolean open) { this.open = open; }
    }

    // -------------------------------------------------------------------------
    // File I/O
    // -------------------------------------------------------------------------

    private void loadWarps() {
        warpsFile = new File(plugin.getDataFolder(), "warps.yml");
        if (!warpsFile.exists()) {
            warpsFile.getParentFile().mkdirs();
            try {
                warpsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create warps.yml: " + e.getMessage());
            }
        }
        warpsConfig = YamlConfiguration.loadConfiguration(warpsFile);

        if (warpsConfig.getConfigurationSection("warps") == null) {
            return;
        }

        Set<String> keys = warpsConfig.getConfigurationSection("warps").getKeys(false);
        for (String name : keys) {
            String path = "warps." + name + ".";
            String worldName = warpsConfig.getString(path + "world");
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                plugin.getLogger().warning("Warp '" + name + "' references unknown world '" + worldName
                        + "'. Ensure the world is loaded, then restart/reload to restore this warp.");
                continue;
            }
            double x = warpsConfig.getDouble(path + "x");
            double y = warpsConfig.getDouble(path + "y");
            double z = warpsConfig.getDouble(path + "z");
            float yaw = (float) warpsConfig.getDouble(path + "yaw");
            float pitch = (float) warpsConfig.getDouble(path + "pitch");
            boolean open = warpsConfig.getBoolean(path + "open", true);
            warps.put(name.toLowerCase(), new WarpData(new Location(world, x, y, z, yaw, pitch), open));
        }
    }

    private void saveWarps() {
        // Clear existing section and rewrite
        warpsConfig.set("warps", null);
        for (Map.Entry<String, WarpData> entry : warps.entrySet()) {
            String path = "warps." + entry.getKey() + ".";
            Location loc = entry.getValue().getLocation();
            if (loc == null || loc.getWorld() == null) {
                plugin.getLogger().warning("Skipping warp '" + entry.getKey()
                        + "' while saving because its location/world is invalid.");
                continue;
            }
            warpsConfig.set(path + "world", loc.getWorld().getName());
            warpsConfig.set(path + "x", loc.getX());
            warpsConfig.set(path + "y", loc.getY());
            warpsConfig.set(path + "z", loc.getZ());
            warpsConfig.set(path + "yaw", (double) loc.getYaw());
            warpsConfig.set(path + "pitch", (double) loc.getPitch());
            warpsConfig.set(path + "open", entry.getValue().isOpen());
        }
        try {
            warpsConfig.save(warpsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save warps.yml: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // API
    // -------------------------------------------------------------------------

    public void setWarp(String name, Location location) {
        String key = normalizeWarpName(name);
        if (key == null || location == null || location.getWorld() == null) {
            return;
        }
        warps.put(key, new WarpData(location, true));
        saveWarps();
    }

    public boolean deleteWarp(String name) {
        String key = normalizeWarpName(name);
        if (key != null && warps.remove(key) != null) {
            saveWarps();
            return true;
        }
        return false;
    }

    public boolean warpExists(String name) {
        String key = normalizeWarpName(name);
        return key != null && warps.containsKey(key);
    }

    public WarpData getWarp(String name) {
        String key = normalizeWarpName(name);
        return key == null ? null : warps.get(key);
    }

    public boolean closeWarp(String name) {
        String key = normalizeWarpName(name);
        if (key == null) return false;
        WarpData data = warps.get(key);
        if (data == null) return false;
        data.setOpen(false);
        saveWarps();
        return true;
    }

    public boolean openWarp(String name) {
        String key = normalizeWarpName(name);
        if (key == null) return false;
        WarpData data = warps.get(key);
        if (data == null) return false;
        data.setOpen(true);
        saveWarps();
        return true;
    }

    public Set<String> getWarpNames() {
        return Collections.unmodifiableSet(new TreeSet<>(warps.keySet()));
    }

    private String normalizeWarpName(String name) {
        if (name == null) {
            return null;
        }
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        return normalized.isEmpty() ? null : normalized;
    }
}
