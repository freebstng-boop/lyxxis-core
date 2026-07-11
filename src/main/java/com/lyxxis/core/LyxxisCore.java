package com.lyxxis.core;

import com.lyxxis.core.commands.BypassBlockRestrictionCommand;
import com.lyxxis.core.commands.GamemodeCommand;
import com.lyxxis.core.commands.WarpCommand;
import com.lyxxis.core.listeners.BlockRestrictionListener;
import com.lyxxis.core.listeners.OpProtectionListener;
import com.lyxxis.core.listeners.PlayerSessionListener;
import com.lyxxis.core.managers.WarpManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class LyxxisCore extends JavaPlugin {

    private WarpManager warpManager;
    private BlockRestrictionListener blockRestrictionListener;

    @Override
    public void onEnable() {
        // Managers
        warpManager = new WarpManager(this);

        // Listeners
        blockRestrictionListener = new BlockRestrictionListener();
        getServer().getPluginManager().registerEvents(blockRestrictionListener, this);
        getServer().getPluginManager().registerEvents(new PlayerSessionListener(this), this);
        getServer().getPluginManager().registerEvents(new OpProtectionListener(), this);

        // Commands
        WarpCommand warpCmd = new WarpCommand(this);
        registerCommand("setwarp").setExecutor(warpCmd);
        registerCommand("warp").setExecutor(warpCmd);
        registerCommand("warp").setTabCompleter(warpCmd);
        registerCommand("delwarp").setExecutor(warpCmd);
        registerCommand("delwarp").setTabCompleter(warpCmd);
        registerCommand("closewarp").setExecutor(warpCmd);
        registerCommand("closewarp").setTabCompleter(warpCmd);
        registerCommand("openwarp").setExecutor(warpCmd);
        registerCommand("openwarp").setTabCompleter(warpCmd);

        GamemodeCommand gamemodeCmd = new GamemodeCommand();
        registerCommand("gmc").setExecutor(gamemodeCmd);
        registerCommand("gms").setExecutor(gamemodeCmd);
        registerCommand("gma").setExecutor(gamemodeCmd);
        registerCommand("gmsp").setExecutor(gamemodeCmd);

        registerCommand("bypassblockrestriction").setExecutor(
                new BypassBlockRestrictionCommand(blockRestrictionListener));

        getLogger().info("LyxxisCore enabled successfully.");
    }

    @Override
    public void onDisable() {
        getLogger().info("LyxxisCore disabled.");
    }

    public WarpManager getWarpManager() {
        return warpManager;
    }

    public BlockRestrictionListener getBlockRestrictionListener() {
        return blockRestrictionListener;
    }

    private PluginCommand registerCommand(String name) {
        return Objects.requireNonNull(getCommand(name),
                "Command '" + name + "' is missing in plugin.yml");
    }
}
