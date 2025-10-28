package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public class EssentialsCoreCommand implements CommandExecutor, TabCompleter {
    
    private final EssentialsCore plugin;
    private final ConfigManager configManager;
    
    public EssentialsCoreCommand(EssentialsCore plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!sender.hasPermission("essentialscore.admin")) {
            sender.sendMessage(configManager.getMessage("no-permission"));
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage(configManager.getMessage("reload-usage"));
            return true;
        }
        
        if (args[0].equalsIgnoreCase("reload")) {
            configManager.loadConfig();
            configManager.loadMessages();
            
            sender.sendMessage(configManager.getMessage("reload-success"));
            plugin.getLogger().info(sender.getName() + " reloaded the plugin configuration.");
            return true;
        }
        
        sender.sendMessage(configManager.getMessage("reload-usage"));
        return true;
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1 && sender.hasPermission("essentialscore.admin")) {
            completions.add("reload");
        }
        
        return completions;
    }
}
