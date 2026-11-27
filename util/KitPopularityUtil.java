package me.arzolk.practice.util;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class KitPopularityUtil {
    private static final Map<String, Integer> kitPlayCounts = new HashMap<String, Integer>();
    private static File statsFile;
    private static FileConfiguration statsConfig;

    public static void loadKitStats(PracticePlugin plugin) {
        statsFile = new File(plugin.getDataFolder(), "kit_stats.yml");
        if (!statsFile.exists()) {
            try {
                statsFile.createNewFile();
            } catch (IOException iOException) {
                // empty catch block
            }
        }
        statsConfig = YamlConfiguration.loadConfiguration((File)statsFile);
        for (String key : statsConfig.getKeys(false)) {
            kitPlayCounts.put(key, statsConfig.getInt(key));
        }
    }

    private static void saveStats() {
        if (statsFile == null || statsConfig == null) {
            return;
        }
        try {
            for (Map.Entry<String, Integer> entry : kitPlayCounts.entrySet()) {
                statsConfig.set(entry.getKey(), (Object)entry.getValue());
            }
            statsConfig.save(statsFile);
        } catch (IOException iOException) {
            // empty catch block
        }
    }

    public static void incrementKitPlayCount(PracticePlugin plugin, String kitName) {
        String key = kitName.toLowerCase();
        kitPlayCounts.put(key, kitPlayCounts.getOrDefault(key, 0) + 1);
        KitPopularityUtil.saveStats();
    }

    public static int getKitPlayCount(PracticePlugin plugin, String kitName) {
        return kitPlayCounts.getOrDefault(kitName.toLowerCase(), 0);
    }

    public static List<Kit> sortKitsByPopularity(PracticePlugin plugin, List<Kit> kits) {
        return kits.stream().sorted((k1, k2) -> {
            int count1 = KitPopularityUtil.getKitPlayCount(plugin, k1.getName());
            int count2 = KitPopularityUtil.getKitPlayCount(plugin, k2.getName());
            return Integer.compare(count2, count1);
        }).collect(Collectors.toList());
    }
}

