package com.folzyy.profilesystem;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {

    private final ProfilePlugin plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(ProfilePlugin plugin) {
        this.plugin = plugin;
    }

    public void setup() {
        HikariConfig config = new HikariConfig();
        // Налаштування для локальної бази даних
        config.setJdbcUrl("jdbc:mysql://localhost:3306/minecraft_db");
        config.setUsername("root");
        config.setPassword("твій_пароль"); // ЗАМІНИ НА СВІЙ

        // Професійні налаштування продуктивності
        config.setMaximumPoolSize(10);
        config.setConnectionTimeout(5000);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");

        this.dataSource = new HikariDataSource(config);
        createTables();
    }

    private void createTables() {
        String sql = "CREATE TABLE IF NOT EXISTS player_profiles (uuid VARCHAR(36) PRIMARY KEY, coins INT DEFAULT 0)";
        try (Connection conn = dataSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.execute();
        } catch (SQLException e) {
            plugin.getLogger().severe("Не вдалося створити таблиці: " + e.getMessage());
        }
    }

    // Асинхронне отримання балансу
    public CompletableFuture<Integer> getCoinsAsync(String uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT coins FROM player_profiles WHERE uuid = ?";
            try (Connection conn = dataSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("coins");
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Помилка БД при отриманні балансу: " + e.getMessage());
            }
            return 0;
        });
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}