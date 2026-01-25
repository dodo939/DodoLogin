package com.dodo939.dodoLogin;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.proxy.Player;
import org.slf4j.Logger;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisException;

public class PlayerLeftListener {
    private final RedisClient client;
    private final Logger logger;

    public PlayerLeftListener(Logger logger) {
        this.client = RedisManager.getClient();
        this.logger = logger;
    }

    @Subscribe
    public void onPlayerLeft(DisconnectEvent event) {
        Player player = event.getPlayer();
        player.getCurrentServer().ifPresent(serverInfo -> {
            String serverName = serverInfo.getServer().getServerInfo().getName();
            String uuid = player.getUniqueId().toString();

            try {
                logger.info("Saving {}'s last server: {}", player.getUsername(), serverName);
                client.set("dodologin:last_server:" + uuid, serverName);
            } catch (JedisException e) {
                logger.error("Redis error: {}", e.getMessage());
            }
        });
    }
}
