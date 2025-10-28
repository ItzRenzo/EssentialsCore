package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

public class TrashCommand implements CommandExecutor {
    
    private final ConfigManager configManager;
    private final MiniMessage miniMessage;
    
    public TrashCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
        this.miniMessage = MiniMessage.miniMessage();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }
        
        if (!player.hasPermission("essentialscore.trash")) {
            player.sendMessage(configManager.getMessage("no-permission"));
            return true;
        }
        
        String title = configManager.getRawString("trash-title");
        Component titleComponent = miniMessage.deserialize(title);
        Inventory trashInventory = Bukkit.createInventory(null, 54, titleComponent);
        player.openInventory(trashInventory);
        player.sendMessage(configManager.getMessage("trash-opened"));
        
        return true;
    }
}
