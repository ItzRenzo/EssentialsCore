package me.itzrenzo.EssentialsCore;

import me.itzrenzo.EssentialsCore.commands.*;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import me.itzrenzo.EssentialsCore.data.PlayerManager;
import me.itzrenzo.EssentialsCore.listeners.GodModeListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class EssentialsCore extends JavaPlugin {

    private ConfigManager configManager;
    private PlayerManager playerManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.playerManager = new PlayerManager(this);
        
        registerCommands();
        registerListeners();
        
        getLogger().info("EssentialsCore has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("EssentialsCore has been disabled!");
    }
    
    private void registerCommands() {
        getCommand("gamemode").setExecutor(new GamemodeCommand(this));
        getCommand("god").setExecutor(new GodCommand(this));
        getCommand("openinv").setExecutor(new OpenInvCommand(this));
        getCommand("enderchest").setExecutor(new EnderChestCommand(this));
        getCommand("fix").setExecutor(new FixCommand(this));
        getCommand("tpa").setExecutor(new TpaCommand(this));
        getCommand("tpaccept").setExecutor(new TpAcceptCommand(this));
        getCommand("tpdeny").setExecutor(new TpDenyCommand(this));
        getCommand("trash").setExecutor(new TrashCommand(this));
        getCommand("essentialscore").setExecutor(new EssentialsCoreCommand(this));
    }
    
    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new GodModeListener(this), this);
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public PlayerManager getPlayerManager() {
        return playerManager;
    }
}
