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