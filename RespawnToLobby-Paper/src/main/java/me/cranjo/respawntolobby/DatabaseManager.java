/**
 * RespawnToLobby - Reduce backend lag by offloading respawns to a lobby server.
 * * Copyright (c) 2026 CranJo (https://github.com/CranJo)
 * * This software is provided under a custom license. 
 * - Private/Internal use and modifications are allowed.
 * - Public redistribution or re-uploading is STRICTLY PROHIBITED.
 * - Commercial use or sale of this software is NOT PERMITTED.
 * * For the full terms and conditions, please see the LICENSE file in the project root.
 * GitHub: https://github.com/CranJo/RespawnToLobby
 */

package me.cranjo.respawntolobby;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.sql.*;

public class DatabaseManager {
    private HikariDataSource dataSource;
    private final RespawnToLobby plugin;
    private final ConfigManager configManager;
    
    public DatabaseManager(RespawnToLobby plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        setupDatabase();
        createTables();
    }
    
    private void setupDatabase() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://" + configManager.getDbHost() + ":" + 
                         configManager.getDbPort() + "/" + configManager.getDbName());
        config.setUsername(configManager.getDbUser());
        config.setPassword(configManager.getDbPassword());
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        
        dataSource = new HikariDataSource(config);
    }
    
    private void createTables() {
        // FIXED: server_name is now PRIMARY KEY (no auto-increment)
        String sql = "CREATE TABLE IF NOT EXISTS lobby_spawns (" +
                     "server_name VARCHAR(50) PRIMARY KEY," +  // CHANGED: No ID column
                     "world_name VARCHAR(100) NOT NULL," +
                     "x DOUBLE NOT NULL," +
                     "y DOUBLE NOT NULL," +
                     "z DOUBLE NOT NULL," +
                     "yaw FLOAT NOT NULL," +
                     "pitch FLOAT NOT NULL," +
                     "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +  // CHANGED: Added ON UPDATE
                     ")";
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            plugin.getLogger().info("Database tables created");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create tables: " + e.getMessage());
        }
    }
    
    public void saveLobbySpawn(String serverName, Location location) {
        // The INSERT will now properly update if server_name exists
        String sql = "INSERT INTO lobby_spawns (server_name, world_name, x, y, z, yaw, pitch) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE " +
                     "world_name = VALUES(world_name), x = VALUES(x), y = VALUES(y), " +
                     "z = VALUES(z), yaw = VALUES(yaw), pitch = VALUES(pitch)";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, serverName);
            stmt.setString(2, location.getWorld().getName());
            stmt.setDouble(3, location.getX());
            stmt.setDouble(4, location.getY());
            stmt.setDouble(5, location.getZ());
            stmt.setFloat(6, location.getYaw());
            stmt.setFloat(7, location.getPitch());
            
            stmt.executeUpdate();
            plugin.getLogger().info("Saved spawn for server: " + serverName);
            
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to save spawn: " + e.getMessage());
        }
    }
    
    public Location getLobbySpawn(String serverName) {
        String sql = "SELECT * FROM lobby_spawns WHERE server_name = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, serverName);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String worldName = rs.getString("world_name");
                double x = rs.getDouble("x");
                double y = rs.getDouble("y");
                double z = rs.getDouble("z");
                float yaw = rs.getFloat("yaw");
                float pitch = rs.getFloat("pitch");
                
                World world = Bukkit.getWorld(worldName);
                if (world != null) {
                    return new Location(world, x, y, z, yaw, pitch);
                }
            }
            
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get spawn: " + e.getMessage());
        }
        
        return null;
    }
    
    public void close() {
        if (dataSource != null) {
            try {
                dataSource.close();
            } catch (Exception e) {
                plugin.getLogger().warning("Error closing database: " + e.getMessage());
            }
        }
    }
}