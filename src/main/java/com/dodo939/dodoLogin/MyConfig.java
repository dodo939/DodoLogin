package com.dodo939.dodoLogin;

import net.kyori.adventure.text.Component;

public class MyConfig {
    int max_player_per_ip;
    Component ip_limit_message;
    RedisConfig redis = new RedisConfig();

    public static class RedisConfig {
        String host;
        int port;
        String password;
    }
}
