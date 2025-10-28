package me.itzrenzo.EssentialsCore.commands;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.data.ConfigManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public class FixCommand implements CommandExecutor, TabCompleter {
    
    private final ConfigManager configManager;
    
    public FixCommand(EssentialsCore plugin) {
        this.configManager = plugin.getConfigManager();
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }
        
        if (!player.hasPermission("essentialscore.fix")) {
            player.sendMessage(configManager.getMessage("no-permission"));
            return true;
        }
        
        boolean repairAll = false;
        
        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("all")) {
                repairAll = true;
            } else if (args[0].equalsIgnoreCase("hand")) {
                repairAll = false;
            } else {
                player.sendMessage(configManager.getMessage("fix-usage"));
                return true;
            }
        }
        
        if (repairAll) {
            repairAllItems(player);
        } else {
            repairHandItem(player);
        }
        
        return true;
    }
    
    private void repairHandItem(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        
        if (item.getType().isAir()) {
            player.sendMessage(configManager.getMessage("fix-no-item"));
            return;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            player.sendMessage(configManager.getMessage("fix-not-repairable"));
            return;
        }
        
        if (!damageable.hasDamage()) {
            player.sendMessage(configManager.getMessage("fix-already-max"));
            return;
        }
        
        damageable.setDamage(0);
        item.setItemMeta(meta);
        
        player.sendMessage(configManager.getMessage("fix-success"));
    }
    
    private void repairAllItems(Player player) {
        int repairedCount = 0;
        
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null || item.getType().isAir()) {
                continue;
            }
            
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof Damageable damageable && damageable.hasDamage()) {
                damageable.setDamage(0);
                item.setItemMeta(meta);
                repairedCount++;
            }
        }
        
        for (ItemStack item : player.getInventory().getArmorContents()) {
            if (item == null || item.getType().isAir()) {
                continue;
            }
            
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof Damageable damageable && damageable.hasDamage()) {
                damageable.setDamage(0);
                item.setItemMeta(meta);
                repairedCount++;
            }
        }
        
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand != null && !offHand.getType().isAir()) {
            ItemMeta meta = offHand.getItemMeta();
            if (meta instanceof Damageable damageable && damageable.hasDamage()) {
                damageable.setDamage(0);
                offHand.setItemMeta(meta);
                repairedCount++;
            }
        }
        
        if (repairedCount == 0) {
            player.sendMessage(configManager.getMessage("fix-no-items-repaired"));
        } else {
            player.sendMessage(configManager.getMessage("fix-all-success", "count", String.valueOf(repairedCount)));
        }
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1 && sender.hasPermission("essentialscore.fix")) {
            completions.add("hand");
            completions.add("all");
        }
        
        return completions;
    }
}
