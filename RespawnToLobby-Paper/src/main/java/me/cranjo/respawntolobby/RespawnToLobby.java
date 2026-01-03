package me.cranjo.respawntolobby;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class RespawnToLobby extends JavaPlugin implements Listener, PluginMessageListener {
    
    public static final String CHANNEL = "respawn:queue";
    private DatabaseManager dbManager;
    private ConfigManager configManager;
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        dbManager = new DatabaseManager(this, configManager);
        
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        
        getServer().getPluginManager().registerEvents(this, this);
        
        // FIXED: Added null check (defensive coding)
        if (getCommand("setlobbyspawn") != null) {
            getCommand("setlobbyspawn").setExecutor(new SetSpawnCommand(dbManager, configManager));
        } else {
            getLogger().warning("Command 'setlobbyspawn' not found in plugin.yml!");
        }
        
        getLogger().info("RespawnToLobby enabled");
    }
    
    @Override
    public void onDisable() {
        if (dbManager != null) {
            dbManager.close();
        }
        getLogger().info("RespawnToLobby disabled");
    }
    
    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        String thisServer = configManager.getThisServerName();
        String lobbyName = configManager.getLobbyName();
        
        if (configManager.shouldRedirectToLobby()) {
            if (thisServer.equalsIgnoreCase(lobbyName)) {
                Location lobbySpawn = dbManager.getLobbySpawn(lobbyName);
                if (lobbySpawn != null) {
                    event.setRespawnLocation(lobbySpawn);
                }
            } else {
                sendToQueue(player);
            }
        }
    }
    
    private void sendToQueue(Player player) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(b);
        
        try {
            out.writeUTF(player.getUniqueId().toString());
            out.writeUTF(configManager.getLobbyName());
        } catch (IOException e) {
            getLogger().severe("Failed to create queue message: " + e.getMessage());
        }
        
        player.sendPluginMessage(this, CHANNEL, b.toByteArray());
    }
    
    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte[] message) {
        // Handle responses if needed
    }
}