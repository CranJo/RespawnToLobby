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

package me.cranjo.respawntolobbyvelocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.slf4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

@Plugin(
        id = "respawntolobby",
        name = "RespawnToLobby",
        version = "2.0.0",
        authors = {"CranJo"}
)
public class RespawnToLobbyVelocity {

    public static final MinecraftChannelIdentifier CHANNEL =
            MinecraftChannelIdentifier.from("respawn:queue");
    
    private final ProxyServer proxy;
    private final Logger logger;
    
    // FIXED: Using thread-safe ConcurrentLinkedQueue instead of ArrayDeque
    private final Queue<QueuedPlayer> respawnQueue = new ConcurrentLinkedQueue<>();
    
    @Inject
    public RespawnToLobbyVelocity(ProxyServer proxy, Logger logger) {
        this.proxy = proxy;
        this.logger = logger;
    }
    
    @Subscribe
    public void onProxyInit(ProxyInitializeEvent event) {
        proxy.getChannelRegistrar().register(CHANNEL);
        startQueueProcessor();
        logger.info("RespawnToLobby Velocity enabled");
    }
    
    private void startQueueProcessor() {
        proxy.getScheduler()
                .buildTask(this, this::processQueue)
                .repeat(100, TimeUnit.MILLISECONDS)
                .schedule();
    }
    
    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getIdentifier().equals(CHANNEL)) return;
        
        // FIXED: Tell Velocity the message is handled (prevents leaks)
        event.setResult(PluginMessageEvent.ForwardResult.handled());
        
        if (!(event.getSource() instanceof ServerConnection)) return;
        
        try (ByteArrayInputStream stream = new ByteArrayInputStream(event.getData());
             DataInputStream in = new DataInputStream(stream)) {
            
            String uuidStr = in.readUTF();
            String targetServer = in.readUTF();
            
            UUID playerId = UUID.fromString(uuidStr);
            
            // FIXED: No synchronized block needed with ConcurrentLinkedQueue
            respawnQueue.add(new QueuedPlayer(playerId, targetServer));
            
        } catch (IOException e) {
            logger.error("Error reading plugin message", e);
        }
    }
    
    private void processQueue() {
        // FIXED: No synchronized block needed
        if (respawnQueue.isEmpty()) return;
        
        int processed = 0;
        
        while (!respawnQueue.isEmpty() && processed < 10) {
            QueuedPlayer queuedPlayer = respawnQueue.poll();
            Player player = proxy.getPlayer(queuedPlayer.uuid).orElse(null);
            
            if (player != null && player.isActive()) {
                RegisteredServer target = proxy.getServer(queuedPlayer.targetServer).orElse(null);
                
                if (target != null) {
                    player.getCurrentServer().ifPresent(current -> {
                        if (!current.getServerInfo().getName().equals(queuedPlayer.targetServer)) {
                            player.createConnectionRequest(target).fireAndForget();
                        }
                    });
                }
            }
            processed++;
        }
    }
    
    private static class QueuedPlayer {
        final UUID uuid;
        final String targetServer;
        
        QueuedPlayer(UUID uuid, String targetServer) {
            this.uuid = uuid;
            this.targetServer = targetServer;
        }
    }
}