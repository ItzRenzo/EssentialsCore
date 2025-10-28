package me.itzrenzo.EssentialsCore.data;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class PlayerManager {
    
    private final EssentialsCore plugin;
    private final Set<UUID> godModePlayers;
    private final Map<UUID, TeleportRequest> teleportRequests;
    private final Map<UUID, BukkitTask> teleportTasks;
    
    public PlayerManager(EssentialsCore plugin) {
        this.plugin = plugin;
        this.godModePlayers = new HashSet<>();
        this.teleportRequests = new HashMap<>();
        this.teleportTasks = new HashMap<>();
    }
    
    public boolean isGodMode(Player player) {
        return godModePlayers.contains(player.getUniqueId());
    }
    
    public void setGodMode(Player player, boolean enabled) {
        if (enabled) {
            godModePlayers.add(player.getUniqueId());
        } else {
            godModePlayers.remove(player.getUniqueId());
        }
    }
    
    public void toggleGodMode(Player player) {
        if (isGodMode(player)) {
            setGodMode(player, false);
        } else {
            setGodMode(player, true);
        }
    }
    
    public void createTeleportRequest(Player requester, Player target) {
        BukkitTask existingTask = teleportTasks.remove(target.getUniqueId());
        if (existingTask != null) {
            existingTask.cancel();
        }
        
        teleportRequests.put(target.getUniqueId(), new TeleportRequest(requester, target));
        long timeoutSeconds = plugin.getConfig().getLong("settings.tpa-timeout", 60);
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            TeleportRequest request = teleportRequests.remove(target.getUniqueId());
            teleportTasks.remove(target.getUniqueId());
            
            if (request != null) {
                if (target.isOnline()) {
                    target.sendMessage(plugin.getConfigManager().getMessage("tpa-request-expired"));
                }
                if (request.getRequester().isOnline()) {
                    request.getRequester().sendMessage(plugin.getConfigManager().getMessage("tpa-request-expired-sender", "target", target.getName()));
                }
            }
        }, timeoutSeconds * 20);
        
        teleportTasks.put(target.getUniqueId(), task);
    }
    
    public TeleportRequest getTeleportRequest(Player target) {
        return teleportRequests.get(target.getUniqueId());
    }
    
    public void removeTeleportRequest(Player target) {
        teleportRequests.remove(target.getUniqueId());
        BukkitTask task = teleportTasks.remove(target.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }
    
    public boolean hasTeleportRequest(Player target) {
        return teleportRequests.containsKey(target.getUniqueId());
    }
    
    public boolean hasRequestTo(Player requester, Player target) {
        TeleportRequest request = teleportRequests.get(target.getUniqueId());
        return request != null && request.getRequester().getUniqueId().equals(requester.getUniqueId());
    }
    
    public void cleanup(Player player) {
        godModePlayers.remove(player.getUniqueId());
        teleportRequests.remove(player.getUniqueId());
        
        BukkitTask task = teleportTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
        
        teleportRequests.entrySet().removeIf(entry -> {
            if (entry.getValue().getRequester().getUniqueId().equals(player.getUniqueId())) {
                BukkitTask requestTask = teleportTasks.remove(entry.getKey());
                if (requestTask != null) {
                    requestTask.cancel();
                }
                return true;
            }
            return false;
        });
    }
    
    public static class TeleportRequest {
        private final Player requester;
        private final Player target;
        private final long timestamp;
        
        public TeleportRequest(Player requester, Player target) {
            this.requester = requester;
            this.target = target;
            this.timestamp = System.currentTimeMillis();
        }
        
        public Player getRequester() {
            return requester;
        }
        
        public Player getTarget() {
            return target;
        }
        
        public boolean isExpired(long timeoutMillis) {
            return (System.currentTimeMillis() - timestamp) > timeoutMillis;
        }
    }
}
