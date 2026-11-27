package me.arzolk.practice.config;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.configuration.file.YamlConfiguration;

public class ScoreboardConfig {
    private final PracticePlugin plugin;
    private final Map<String, ScoreboardData> scoreboardMap = new HashMap<String, ScoreboardData>();

    public ScoreboardConfig(PracticePlugin plugin) {
        this.plugin = plugin;
        this.loadConfig();
    }

    public void loadConfig() {
        File configFile = new File(this.plugin.getDataFolder(), "scoreboards.yml");
        if (!configFile.exists()) {
            this.plugin.saveResource("scoreboards.yml", false);
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration((File)configFile);
        this.scoreboardMap.clear();
        for (String key : config.getKeys(false)) {
            if (!config.isConfigurationSection(key)) continue;
            String title = config.getString(key + ".title", "&e&lPRACTICE");
            List lines = config.getStringList(key + ".lines");
            this.scoreboardMap.put(key, new ScoreboardData(title, lines));
        }
    }

    public void reloadConfig() {
        this.loadConfig();
        this.plugin.getLogger().info("Scoreboard configuration reloaded.");
    }

    public ScoreboardData getScoreboardData(String type) {
        return this.scoreboardMap.getOrDefault(type, this.getDefaultData(type));
    }

    private ScoreboardData getDefaultData(String type) {
        return new ScoreboardData("\u00a7e\u00a7lPRACTICE", Arrays.asList("\u00a77Default " + type));
    }

    public ScoreboardData getLobbyScoreboard() {
        return this.getScoreboardData("lobby");
    }

    public ScoreboardData getQueueScoreboard() {
        return this.getScoreboardData("queue");
    }

    public ScoreboardData getMatchScoreboard() {
        return this.getScoreboardData("match");
    }

    public ScoreboardData getPostMatchScoreboard() {
        return this.getScoreboardData("post_match");
    }

    public ScoreboardData getFFAScoreboard() {
        return this.getScoreboardData("ffa");
    }

    public static class ScoreboardData {
        private final String title;
        private final List<String> lines;

        public ScoreboardData(String title, List<String> lines) {
            this.title = title;
            this.lines = lines;
        }

        public String getTitle() {
            return this.title;
        }

        public List<String> getLines() {
            return new ArrayList<String>(this.lines);
        }
    }
}

