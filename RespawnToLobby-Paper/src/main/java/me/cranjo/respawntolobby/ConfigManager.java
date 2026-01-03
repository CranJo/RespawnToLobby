package me.cranjo.respawntolobby;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;

public class ConfigManager {
    private final JavaPlugin plugin;
    private FileConfiguration config;
    
    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }
    
    public String getDbHost() {
        return config.getString("database.host", "localhost");
    }
    
    public int getDbPort() {
        return config.getInt("database.port", 3306);
    }
    
    public String getDbName() {
        return config.getString("database.database", "minecraft");
    }
    
    public String getDbUser() {
        return config.getString("database.username", "minecraft");
    }
    
    public String getDbPassword() {
        return config.getString("database.password", "password");
    }
    
    public String getLobbyName() {
        return config.getString("lobby-name", "lobby");
    }
    
    public String getThisServerName() {
        String name = config.getString("server-name-override", "");
        if (name.isEmpty()) {
            String fallback = "server-" + plugin.getServer().getPort();
            plugin.getLogger().warning("server-name-override is empty in config.yml!");
            plugin.getLogger().warning("Using fallback name based on port: " + fallback);
            plugin.getLogger().warning("Please set a unique name for each server in your network!");
            return fallback;
        }
        return name;
    }
    
    public List<String> getSurvivalServers() {
        return config.getStringList("survival-servers");
    }
    
    public boolean shouldRedirectToLobby() {
        String thisServer = getThisServerName();
        List<String> survivalServers = getSurvivalServers();
        
        for (String server : survivalServers) {
            if (thisServer.equalsIgnoreCase(server)) {
                return true;
            }
        }
        return false;
    }
    
    public int getBatchSize() {
        return config.getInt("queue.batch-size", 10);
    }
    
    public int getBatchDelay() {
        return config.getInt("queue.batch-delay-ms", 200);
    }

    /**
     * Call this if you ever add a /reload command to the plugin
     */
    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }
}