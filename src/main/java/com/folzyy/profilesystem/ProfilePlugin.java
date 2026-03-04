package com.folzyy.profilesystem;

import org.bukkit.plugin.java.JavaPlugin;
import java.util.Objects;

public final class ProfilePlugin extends JavaPlugin {

    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        this.databaseManager = new DatabaseManager(this);

        try {
            databaseManager.setup();
            getLogger().info("База даних успішно ініціалізована.");
        } catch (Exception e) {
            getLogger().severe("Критична помилка БД! Вимикаю плагін.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Реєстрація команди
        Objects.requireNonNull(getCommand("balance")).setExecutor(new BalanceCommand(this));

        getLogger().info("ProfileSystem активовано успішно!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}