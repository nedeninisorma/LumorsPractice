package me.arzolk.practice.config;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.util.StringUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

public class PracticeConfig {
    private final PracticePlugin plugin;
    private FileConfiguration config;

    public PracticeConfig(PracticePlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reload() {
        this.plugin.reloadConfig();
        this.config = this.plugin.getConfig();
    }

    public String getDatabaseType() {
        return this.config.getString("database.type", "sqlite");
    }

    public String getDatabaseHost() {
        return this.config.getString("database.host", "localhost");
    }

    public int getDatabasePort() {
        return this.config.getInt("database.port", 3306);
    }

    public String getDatabaseName() {
        return this.config.getString("database.name", "practice");
    }

    public String getDatabaseUser() {
        return this.config.getString("database.user", "root");
    }

    public String getDatabasePassword() {
        return this.config.getString("database.password", "");
    }

    public int getMaxArenas() {
        return this.config.getInt("settings.max-arenas", 50);
    }

    public int getMatchDuration() {
        return this.config.getInt("settings.match-duration", 600);
    }

    public boolean isRankedEnabled() {
        return this.config.getBoolean("settings.ranked-enabled", true);
    }

    public boolean isUnrankedEnabled() {
        return this.config.getBoolean("settings.unranked-enabled", true);
    }

    public int getQueueTimeout() {
        return this.config.getInt("settings.queue-timeout", 60);
    }

    public boolean isStatsEnabled() {
        return this.config.getBoolean("settings.stats-enabled", true);
    }

    public String getPrefix() {
        String prefix = this.config.getString("messages.prefix", "&#FF0000LumorsMc &7");
        return StringUtil.translateHexColors(prefix);
    }

    public String getNoPermission() {
        return this.config.getString("messages.no-permission", "&cBu komutu kullanmak i\u00e7in yetkiniz yok!");
    }

    public String getPlayerNotFound() {
        return this.config.getString("messages.player-not-found", "&cOyuncu bulunamad\u0131!");
    }

    public Location getLobbyLocation() {
        World world;
        if (this.config.contains("lobby.location.world") && this.config.contains("lobby.location.x") && this.config.contains("lobby.location.y") && this.config.contains("lobby.location.z")) {
            String worldName = this.config.getString("lobby.location.world");
            World world2 = this.plugin.getServer().getWorld(worldName);
            if (world2 != null) {
                double x = this.config.getDouble("lobby.location.x");
                double y = this.config.getDouble("lobby.location.y");
                double z = this.config.getDouble("lobby.location.z");
                float yaw = (float)this.config.getDouble("lobby.location.yaw", 0.0);
                float pitch = (float)this.config.getDouble("lobby.location.pitch", 0.0);
                return new Location(world2, x, y, z, yaw, pitch);
            }
        }
        if ((world = (World)this.plugin.getServer().getWorlds().get(0)) != null) {
            return world.getSpawnLocation();
        }
        return null;
    }
}

