package com.dodo939.dodoLogin;

import redis.clients.jedis.ConnectionPoolConfig;
import redis.clients.jedis.RedisClient;

import java.time.Duration;

import static com.dodo939.dodoLogin.DodoLogin.config;

public class RedisManager {
    public static RedisClient getClient() {
        if (client == null) {
            throw new IllegalStateException("RedisClient not initialized");
        }
        return client;
    }

    private static RedisClient client;

    private RedisManager() {}

    public static void init() {
        if (client != null) {
            client.close();
        }
        ConnectionPoolConfig poolConfig = new ConnectionPoolConfig();
        poolConfig.setMaxTotal(16);
        poolConfig.setMaxIdle(16);
        poolConfig.setMinIdle(4);
        poolConfig.setBlockWhenExhausted(true);
        poolConfig.setMaxWait(Duration.ofSeconds(2));
        poolConfig.setTestWhileIdle(true);
        poolConfig.setTimeBetweenEvictionRuns(Duration.ofSeconds(30));

        String uri;
        if (config.redis.password != null && !config.redis.password.isEmpty()) {
            uri = "redis://:" + config.redis.password + "@" + config.redis.host + ":" + config.redis.port;
        } else {
            uri = "redis://" + config.redis.host + ":" + config.redis.port;
        }
        client = RedisClient.builder()
                .fromURI(uri)
                .poolConfig(poolConfig)
                .build();
    }
}
