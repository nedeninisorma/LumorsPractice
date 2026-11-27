package me.arzolk.practice.rank;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;

public class RankManager {
    private final PracticePlugin plugin;
    private final List<RankTier> ranks;
    private final List<String> specialRanks;
    private File file;
    private YamlConfiguration config;

    public RankManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.ranks = new ArrayList<RankTier>();
        this.specialRanks = new ArrayList<String>();
        this.file = new File(plugin.getDataFolder(), "ranks.yml");
        this.load();
    }

    public boolean hasSpecialRank(Player player) {
        if (this.specialRanks.isEmpty()) {
            return false;
        }
        try {
            ServicesManager servicesManager = Bukkit.getServicesManager();
            Class<?> luckPermsClass = Class.forName("net.luckperms.api.LuckPerms");
            RegisteredServiceProvider provider = servicesManager.getRegistration(luckPermsClass);
            if (provider != null) {
                Object luckPerms = provider.getProvider();
                Method getUserManagerMethod = luckPermsClass.getMethod("getUserManager", new Class[0]);
                Object userManager = getUserManagerMethod.invoke(luckPerms, new Object[0]);
                Method getUserMethod = userManager.getClass().getMethod("getUser", UUID.class);
                Object user = getUserMethod.invoke(userManager, player.getUniqueId());
                if (user != null) {
                    Method getPrimaryGroupMethod = user.getClass().getMethod("getPrimaryGroup", new Class[0]);
                    String primaryGroup = (String)getPrimaryGroupMethod.invoke(user, new Object[0]);
                    for (String specialRank : this.specialRanks) {
                        if (primaryGroup != null && primaryGroup.equalsIgnoreCase(specialRank)) {
                            return true;
                        }
                        try {
                            Method getNodesMethod = user.getClass().getMethod("getNodes", new Class[0]);
                            Collection nodes = (Collection)getNodesMethod.invoke(user, new Object[0]);
                            for (Object node : nodes) {
                                Method getGroupNameMethod;
                                String groupName;
                                Class<?> inheritanceNodeClass = Class.forName("net.luckperms.api.node.types.InheritanceNode");
                                if (!inheritanceNodeClass.isInstance(node) || (groupName = (String)(getGroupNameMethod = inheritanceNodeClass.getMethod("getGroupName", new Class[0])).invoke(node, new Object[0])) == null || !groupName.equalsIgnoreCase(specialRank)) continue;
                                return true;
                            }
                        } catch (Exception exception) {
                        }
                    }
                }
            }
        } catch (Exception exception) {
            // empty catch block
        }
        return false;
    }

    public void load() {
        ConfigurationSection section;
        if (!this.file.exists()) {
            this.plugin.saveResource("ranks.yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration((File)this.file);
        this.ranks.clear();
        this.specialRanks.clear();
        List specialRanksList = this.config.getStringList("special_ranks");
        if (specialRanksList != null) {
            this.specialRanks.addAll(specialRanksList);
        }
        if ((section = this.config.getConfigurationSection("ranks")) != null) {
            ArrayList keys = new ArrayList(section.getKeys(false));
            int totalRanks = keys.size();
            for (int i = 0; i < keys.size(); ++i) {
                String key = (String)keys.get(i);
                String display = section.getString(key + ".display", key);
                double hours = section.getDouble(key + ".hours", 0.0);
                int cost = section.getInt(key + ".coins", 0);
                int priority = totalRanks - 1 - i;
                this.ranks.add(new RankTier(key, display, hours, cost, priority));
            }
            this.ranks.sort((a, b) -> Integer.compare(b.getPriority(), a.getPriority()));
        }
    }

    public void reload() {
        this.load();
        for (Player online : this.plugin.getServer().getOnlinePlayers()) {
            this.plugin.updatePlayerDisplay(online);
        }
        this.plugin.getLogger().info("Ranks reloaded! Total ranks: " + this.ranks.size());
    }

    public void save() {
        try {
            this.config.save(this.file);
        } catch (IOException e) {
            this.plugin.getLogger().severe("ranks.yml kaydedilemedi: " + e.getMessage());
        }
    }

    public RankTier getCurrentRank(Player player) {
        String rankName = this.plugin.getPlayerDataManager().getRank(player.getUniqueId());
        for (RankTier tier : this.ranks) {
            if (!tier.getName().equalsIgnoreCase(rankName)) continue;
            return tier;
        }
        return this.ranks.isEmpty() ? null : this.ranks.get(0);
    }

    public String getRankDisplayFormatted(Player player) {
        RankTier tier = this.getCurrentRank(player);
        if (tier == null) {
            return "";
        }
        return tier.getDisplayFormatted();
    }

    public RankTier getNextRank(Player player) {
        RankTier current = this.getCurrentRank(player);
        if (current == null) {
            return null;
        }
        int idx = this.ranks.indexOf(current);
        if (idx >= 0 && idx + 1 < this.ranks.size()) {
            return this.ranks.get(idx + 1);
        }
        return null;
    }

    public boolean canRankUp(Player player) {
        RankTier next = this.getNextRank(player);
        if (next == null) {
            return false;
        }
        int coins = this.plugin.getPlayerDataManager().getCoins(player.getUniqueId());
        double hours = this.getPlayHours(player);
        return coins >= next.getCost() && hours >= next.getHours();
    }

    public boolean rankUp(Player player) {
        RankTier next = this.getNextRank(player);
        if (next == null) {
            return false;
        }
        if (!this.canRankUp(player)) {
            return false;
        }
        this.plugin.getPlayerDataManager().removeCoins(player.getUniqueId(), next.getCost());
        this.plugin.getPlayerDataManager().setRank(player.getUniqueId(), next.getName());
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aR\u00fctbe atlad\u0131n! Yeni r\u00fctbe: \u00a7e" + next.getDisplayFormatted());
        return true;
    }

    public double getPlayHours(Player player) {
        long ticks = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
        return (double)ticks / 20.0 / 3600.0;
    }

    public List<RankTier> getRanks() {
        return new ArrayList<RankTier>(this.ranks);
    }

    public int getRankPriority(Player player) {
        RankTier tier = this.getCurrentRank(player);
        return tier != null ? tier.getPriority() : -1;
    }

    public static class RankTier {
        private final String name;
        private final String display;
        private final double hours;
        private final int cost;
        private final int priority;

        public RankTier(String name, String display, double hours, int cost, int priority) {
            this.name = name;
            this.display = display;
            this.hours = hours;
            this.cost = cost;
            this.priority = priority;
        }

        public String getName() {
            return this.name;
        }

        public String getDisplay() {
            return this.display;
        }

        public String getDisplayFormatted() {
            return StringUtil.translateHexColors(this.display);
        }

        public double getHours() {
            return this.hours;
        }

        public int getCost() {
            return this.cost;
        }

        public int getPriority() {
            return this.priority;
        }
    }
}

