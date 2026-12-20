package com.example.battlepass;

import com.example.battlepass.command.BattlePassCommand;
import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.gui.AdminGuiListener;
import com.example.battlepass.gui.BattlePassGui;
import com.example.battlepass.gui.BattlePassGuiListener;
import com.example.battlepass.service.BattlePassService;
import com.example.battlepass.storage.SqliteStorage;
import com.example.battlepass.util.TextUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.SQLException;
import java.util.Objects;

public final class BattlePassPlugin extends JavaPlugin {

    private BattlePassConfig battlePassConfig;
    private SqliteStorage storage;
    private BattlePassService service;
    private BattlePassGui gui;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.battlePassConfig = new BattlePassConfig(this);
        this.battlePassConfig.reload();

        File dbFile = new File(getDataFolder(), battlePassConfig.getSqliteFileName());
        this.storage = new SqliteStorage(dbFile);
        try {
            this.storage.initialize();
        } catch (SQLException e) {
            getLogger().severe("Failed to initialize SQLite storage: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.service = new BattlePassService(this, battlePassConfig, storage);
        this.gui = new BattlePassGui(battlePassConfig, service);

        AdminGuiListener adminGuiListener = new AdminGuiListener(service, battlePassConfig);
        BattlePassCommand commandExecutor = new BattlePassCommand(this, battlePassConfig, service, gui, adminGuiListener);
        PluginCommand cmd = Objects.requireNonNull(getCommand("bpass"), "Command bpass missing in plugin.yml");
        cmd.setExecutor(commandExecutor);
        cmd.setTabCompleter(commandExecutor);

        getServer().getPluginManager().registerEvents(new BattlePassGuiListener(service, gui, battlePassConfig), this);
        getServer().getPluginManager().registerEvents(adminGuiListener, this);

        getLogger().info("BattlePass31 enabled successfully (31-day schedule active).");
    }

    @Override
    public void onDisable() {
        if (service != null) {
            service.shutdown();
        }
        if (storage != null) {
            storage.close();
        }
        getLogger().info("BattlePass31 disabled.");
    }

    public void reloadPluginConfig() {
        reloadConfig();
        battlePassConfig.reload();
        TextUtil.clearCache();
    }
}
