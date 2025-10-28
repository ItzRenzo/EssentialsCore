package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import me.itzrenzo.EssentialsCore.data.PlayerManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TpDenyCommand implements CommandExecutor {
    
    private final ConfigManager configManager;
    private final PlayerManager playerManager;
    
    public TpDenyCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
        this.playerManager = plugin.getPlayerManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }
        
        if (!player.hasPermission("essentialscore.tpa")) {
            player.sendMessage(configManager.getMessage("no-permission"));
            return true;
        }
        
        if (!playerManager.hasTeleportRequest(player)) {
            player.sendMessage(configManager.getMessage("tpa-no-request"));
            return true;
        }
        
        PlayerManager.TeleportRequest request = playerManager.getTeleportRequest(player);
        Player requester = request.getRequester();
        
        player.sendMessage(configManager.getMessage("tpa-denied"));
        if (requester.isOnline()) {
            requester.sendMessage(configManager.getMessage("tpa-denied-sender", "target", player.getName()));
        }
        
        playerManager.removeTeleportRequest(player);
        
        return true;
    }
}
