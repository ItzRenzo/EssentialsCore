package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public class EnderChestCommand implements CommandExecutor, TabCompleter {
    
    private final ConfigManager configManager;
    
    public EnderChestCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }
        
        Player target;
        if (args.length >= 1) {
            if (!player.hasPermission("essentialscore.enderchest.others")) {
                player.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage(configManager.getMessage("player-not-found", "player", args[0]));
                return true;
            }
        } else {
            if (!player.hasPermission("essentialscore.enderchest")) {
                player.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            target = player;
        }
        
        Inventory enderChest = target.getEnderChest();
        player.openInventory(enderChest);
        
        if (target.equals(player)) {
            player.sendMessage(configManager.getMessage("enderchest-opened", "target", "your"));
        } else {
            player.sendMessage(configManager.getMessage("enderchest-opened", "target", target.getName() + "'s"));
        }
        
        return true;
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1 && sender.hasPermission("essentialscore.enderchest.others")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }
        
        return completions;
    }
}
