package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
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

public class OpenInvCommand implements CommandExecutor, TabCompleter {
    
    private final ConfigManager configManager;
    
    public OpenInvCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }
        
        if (!player.hasPermission("essentialscore.openinv")) {
            player.sendMessage(configManager.getMessage("no-permission"));
            return true;
        }
        
        if (args.length == 0) {
            player.sendMessage(configManager.getMessage("player-required"));
            return true;
        }
        
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage(configManager.getMessage("player-not-found", "player", args[0]));
            return true;
        }
        
        if (target.equals(player)) {
            player.sendMessage(configManager.getMessage("openinv-self"));
            return true;
        }
        
        player.openInventory(target.getInventory());
        player.sendMessage(configManager.getMessage("openinv-opened", "target", target.getName()));
        
        return true;
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.equals(sender)) {
                    completions.add(player.getName());
                }
            }
        }
        
        return completions;
    }
}
