package com.dodo939.dodoLogin;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Plugin(id = "dodologin", name = "DodoLogin", version = "0.1.1",
        url = "https://dodo939.com", description = "", authors = {"dodo939"})
public class DodoLogin {
    public static MyConfig config = new MyConfig();

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;

    @Inject
    public DodoLogin(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;

        logger.info("Loading DodoLogin...");

        loadDefaultConfig();
        loadConfig();
        RedisManager.init();
    }

    @Subscribe
    public void onProxyInit(ProxyInitializeEvent event) {
        // Register listener
        logger.info("Register listener...");
        server.getEventManager().register(this, new PlayerLoginListener(server));
        server.getEventManager().register(this, new PlayerLeftListener(logger));
        server.getEventManager().register(this, new PlayerChooseInitialServerListener(server, logger));

        // Register command
        logger.info("Register command...");
        CommandManager commandManager = server.getCommandManager();
        CommandMeta meta = commandManager.metaBuilder("dodologinreload").plugin(this).build();
        commandManager.register(meta, new Commands(this));
    }

    public void loadDefaultConfig() {
        try {
            if (Files.notExists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
            }
            Path configFile = dataDirectory.resolve("config.yml");
            if (Files.notExists(configFile)) {
                Files.copy(
                        Objects.requireNonNull(getClass().getResourceAsStream("/config.yml")),
                        configFile
                );
            }
        } catch (IOException e) {
            logger.error("Could not init config file.", e);
        }
    }

    public void loadConfig() {
        Path configFile = dataDirectory.resolve("config.yml");

        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .path(configFile)
                .build();

        try {
            ConfigurationNode pluginConfig = loader.load();
            config.max_player_per_ip = pluginConfig.node("max_player_per_ip").getInt();
            List<String> msg = pluginConfig.node("ip_limit_message").getList(String.class);
            Component message = Component.empty();
            boolean firstLine = true;
            for (String s : Objects.requireNonNull(msg)) {
                if (firstLine) {
                    firstLine = false;
                } else {
                    message = message.append(Component.newline());
                }
                message = message.append(Component.text(s));
            }
            config.ip_limit_message = message;
            config.redis.host = pluginConfig.node("redis", "host").getString();
            config.redis.port = pluginConfig.node("redis", "port").getInt();
            config.redis.password = pluginConfig.node("redis", "password").getString();
        } catch (IOException e) {
            logger.error("Could not load config file.", e);
        }
    }
}
