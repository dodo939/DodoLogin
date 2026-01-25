package com.dodo939.dodoLogin;

import com.velocitypowered.api.command.SimpleCommand;

public class Commands implements SimpleCommand {
    private final DodoLogin plugin;

    public Commands(DodoLogin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Invocation invocation) {
        plugin.loadDefaultConfig();
        plugin.loadConfig();
        RedisManager.init();

        invocation.source().sendPlainMessage("Reloaded config.");
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("dodologin.admin");
    }
}
