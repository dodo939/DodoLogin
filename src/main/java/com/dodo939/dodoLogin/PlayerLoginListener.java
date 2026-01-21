package com.dodo939.dodoLogin;

import com.google.inject.Inject;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;

import java.net.InetAddress;

import static com.dodo939.dodoLogin.DodoLogin.config;

public class PlayerLoginListener {
    private final ProxyServer server;

    @Inject
    public PlayerLoginListener(ProxyServer server) {
        this.server = server;
    }

    @Subscribe
    public void onPlayerLogin(LoginEvent event) {
        Player player = event.getPlayer();
        InetAddress addr = player.getRemoteAddress().getAddress();

        if (config.max_player_per_ip <= 0 || player.hasPermission("dodologin.skip_ip_check"))
            return;

        int count = 1;
        for (Player p : server.getAllPlayers()) {
            if (p.getRemoteAddress().getAddress().equals(addr))
                count++;
            if (count > config.max_player_per_ip) {
                event.setResult(ResultedEvent.ComponentResult.denied(config.ip_limit_message));
//                player.disconnect(config.ip_limit_message);
                break;
            }
        }
    }
}
