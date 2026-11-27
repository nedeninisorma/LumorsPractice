package me.arzolk.practice.data;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public class PlayerDataManager {
    private final PracticePlugin plugin;
    private final File dataFolder;
    private final Map<UUID, Integer> currentKillStreak = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> unrankedWins = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> unrankedLosses = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> kills = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> deaths = new HashMap<UUID, Integer>();

    public PlayerDataManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "players");
        if (!this.dataFolder.exists()) {
            this.dataFolder.mkdirs();
        }
    }

    private File getPlayerFile(UUID uuid) {
        OfflinePlayer op = Bukkit.getOfflinePlayer((UUID)uuid);
        String name = op.getName();
        if (name == null) {
            name = uuid.toString();
        }
        return new File(this.dataFolder, name + ".yml");
    }

    public FileConfiguration getPlayerConfig(UUID uuid) {
        return YamlConfiguration.loadConfiguration((File)this.getPlayerFile(uuid));
    }

    public void savePlayerConfig(UUID uuid, FileConfiguration config) {
        try {
            config.save(this.getPlayerFile(uuid));
        } catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not save player data for " + String.valueOf(uuid), e);
        }
    }

    public void loadPlayer(UUID uuid) {
        FileConfiguration config;
        File file = this.getPlayerFile(uuid);
        if (!file.exists()) {
            try {
                file.createNewFile();
                config = this.getPlayerConfig(uuid);
                config.set("uuid", (Object)uuid.toString());
                config.set("wins", (Object)0);
                config.set("losses", (Object)0);
                config.set("unrankedWins", (Object)0);
                config.set("unrankedLosses", (Object)0);
                config.set("kills", (Object)0);
                config.set("deaths", (Object)0);
                config.set("playtime", (Object)0);
                config.set("rank", (Object)"\u00c7aylak");
                this.savePlayerConfig(uuid, config);
            } catch (IOException e) {
                this.plugin.getLogger().log(Level.SEVERE, "Could not create player file for " + String.valueOf(uuid), e);
            }
        }
        config = this.getPlayerConfig(uuid);
        this.unrankedWins.put(uuid, config.getInt("unranked_wins", 0));
        this.unrankedLosses.put(uuid, config.getInt("unranked_losses", 0));
        this.kills.put(uuid, config.getInt("kills", 0));
        this.deaths.put(uuid, config.getInt("deaths", 0));
    }

    public int getWins(UUID uuid) {
        return this.getInt(uuid, "wins");
    }

    public void setWins(UUID uuid, int wins) {
        this.updateInt(uuid, "wins", wins);
    }

    public int getLosses(UUID uuid) {
        return this.getInt(uuid, "losses");
    }

    public void setLosses(UUID uuid, int losses) {
        this.updateInt(uuid, "losses", losses);
    }

    public int getUnrankedWins(UUID uuid) {
        return this.unrankedWins.getOrDefault(uuid, 0);
    }

    public int getUnrankedLosses(UUID uuid) {
        return this.unrankedLosses.getOrDefault(uuid, 0);
    }

    public int getKills(UUID uuid) {
        return this.kills.getOrDefault(uuid, 0);
    }

    public void setKills(UUID uuid, int kills) {
        this.updateInt(uuid, "kills", kills);
    }

    public int getDeaths(UUID uuid) {
        return this.getInt(uuid, "deaths");
    }

    public void setDeaths(UUID uuid, int deaths) {
        this.updateInt(uuid, "deaths", deaths);
    }

    public int getBestKillStreak(UUID uuid) {
        return this.getInt(uuid, "best_kill_streak");
    }

    public int getWinStreak(UUID uuid) {
        return this.getInt(uuid, "win_streak");
    }

    public void setWinStreak(UUID uuid, int streak) {
        this.updateInt(uuid, "win_streak", streak);
    }

    public int getBestWinStreak(UUID uuid) {
        return this.getInt(uuid, "best_win_streak");
    }

    public int getPlaytime(UUID uuid) {
        return this.getInt(uuid, "playtime");
    }

    public void setPlaytime(UUID uuid, int minutes) {
        this.updateInt(uuid, "playtime", minutes);
    }

    public void removePlaytime(UUID uuid, int minutes) {
        this.setPlaytime(uuid, Math.max(0, this.getPlaytime(uuid) - minutes));
    }

    public String getRank(UUID uuid) {
        return this.getString(uuid, "rank", "\u00c7aylak");
    }

    public void addWin(UUID uuid) {
        this.updateInt(uuid, "wins", this.getWins(uuid) + 1);
        int streak = this.getWinStreak(uuid) + 1;
        this.updateInt(uuid, "win_streak", streak);
        if (streak > this.getBestWinStreak(uuid)) {
            this.updateInt(uuid, "best_win_streak", streak);
        }
    }

    public void addLoss(UUID uuid) {
        this.updateInt(uuid, "losses", this.getLosses(uuid) + 1);
        this.updateInt(uuid, "win_streak", 0);
    }

    public void addUnrankedWin(UUID uuid) {
        this.updateInt(uuid, "unranked_wins", this.getUnrankedWins(uuid) + 1);
    }

    public void addUnrankedLoss(UUID uuid) {
        this.unrankedLosses.put(uuid, this.getUnrankedLosses(uuid) + 1);
    }

    public void addKill(UUID uuid) {
        this.updateInt(uuid, "kills", this.getKills(uuid) + 1);
        int streak = this.getCurrentKillStreak(uuid) + 1;
        this.currentKillStreak.put(uuid, streak);
        if (streak > this.getBestKillStreak(uuid)) {
            this.updateInt(uuid, "best_kill_streak", streak);
        }
    }

    public void addDeath(UUID uuid) {
        this.updateInt(uuid, "deaths", this.getDeaths(uuid) + 1);
        this.currentKillStreak.put(uuid, 0);
    }

    public int getCurrentKillStreak(UUID uuid) {
        return this.currentKillStreak.getOrDefault(uuid, 0);
    }

    public void addCoins(UUID uuid, int amount) {
        this.updateInt(uuid, "coins", this.getCoins(uuid) + amount);
    }

    public void removeCoins(UUID uuid, int amount) {
        this.updateInt(uuid, "coins", Math.max(0, this.getCoins(uuid) - amount));
    }

    public void setCoins(UUID uuid, int amount) {
        this.updateInt(uuid, "coins", Math.max(0, amount));
    }

    public int getCoins(UUID uuid) {
        return this.getInt(uuid, "coins");
    }

    public void setRank(UUID uuid, String rank) {
        this.updateString(uuid, "rank", rank);
    }

    public void addPlaytime(UUID uuid, int minutes) {
        this.updateInt(uuid, "playtime", this.getPlaytime(uuid) + minutes);
    }

    public void resetStats(UUID uuid) {
        FileConfiguration config = this.getPlayerConfig(uuid);
        config.set("wins", (Object)0);
        config.set("losses", (Object)0);
        config.set("unranked_wins", (Object)0);
        config.set("unranked_losses", (Object)0);
        config.set("kills", (Object)0);
        config.set("deaths", (Object)0);
        config.set("win_streak", (Object)0);
        config.set("best_win_streak", (Object)0);
        this.savePlayerConfig(uuid, config);
    }

    private int getInt(UUID uuid, String path) {
        return this.getPlayerConfig(uuid).getInt(path, 0);
    }

    private String getString(UUID uuid, String path, String def) {
        return this.getPlayerConfig(uuid).getString(path, def);
    }

    private void updateInt(UUID uuid, String path, int val) {
        FileConfiguration config = this.getPlayerConfig(uuid);
        config.set(path, (Object)val);
        this.savePlayerConfig(uuid, config);
    }

    private void updateString(UUID uuid, String path, String val) {
        FileConfiguration config = this.getPlayerConfig(uuid);
        config.set(path, (Object)val);
        this.savePlayerConfig(uuid, config);
    }

    public List<UUID> getAllPlayers() {
        ArrayList<UUID> players = new ArrayList<UUID>();
        File[] files = this.dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files != null) {
            for (File file : files) {
                try {
                    YamlConfiguration config = YamlConfiguration.loadConfiguration((File)file);
                    String uuidStr = config.getString("uuid");
                    if (uuidStr == null) continue;
                    players.add(UUID.fromString(uuidStr));
                } catch (Exception exception) {
                    // empty catch block
                }
            }
        }
        return players;
    }

    public int getKitWins(UUID uuid, String kitName) {
        return this.getInt(uuid, "kits." + kitName.toLowerCase() + ".wins");
    }

    public void addKitWin(UUID uuid, String kitName) {
        String base = "kits." + kitName.toLowerCase() + ".wins";
        this.updateInt(uuid, base, this.getInt(uuid, base) + 1);
    }

    public void addKitLoss(UUID uuid, String kitName) {
        String base = "kits." + kitName.toLowerCase() + ".losses";
        this.updateInt(uuid, base, this.getInt(uuid, base) + 1);
    }

    public void addKitDailyWin(UUID uuid, String kitName) {
        String base = "kits." + kitName.toLowerCase() + ".daily_wins";
        this.updateInt(uuid, base, this.getInt(uuid, base) + 1);
        String streakBase = "kits." + kitName.toLowerCase() + ".daily_streak";
        this.updateInt(uuid, streakBase, this.getInt(uuid, streakBase) + 1);
    }

    public void addKitDailyLoss(UUID uuid, String kitName) {
        String base = "kits." + kitName.toLowerCase() + ".daily_losses";
        this.updateInt(uuid, base, this.getInt(uuid, base) + 1);
        String streakBase = "kits." + kitName.toLowerCase() + ".daily_streak";
        this.updateInt(uuid, streakBase, 0);
    }

    public int getKitDailyStreak(UUID uuid, String kitName) {
        return this.getInt(uuid, "kits." + kitName.toLowerCase() + ".daily_streak");
    }

    public List<TopPlayer> getTopPlayersByKitDailyWins(String kitName, int limit) {
        ArrayList<TopPlayer> tops = new ArrayList<TopPlayer>();
        File[] files = this.dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return tops;
        }
        for (File file : files) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration((File)file);
            String name2 = file.getName().replace(".yml", "");
            int wins = config.getInt("kits." + kitName.toLowerCase() + ".daily_wins", 0);
            if (wins <= 0) continue;
            tops.add(new TopPlayer(name2, wins));
        }
        tops.sort((a, b) -> Integer.compare(b.value, a.value));
        return tops.size() > limit ? tops.subList(0, limit) : tops;
    }

    public void savePlayerKit(UUID uuid, String kitName, Kit kit) {
        this.savePlayerKit(uuid, kitName, kit.getArmor(), kit.getInventory(), kit.getOffhandItem(), kit.getTrimPattern(), kit.getTrimMaterial());
    }

    public void savePlayerKit(UUID uuid, String kitName, PlayerKitData data) {
        this.savePlayerKit(uuid, kitName, data.getArmor(), data.getInventory(), data.getOffhand(), data.getTrimPattern(), data.getTrimMaterial());
    }

    public void savePlayerKit(UUID uuid, String kitName, ItemStack[] armor, ItemStack[] inv, ItemStack offhand, String trimPattern, String trimMaterial) {
        FileConfiguration config = this.getPlayerConfig(uuid);
        String base = "kits." + kitName.toLowerCase();
        config.set(base + ".armor", (Object)armor);
        config.set(base + ".inventory", (Object)inv);
        config.set(base + ".offhand", (Object)offhand);
        config.set(base + ".trimPattern", (Object)trimPattern);
        config.set(base + ".trimMaterial", (Object)trimMaterial);
        this.savePlayerConfig(uuid, config);
    }

    public PlayerKitData loadPlayerKit(UUID uuid, String kitName) {
        String base;
        FileConfiguration config = this.getPlayerConfig(uuid);
        if (!config.contains(base = "kits." + kitName.toLowerCase())) {
            return null;
        }
        @SuppressWarnings("unchecked")
        List<Object> armorList = (List<Object>)config.get(base + ".armor");
        @SuppressWarnings("unchecked")
        List<Object> invList = (List<Object>)config.get(base + ".inventory");
        ItemStack[] armor = armorList != null ? armorList.toArray(new ItemStack[0]) : new ItemStack[0];
        ItemStack[] inv = invList != null ? invList.toArray(new ItemStack[0]) : new ItemStack[0];
        ItemStack offhand = config.getItemStack(base + ".offhand");
        String trimPattern = config.getString(base + ".trimPattern");
        String trimMaterial = config.getString(base + ".trimMaterial");
        return new PlayerKitData(armor, inv, offhand, trimPattern, trimMaterial);
    }

    public void updatePlayerKitTrim(UUID uuid, String kitName, String pattern, String material) {
        FileConfiguration config = this.getPlayerConfig(uuid);
        String base = "kits." + kitName.toLowerCase();
        if (pattern != null) {
            config.set(base + ".trimPattern", pattern);
        }
        if (material != null) {
            config.set(base + ".trimMaterial", material);
        }
        if (pattern == null && material == null) {
            config.set(base + ".trimPattern", null);
            config.set(base + ".trimMaterial", null);
        }
        this.savePlayerConfig(uuid, config);
    }

    public List<TopPlayer> getTopPlayers(String stat, int limit) {
        return this.getAllPlayers().stream().map(uuid -> {
            int value = 0;
            switch (stat.toLowerCase()) {
                case "wins": {
                    value = this.getWins((UUID)uuid);
                    break;
                }
                case "kills": {
                    value = this.getKills((UUID)uuid);
                    break;
                }
                case "deaths": {
                    value = this.getDeaths((UUID)uuid);
                    break;
                }
                case "coins": {
                    value = this.getCoins((UUID)uuid);
                }
            }
            return new TopPlayer(Bukkit.getOfflinePlayer((UUID)uuid).getName(), value);
        }).filter(tp -> tp.getWins() > 0).sorted((a, b) -> Integer.compare(b.getWins(), a.getWins())).limit(limit).collect(Collectors.toList());
    }

    public int getPlayerRank(UUID playerUuid, String stat) {
        int playerValue = 0;
        switch (stat.toLowerCase()) {
            case "wins": {
                playerValue = this.getWins(playerUuid);
                break;
            }
            case "kills": {
                playerValue = this.getKills(playerUuid);
                break;
            }
            case "deaths": {
                playerValue = this.getDeaths(playerUuid);
            }
        }
        int finalValue = playerValue;
        long rank = this.getAllPlayers().stream().filter(uuid -> {
            int val = 0;
            switch (stat.toLowerCase()) {
                case "wins": {
                    val = this.getWins((UUID)uuid);
                    break;
                }
                case "kills": {
                    val = this.getKills((UUID)uuid);
                    break;
                }
                case "deaths": {
                    val = this.getDeaths((UUID)uuid);
                }
            }
            return val > finalValue;
        }).count();
        return (int)rank + 1;
    }

    public int getPlayerKitRank(UUID playerUuid, String kitName) {
        int playerValue = this.getKitWins(playerUuid, kitName);
        long rank = this.getAllPlayers().stream().filter(uuid -> this.getKitWins((UUID)uuid, kitName) > playerValue).count();
        return (int)rank + 1;
    }

    public List<TopPlayer> getTopPlayersByKitWins(String kitName, int limit) {
        ArrayList<TopPlayer> tops = new ArrayList<TopPlayer>();
        File[] files = this.dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return tops;
        }
        for (File file : files) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration((File)file);
            String name2 = file.getName().replace(".yml", "");
            int wins = config.getInt("kits." + kitName.toLowerCase() + ".wins", 0);
            if (wins <= 0) continue;
            tops.add(new TopPlayer(name2, wins));
        }
        tops.sort((a, b) -> Integer.compare(b.value, a.value));
        return tops.size() > limit ? tops.subList(0, limit) : tops;
    }

    public String getLastKitName(UUID uuid) {
        return this.getString(uuid, "last_kit_name", null);
    }

    public void setLastKitName(UUID uuid, String name) {
        this.updateString(uuid, "last_kit_name", name);
    }

    public boolean getLastMatchRanked(UUID uuid) {
        return this.getInt(uuid, "last_match_ranked") == 1;
    }

    public void setLastMatchRanked(UUID uuid, boolean ranked) {
        this.updateInt(uuid, "last_match_ranked", ranked ? 1 : 0);
    }

    public int getActiveCrystalLayout(UUID uuid) {
        return this.getInt(uuid, "crystal_active_layout");
    }

    public void setActiveCrystalLayout(UUID uuid, int layout) {
        this.updateInt(uuid, "crystal_active_layout", layout);
    }

    public static class TopPlayer {
        private final String name;
        private final int value;

        public TopPlayer(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return this.name;
        }

        public int getWins() {
            return this.value;
        }
    }

    public static class PlayerKitData {
        private final ItemStack[] armor;
        private final ItemStack[] inventory;
        private final ItemStack offhand;
        private final String trimPattern;
        private final String trimMaterial;

        public PlayerKitData(ItemStack[] armor, ItemStack[] inventory, ItemStack offhand, String trimPattern, String trimMaterial) {
            this.armor = armor;
            this.inventory = inventory;
            this.offhand = offhand;
            this.trimPattern = trimPattern;
            this.trimMaterial = trimMaterial;
        }

        public ItemStack[] getArmor() {
            return this.armor;
        }

        public ItemStack[] getInventory() {
            return this.inventory;
        }

        public ItemStack getOffhand() {
            return this.offhand;
        }

        public String getTrimPattern() {
            return this.trimPattern;
        }

        public String getTrimMaterial() {
            return this.trimMaterial;
        }
    }
}

