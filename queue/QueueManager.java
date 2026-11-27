package me.arzolk.practice.queue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.SettingsGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.ItemUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class QueueManager {
    private final PracticePlugin plugin;
    private final Map<String, Map<Boolean, Set<UUID>>> queues;
    private final Map<UUID, QueueEntry> playerQueues;
    private final Map<UUID, Integer> queueMessageTasks;

    public QueueManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.queues = new ConcurrentHashMap<String, Map<Boolean, Set<UUID>>>();
        this.playerQueues = new ConcurrentHashMap<UUID, QueueEntry>();
        this.queueMessageTasks = new ConcurrentHashMap<UUID, Integer>();
        this.startMatchmakingTask();
    }

    public void addToQueue(Player player, Kit kit, boolean ranked) {
        UUID uuid = player.getUniqueId();
        this.removeFromQueue(player);
        this.queues.computeIfAbsent(kit.getName(), k -> new ConcurrentHashMap<Boolean, Set<UUID>>()).computeIfAbsent(ranked, r -> new HashSet<UUID>()).add(uuid);
        this.playerQueues.put(uuid, new QueueEntry(kit.getName(), ranked));
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§aSiçraya eklendi: " + (ranked ? "§cRanked" : "§aUnranked") + " §7- §e" + kit.getDisplayName() + "§7!");
        player.getInventory().clear();
        player.getInventory().setItem(4, ItemUtil.getQueueLeaveItem());
        player.updateInventory();
        this.plugin.getScoreboardManager().updateScoreboard(player);
        this.startQueueMessageTask(player, kit, ranked);
    }

    public void removeFromQueue(Player player) {
        Set<UUID> queue;
        Map<Boolean, Set<UUID>> kitQueues;
        UUID uuid = player.getUniqueId();
        QueueEntry entry = this.playerQueues.remove(uuid);
        this.stopQueueMessageTask(player);
        if (entry != null && (kitQueues = this.queues.get(entry.getKitName())) != null && (queue = kitQueues.get(entry.isRanked())) != null) {
            queue.remove(uuid);
        }
        if (this.plugin.getPlayerListener() != null) {
            this.plugin.getPlayerListener().givePracticeItems(player);
        } else if (player.getInventory().getItem(8) != null && player.getInventory().getItem(8).getType() == Material.BARRIER) {
            player.getInventory().setItem(8, null);
            player.updateInventory();
        }
        this.plugin.getScoreboardManager().updateScoreboard(player);
    }

    public boolean isInQueue(Player player) {
        return this.playerQueues.containsKey(player.getUniqueId());
    }

    public QueueEntry getQueueEntry(Player player) {
        return this.playerQueues.get(player.getUniqueId());
    }

    public int getTotalQueueCount() {
        int total = 0;
        for (Map<Boolean, Set<UUID>> perKit : this.queues.values()) {
            for (Set<UUID> set : perKit.values()) {
                total += set.size();
            }
        }
        return total;
    }

    public int getKitQueueCount(String kitName) {
        Map<Boolean, Set<UUID>> map = this.queues.getOrDefault(kitName, Collections.emptyMap());
        int total = 0;
        for (Set<UUID> set : map.values()) {
            total += set.size();
        }
        return total;
    }

    public int getQueueSize(String kitName, boolean ranked) {
        Map<Boolean, Set<UUID>> kitQueues = this.queues.get(kitName);
        if (kitQueues == null) {
            return 0;
        }
        Set<UUID> queue = kitQueues.get(ranked);
        return queue != null ? queue.size() : 0;
    }

    private void startMatchmakingTask() {
        this.plugin.getServer().getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            for (Map.Entry<String, Map<Boolean, Set<UUID>>> kitEntry : this.queues.entrySet()) {
                String kitName = kitEntry.getKey();
                Kit kit = this.plugin.getKitManager().getKit(kitName);
                if (kit == null) continue;
                for (Map.Entry<Boolean, Set<UUID>> rankedEntry : kitEntry.getValue().entrySet()) {
                    boolean ranked = rankedEntry.getKey();
                    Set<UUID> queue = rankedEntry.getValue();
                    if (queue.size() < 2) continue;
                    ArrayList<UUID> players = new ArrayList<UUID>(queue);
                    Collections.shuffle(players);
                    UUID player1 = players.get(0);
                    UUID player2 = players.get(1);
                    Player p1 = this.plugin.getServer().getPlayer(player1);
                    Player p2 = this.plugin.getServer().getPlayer(player2);
                    if (p1 == null || p2 == null || !p1.isOnline() || !p2.isOnline()) continue;
                    queue.remove(player1);
                    queue.remove(player2);
                    this.playerQueues.remove(player1);
                    this.playerQueues.remove(player2);
                    p1.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 80, 1));
                    p2.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 80, 1));
                    p1.sendTitle("\u00a76\u00a7lRakip Bulundu!", "\u00a77Rakip: " + p2.getName(), 10, 100, 0);
                    p2.sendTitle("\u00a76\u00a7lRakip Bulundu!", "\u00a77Rakip: " + p1.getName(), 10, 100, 0);
                    p1.playSound(p1.getLocation(), Sound.BLOCK_VAULT_ACTIVATE, 1.0f, 1.0f);
                    p2.playSound(p2.getLocation(), Sound.BLOCK_VAULT_ACTIVATE, 1.0f, 1.0f);
                    this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                        if (p1.isOnline() && p2.isOnline()) {
                            p1.removePotionEffect(PotionEffectType.DARKNESS);
                            p2.removePotionEffect(PotionEffectType.DARKNESS);
                            this.plugin.getMatchManager().startMatch(p1, p2, kit, ranked);
                        }
                    }, 60L);
                }
            }
        }, 20L, 20L);
    }

    private void startQueueMessageTask(Player player, Kit kit, boolean ranked) {
        UUID uuid = player.getUniqueId();
        String pingRangeText = "Unrestricted";
        try {
            SettingsGUI.PlayerSettings settings;
            SettingsGUI settingsGUI = SettingsGUI.getInstance();
            if (settingsGUI != null && (settings = settingsGUI.getSettings(player)) != null) {
                SettingsGUI.PingRange pingRange = settings.getPingRange();
                if (pingRange == SettingsGUI.PingRange.UNRESTRICTED) {
                    pingRangeText = "Sınırsız";
                } else if (pingRange == SettingsGUI.PingRange.MS300) {
                    pingRangeText = "300ms";
                } else if (pingRange == SettingsGUI.PingRange.MS200) {
                    pingRangeText = "200ms";
                } else if (pingRange == SettingsGUI.PingRange.MS150) {
                    pingRangeText = "150ms";
                } else if (pingRange == SettingsGUI.PingRange.MS100) {
                    pingRangeText = "100ms";
                } else if (pingRange == SettingsGUI.PingRange.MS50) {
                    pingRangeText = "50ms";
                } else {
                    pingRangeText = "Sınırsız";
                }
            }
        } catch (Exception settings) {
            // empty catch block
        }
        Object kitName = kit.getName();
        if (((String)kitName).length() > 0) {
            kitName = ((String)kitName).substring(0, 1).toUpperCase() + ((String)kitName).substring(1).toLowerCase();
        }
        String finalPingRangeText = pingRangeText;
        String finalKitName = (String)kitName;
        String queueType = ranked ? "Ranked" : "Unranked";
        player.sendMessage("");
        player.sendMessage("§e§l" + queueType + " §e§l" + finalKitName);
        player.sendMessage("§e§l · Ping Aralığı: §6" + finalPingRangeText);
        player.sendMessage("§7§oMaç aranıyor...");
        player.sendMessage("");
        int taskId = this.plugin.getServer().getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            if (!player.isOnline() || !this.isInQueue(player)) {
                this.stopQueueMessageTask(player);
                return;
            }
            player.sendMessage("");
            player.sendMessage("\u00a7e\u00a7l" + queueType + " " + finalKitName);
            player.sendMessage("\u00a7e\u00a7l \u00b7 Ping Range: \u00a76" + finalPingRangeText);
            player.sendMessage("\u00a77\u00a7oSearching for match...");
            player.sendMessage("");
        }, 100L, 100L).getTaskId();
        this.queueMessageTasks.put(uuid, taskId);
    }

    private void stopQueueMessageTask(Player player) {
        UUID uuid = player.getUniqueId();
        Integer taskId = this.queueMessageTasks.remove(uuid);
        if (taskId != null) {
            this.plugin.getServer().getScheduler().cancelTask(taskId.intValue());
        }
    }

    public void shutdown() {
        for (Integer taskId : this.queueMessageTasks.values()) {
            this.plugin.getServer().getScheduler().cancelTask(taskId.intValue());
        }
        this.queueMessageTasks.clear();
        this.queues.clear();
        this.playerQueues.clear();
    }

    public static class QueueEntry {
        private final String kitName;
        private final boolean ranked;

        public QueueEntry(String kitName, boolean ranked) {
            this.kitName = kitName;
            this.ranked = ranked;
        }

        public String getKitName() {
            return this.kitName;
        }

        public boolean isRanked() {
            return this.ranked;
        }
    }
}

