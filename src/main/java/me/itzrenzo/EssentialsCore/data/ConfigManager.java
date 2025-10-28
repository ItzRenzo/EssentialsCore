package me.itzrenzo.EssentialsCore.data;

import me.itzrenzo.EssentialsCore.EssentialsCore;
import me.itzrenzo.EssentialsCore.utils.MessageUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class ConfigManager {
    
    private final EssentialsCore plugin;
    private final MiniMessage miniMessage;
    private FileConfiguration config;
    private FileConfiguration messages;
    
    public ConfigManager(EssentialsCore plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
        loadConfig();
        loadMessages();
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }
    
    public void loadMessages() {
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        
        if (!messagesFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                InputStream defaultMessages = plugin.getResource("messages.yml");
                if (defaultMessages != null) {
                    Files.copy(defaultMessages, messagesFile.toPath());
                    defaultMessages.close();
                }
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create messages.yml: " + e.getMessage());
            }
        }
        this.messages = YamlConfiguration.loadConfiguration(messagesFile);
    }
    
    public Component getMessage(String path) {
        String prefix = messages.getString("prefix", "");
        String message = messages.getString(path, "<red>Message not found: " + path);
        return parseMessage(prefix + message);
    }
    
    public Component getMessage(String path, String placeholder, String value) {
        String prefix = messages.getString("prefix", "");
        String message = messages.getString(path, "<red>Message not found: " + path);
        message = message.replace("{" + placeholder + "}", value);
        return parseMessage(prefix + message);
    }
    
    public Component getMessage(String path, String[][] placeholders) {
        String prefix = messages.getString("prefix", "");
        String message = messages.getString(path, "<red>Message not found: " + path);
        
        for (String[] placeholder : placeholders) {
            if (placeholder.length == 2) {
                message = message.replace("{" + placeholder[0] + "}", placeholder[1]);
            }
        }
        
        return parseMessage(prefix + message);
    }
    
    private Component parseMessage(String message) {
        String converted = MessageUtil.legacyToMiniMessage(message);
        return miniMessage.deserialize(converted);
    }
    
    public String getRawString(String path) {
        return messages.getString(path, "");
    }
    
    public FileConfiguration getConfig() {
        return config;
    }
}
