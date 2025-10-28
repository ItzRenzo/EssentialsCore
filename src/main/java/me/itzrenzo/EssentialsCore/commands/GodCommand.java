package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import me.itzrenzo.EssentialsCore.data.PlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public class GodCommand implements CommandExecutor, TabCompleter {
    
    private final ConfigManager configManager;
    private final PlayerManager playerManager;
    
    public GodCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
        this.playerManager = plugin.getPlayerManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        Player target;
        if (args.length >= 1) {
            if (!sender.hasPermission("essentialscore.god.others")) {
                sender.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(configManager.getMessage("player-not-found", "player", args[0]));
                return true;
            }
        } else {
            if (!sender.hasPermission("essentialscore.god")) {
                sender.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            
            if (!(sender instanceof Player)) {
                sender.sendMessage(configManager.getMessage("player-required"));
                return true;
            }
            target = (Player) sender;
        }
        
        playerManager.toggleGodMode(target);
        boolean enabled = playerManager.isGodMode(target);
        
        if (target.equals(sender)) {
            if (enabled) {
                sender.sendMessage(configManager.getMessage("god-enabled-self"));
            } else {
                sender.sendMessage(configManager.getMessage("god-disabled-self"));
            }
        } else {
            if (enabled) {
                sender.sendMessage(configManager.getMessage("god-enabled-other", "target", target.getName()));
                target.sendMessage(configManager.getMessage("god-enabled-self"));
            } else {
                sender.sendMessage(configManager.getMessage("god-disabled-other", "target", target.getName()));
                target.sendMessage(configManager.getMessage("god-disabled-self"));
            }
        }
        
        return true;
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1 && sender.hasPermission("essentialscore.god.others")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }
        
        return completions;
    }
}
