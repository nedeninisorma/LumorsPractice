package me.arzolk.practice.data;

import me.arzolk.practice.PracticePlugin;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DatabaseManager {

    private final PracticePlugin plugin;
    private Connection connection;

    public DatabaseManager(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void init() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            File dbFile = new File(dataFolder, "practice.db");
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();

            connection = DriverManager.getConnection(url);
            createTables();
            
            plugin.getLogger().info("Database bağlantısı başarılı!");
        } catch (SQLException e) {
            plugin.getLogger().severe("Database bağlantı hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        String createTable = "CREATE TABLE IF NOT EXISTS player_stats (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "wins INTEGER DEFAULT 0, " +
                "losses INTEGER DEFAULT 0, " +
                "unranked_wins INTEGER DEFAULT 0, " +
                "unranked_losses INTEGER DEFAULT 0, " +
                "elo INTEGER DEFAULT 1000, " +
                "kills INTEGER DEFAULT 0, " +
                "deaths INTEGER DEFAULT 0, " +
                "coins INTEGER DEFAULT 0, " +
                "rank VARCHAR(32) DEFAULT 'Çaylak', " +
                "win_streak INTEGER DEFAULT 0, " +
                "best_win_streak INTEGER DEFAULT 0, " +
                "last_kit_name VARCHAR(50), " +
                "last_match_ranked INTEGER DEFAULT 0" +
                ")";
        
        try (PreparedStatement stmt = connection.prepareStatement(createTable)) {
            stmt.execute();
        }

        // Try to add missing columns for existing databases
        try (PreparedStatement alterCoins = connection.prepareStatement("ALTER TABLE player_stats ADD COLUMN coins INTEGER DEFAULT 0")) {
            alterCoins.execute();
        } catch (SQLException ignored) {}
        try (PreparedStatement alterRank = connection.prepareStatement("ALTER TABLE player_stats ADD COLUMN rank VARCHAR(32) DEFAULT 'Çaylak'")) {
            alterRank.execute();
        } catch (SQLException ignored) {}
        try (PreparedStatement alterLastKit = connection.prepareStatement("ALTER TABLE player_stats ADD COLUMN last_kit_name VARCHAR(50)")) {
            alterLastKit.execute();
        } catch (SQLException ignored) {}
        try (PreparedStatement alterLastRanked = connection.prepareStatement("ALTER TABLE player_stats ADD COLUMN last_match_ranked INTEGER DEFAULT 0")) {
            alterLastRanked.execute();
        } catch (SQLException ignored) {}
        
        // Kit daily stats table
        String createKitDailyTable = "CREATE TABLE IF NOT EXISTS kit_daily_stats (" +
                "uuid VARCHAR(36), " +
                "kit_name VARCHAR(50), " +
                "daily_streak INTEGER DEFAULT 0, " +
                "daily_wins INTEGER DEFAULT 0, " +
                "last_reset_date VARCHAR(20), " +
                "PRIMARY KEY (uuid, kit_name)" +
                ")";
        
        try (PreparedStatement stmt = connection.prepareStatement(createKitDailyTable)) {
            stmt.execute();
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                File dataFolder = plugin.getDataFolder();
                File dbFile = new File(dataFolder, "practice.db");
                String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
                connection = DriverManager.getConnection(url);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Database yeniden bağlantı hatası: " + e.getMessage());
        }
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Database kapatma hatası: " + e.getMessage());
        }
    }
}

