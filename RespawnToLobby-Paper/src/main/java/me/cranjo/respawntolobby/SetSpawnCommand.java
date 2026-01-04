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

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SetSpawnCommand implements CommandExecutor {
    private final DatabaseManager dbManager;
    private final ConfigManager configManager;
    
    public SetSpawnCommand(DatabaseManager dbManager, ConfigManager configManager) {
        this.dbManager = dbManager;
        this.configManager = configManager;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                           @NotNull String label, @NotNull String[] args) {
        
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cPlayers only!");
            return true;
        }
        
        if (!player.hasPermission("respawntolobby.setspawn")) {
            player.sendMessage("§cNo permission!");
            return true;
        }
        
        // Save using lobby name from config
        String lobbyName = configManager.getLobbyName();
        dbManager.saveLobbySpawn(lobbyName, player.getLocation());
        
        player.sendMessage("§aLobby spawn set for server: §e" + lobbyName);
        
        return true;
    }
}