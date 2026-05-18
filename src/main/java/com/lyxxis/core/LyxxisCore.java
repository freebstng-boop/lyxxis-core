package com.lyxxis.core;

import com.lyxxis.core.commands.BypassBlockRestrictionCommand;
import com.lyxxis.core.commands.GamemodeCommand;
import com.lyxxis.core.commands.WarpCommand;
import com.lyxxis.core.listeners.BlockRestrictionListener;
import com.lyxxis.core.listeners.OpProtectionListener;
import com.lyxxis.core.listeners.PlayerSessionListener;
import com.lyxxis.core.managers.WarpManager;
import org.bukkit.plugin.java.JavaPlugin;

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
        getCommand("setwarp").setExecutor(warpCmd);
        getCommand("warp").setExecutor(warpCmd);
        getCommand("delwarp").setExecutor(warpCmd);
        getCommand("closewarp").setExecutor(warpCmd);
        getCommand("openwarp").setExecutor(warpCmd);

        GamemodeCommand gamemodeCmd = new GamemodeCommand();
        getCommand("gmc").setExecutor(gamemodeCmd);
        getCommand("gms").setExecutor(gamemodeCmd);
        getCommand("gma").setExecutor(gamemodeCmd);
        getCommand("gmsp").setExecutor(gamemodeCmd);

        getCommand("bypassblockrestriction").setExecutor(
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
}
