package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public class GamemodeCommand implements CommandExecutor, TabCompleter {
    
    private final ConfigManager configManager;
    
    public GamemodeCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (args.length == 0) {
            sender.sendMessage(configManager.getMessage("gamemode-invalid"));
            return true;
        }
        
        GameMode gameMode = parseGameMode(args[0]);
        if (gameMode == null) {
            sender.sendMessage(configManager.getMessage("gamemode-invalid"));
            return true;
        }
        
        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission("essentialscore.gamemode.others")) {
                sender.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(configManager.getMessage("player-not-found", "player", args[1]));
                return true;
            }
        } else {
            if (!sender.hasPermission("essentialscore.gamemode")) {
                sender.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            
            if (!(sender instanceof Player)) {
                sender.sendMessage(configManager.getMessage("player-required"));
                return true;
            }
            target = (Player) sender;
        }
        
        target.setGameMode(gameMode);
        
        String gameModeName = gameMode.toString().toLowerCase();
        if (target.equals(sender)) {
            sender.sendMessage(configManager.getMessage("gamemode-changed-self", "gamemode", gameModeName));
        } else {
            sender.sendMessage(configManager.getMessage("gamemode-changed-other", 
                new String[][]{{"target", target.getName()}, {"gamemode", gameModeName}}));
            target.sendMessage(configManager.getMessage("gamemode-changed-self", "gamemode", gameModeName));
        }
        
        return true;
    }
    
    private GameMode parseGameMode(String input) {
        return switch (input.toLowerCase()) {
            case "survival", "s", "0" -> GameMode.SURVIVAL;
            case "creative", "c", "1" -> GameMode.CREATIVE;
            case "adventure", "a", "2" -> GameMode.ADVENTURE;
            case "spectator", "sp", "3" -> GameMode.SPECTATOR;
            default -> null;
        };
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            completions.add("survival");
            completions.add("creative");
            completions.add("adventure");
            completions.add("spectator");
        } else if (args.length == 2 && sender.hasPermission("essentialscore.gamemode.others")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }
        
        return completions;
    }
}
