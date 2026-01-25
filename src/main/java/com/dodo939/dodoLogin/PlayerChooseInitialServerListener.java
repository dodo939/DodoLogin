package com.dodo939.dodoLogin;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisException;

public class PlayerChooseInitialServerListener {
    private final ProxyServer server;
    private final RedisClient client;
    private final Logger logger;

    public PlayerChooseInitialServerListener(ProxyServer server, Logger logger) {
        this.server = server;
        this.client = RedisManager.getClient();
        this.logger = logger;
    }

    @Subscribe
    public void onPlayerChooseInitialServer(PlayerChooseInitialServerEvent event) {
        Player player = event.getPlayer();
        String lastServer;
        try {
            lastServer = client.get("dodologin:last_server:" + player.getUniqueId().toString());
        } catch (JedisException e) {
            logger.error("Redis error: {}", e.getMessage());
            return;
        }

        if (lastServer != null && !lastServer.isEmpty()) {
            server.getServer(lastServer).ifPresentOrElse(serverInfo -> {
                logger.info("Sending {} to {}", player.getUsername(), lastServer);
                event.setInitialServer(serverInfo);
            }, () -> {
                logger.warn("Sending {} to {}, but the server does not exist!", player.getUsername(), lastServer);
            });
        } else {
            logger.info("{} has no last server", player.getUsername());
        }
    }
}
