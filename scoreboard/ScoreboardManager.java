package me.arzolk.practice.scoreboard;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.config.ScoreboardConfig;
import me.arzolk.practice.gui.SettingsGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.match.Match;
import me.arzolk.practice.queue.QueueManager;
import me.arzolk.practice.rank.RankManager;
import me.arzolk.practice.util.StringUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class ScoreboardManager {
    private final PracticePlugin plugin;
    private final Map<UUID, Scoreboard> playerScoreboards;
    private final Map<UUID, Long> postMatchEndTime;
    private final Map<UUID, String> playerScoreboardType;

    public ScoreboardManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.playerScoreboards = new HashMap<UUID, Scoreboard>();
        this.postMatchEndTime = new HashMap<UUID, Long>();
        this.playerScoreboardType = new HashMap<UUID, String>();
        this.startUpdateTask();
    }

    public void setScoreboardType(Player player, String type) {
        this.playerScoreboardType.put(player.getUniqueId(), type);
    }

    public void forceReloadAll() {
        this.playerScoreboards.clear();
        this.postMatchEndTime.clear();
        for (Player online : this.plugin.getServer().getOnlinePlayers()) {
            this.updateScoreboard(online);
        }
    }

    private void startUpdateTask() {
        long interval = this.plugin.getConfig().getLong("scoreboard.update-interval", 20L);
        this.plugin.getServer().getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            for (Player player : this.plugin.getServer().getOnlinePlayers()) {
                this.updateScoreboard(player);
            }
        }, 0L, Math.max(1L, interval));
    }

    public void updateScoreboard(Player player) {
        SettingsGUI settingsGUI = SettingsGUI.getInstance();
        if (settingsGUI != null && !settingsGUI.getSettings(player).isScoreboardEnabled()) {
            this.removeScoreboard(player);
            return;
        }
        Scoreboard board = this.getOrCreateBoard(player);
        Objective objective = board.getObjective("practice");
        String title = "\u00a7c\u00a7lLumorsMc";
        Match match = this.plugin.getMatchManager().getMatch(player);
        QueueManager.QueueEntry queueEntry = this.plugin.getQueueManager().getQueueEntry(player);
        String string = this.postMatchEndTime.containsKey(player.getUniqueId()) ? this.plugin.getScoreboardConfig().getPostMatchScoreboard().getTitle() : (match != null && match.getState() == Match.MatchState.IN_PROGRESS ? this.plugin.getScoreboardConfig().getMatchScoreboard().getTitle() : (this.plugin.getFFAManager().isInFFA(player) || this.plugin.getFFAManager().isInFFALobby(player) ? this.plugin.getScoreboardConfig().getFFAScoreboard().getTitle() : (title = queueEntry != null ? this.plugin.getScoreboardConfig().getQueueScoreboard().getTitle() : this.plugin.getScoreboardConfig().getLobbyScoreboard().getTitle())));
        if (objective == null) {
            objective = board.registerNewObjective("practice", "dummy", StringUtil.translateHexColors(title));
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        } else {
            objective.setDisplayName(StringUtil.translateHexColors(title));
        }
        if (this.postMatchEndTime.containsKey(player.getUniqueId())) {
            long endTime = this.postMatchEndTime.get(player.getUniqueId());
            if (System.currentTimeMillis() < endTime) {
                this.updatePostMatchScoreboard(objective, player, match);
                player.setScoreboard(board);
                return;
            }
            this.postMatchEndTime.remove(player.getUniqueId());
        }
        if (match != null && match.getState() == Match.MatchState.IN_PROGRESS) {
            this.updateMatchScoreboard(objective, player, match);
        } else if (this.plugin.getFFAManager().isInFFA(player) || this.plugin.getFFAManager().isInFFALobby(player)) {
            this.updateFFAScoreboard(objective, player);
        } else if (queueEntry != null) {
            this.updateQueueScoreboard(objective, player, queueEntry);
        } else {
            this.updateLobbyScoreboard(objective, player);
        }
        if (player.getScoreboard() != board) {
            player.setScoreboard(board);
        }
    }

    private void updateFFAScoreboard(Objective objective, Player player) {
        ScoreboardConfig.ScoreboardData data = this.plugin.getScoreboardConfig().getFFAScoreboard();
        int kills = this.plugin.getPlayerDataManager().getKills(player.getUniqueId());
        int deaths = this.plugin.getPlayerDataManager().getDeaths(player.getUniqueId());
        int bestStreak = this.plugin.getPlayerDataManager().getBestKillStreak(player.getUniqueId());
        int currentStreak = this.plugin.getPlayerDataManager().getCurrentKillStreak(player.getUniqueId());
        double kd = deaths == 0 ? (double)kills : (double)kills / (double)deaths;
        String kdStr = String.format(Locale.US, "%.2f", kd);
        objective.setDisplayName(this.replacePlaceholdersFFA(data.getTitle(), player, kills, deaths, bestStreak, currentStreak, kdStr));
        ArrayList<String> lines = new ArrayList<String>();
        for (String line : data.getLines()) {
            lines.add(this.replacePlaceholdersFFA(line, player, kills, deaths, bestStreak, currentStreak, kdStr));
        }
        this.updateLines(player.getScoreboard(), objective, lines);
    }

    private void updateMatchScoreboard(Objective objective, Player player, Match match) {
        ScoreboardConfig.ScoreboardData data = this.plugin.getScoreboardConfig().getMatchScoreboard();
        Player opponent = this.plugin.getServer().getPlayer(match.getOpponent(player.getUniqueId()));
        int opponentPing = 0;
        String opponentName = "Bilinmiyor";
        if (opponent != null && opponent.isOnline()) {
            opponentPing = this.getPlayerPing(opponent);
            opponentName = opponent.getName();
        }
        objective.setDisplayName(this.replacePlaceholdersMatch(data.getTitle(), player, match, opponentPing, opponentName));
        ArrayList<String> lines = new ArrayList<String>();
        Kit kit = match.getKit();
        ArenaGameMode mode = kit != null ? kit.getGameMode() : new ArenaGameMode();
        for (String line : data.getLines()) {
            if (line.contains("%hits%") && !mode.isBoxing() || line.contains("%score%") && !mode.isTheBridge() && !mode.isPearlFight() || line.contains("%bed%") && !mode.isBedFight()) continue;
            lines.add(this.replacePlaceholdersMatch(line, player, match, opponentPing, opponentName));
        }
        this.updateLines(player.getScoreboard(), objective, lines);
    }

    private void updateQueueScoreboard(Objective objective, Player player, QueueManager.QueueEntry queueEntry) {
        ScoreboardConfig.ScoreboardData data = this.plugin.getScoreboardConfig().getQueueScoreboard();
        String kitName = queueEntry.getKitName();
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        String kitDisplayName = kit != null ? kit.getDisplayName() : kitName;
        SettingsGUI settingsGUI = SettingsGUI.getInstance();
        boolean pingRangeEnabled = settingsGUI != null && settingsGUI.getSettings(player).isPingRangeEnabled();
        String pingRangeStatus = pingRangeEnabled ? "\u00a7aOn" : "\u00a7cOff";
        objective.setDisplayName(this.replacePlaceholdersQueue(data.getTitle(), player, kitDisplayName, pingRangeStatus));
        ArrayList<String> lines = new ArrayList<String>();
        for (String line : data.getLines()) {
            lines.add(this.replacePlaceholdersQueue(line, player, kitDisplayName, pingRangeStatus));
        }
        this.updateLines(player.getScoreboard(), objective, lines);
    }

    private void updateLobbyScoreboard(Objective objective, Player player) {
        ScoreboardConfig.ScoreboardData data = this.plugin.getScoreboardConfig().getLobbyScoreboard();
        int wins = this.plugin.getPlayerDataManager().getWins(player.getUniqueId()) + this.plugin.getPlayerDataManager().getUnrankedWins(player.getUniqueId());
        int globalOnline = this.plugin.getServer().getOnlinePlayers().size();
        int regionOnline = this.getRegionOnlineCount(player);
        int matches = this.plugin.getMatchManager().getActiveMatchCount();
        int queue = this.plugin.getQueueManager().getTotalQueueCount();
        String rank = "Player";
        objective.setDisplayName(this.replacePlaceholdersLobby(data.getTitle(), player, wins, globalOnline, regionOnline, matches, queue, rank));
        ArrayList<String> lines = new ArrayList<String>();
        for (String line : data.getLines()) {
            lines.add(this.replacePlaceholdersLobby(line, player, wins, globalOnline, regionOnline, matches, queue, rank));
        }
        this.updateLines(player.getScoreboard(), objective, lines);
    }

    private void updatePostMatchScoreboard(Objective objective, Player player, Match match) {
        if (match == null) {
            return;
        }
        ScoreboardConfig.ScoreboardData data = this.plugin.getScoreboardConfig().getPostMatchScoreboard();
        boolean isWinner = match.getWinner() != null && match.getWinner().equals(player.getUniqueId());
        String result = isWinner ? "\u00a7a\u00a7lVICTORY" : "\u00a7c\u00a7lDEFEAT";
        long matchStartTime = match.getStartTime();
        long duration = System.currentTimeMillis() - matchStartTime;
        String durationStr = this.formatDuration(duration);
        String winner = "N/A";
        if (match.getWinner() != null) {
            OfflinePlayer winnerPlayer = Bukkit.getOfflinePlayer((UUID)match.getWinner());
            winner = winnerPlayer != null ? winnerPlayer.getName() : "N/A";
        }
        objective.setDisplayName(this.replacePlaceholdersPostMatch(data.getTitle(), player, result, durationStr, winner));
        ArrayList<String> lines = new ArrayList<String>();
        for (String line : data.getLines()) {
            lines.add(this.replacePlaceholdersPostMatch(line, player, result, durationStr, winner));
        }
        this.updateLines(player.getScoreboard(), objective, lines);
    }

    private void updateLines(Scoreboard board, Objective objective, List<String> lines) {
        for (String entry : board.getEntries()) {
            boolean found = false;
            for (int i = 0; i < lines.size(); ++i) {
                String expectedEntry = this.getEntryForIndex(i);
                if (!entry.equals(expectedEntry)) continue;
                found = true;
                break;
            }
            if (found) continue;
            board.resetScores(entry);
        }
        int score = lines.size();
        for (int i = 0; i < lines.size(); ++i) {
            String currentPrefix;
            String text = lines.get(i);
            String entry = this.getEntryForIndex(i);
            String teamName = "SLOT_" + i;
            Team team = board.getTeam(teamName);
            if (team == null) {
                team = board.registerNewTeam(teamName);
            }
            if (!team.hasEntry(entry)) {
                for (Team otherTeam : board.getTeams()) {
                    if (!otherTeam.hasEntry(entry)) continue;
                    otherTeam.removeEntry(entry);
                }
                team.addEntry(entry);
            }
            if (!(currentPrefix = team.getPrefix()).equals(text)) {
                team.setPrefix(text.length() > 256 ? text.substring(0, 256) : text);
            }
            if (objective.getScore(entry).getScore() != score) {
                objective.getScore(entry).setScore(score);
            }
            --score;
        }
    }

    private String getEntryForIndex(int index) {
        return ChatColor.values()[index % 16].toString() + ChatColor.RESET.toString() + ChatColor.WHITE.toString();
    }

    private String replacePlaceholdersFFA(String text, Player player, int kills, int deaths, int bestStreak, int currentStreak, String kdStr) {
        String replaced = text.replace("%player%", player.getName()).replace("{player_name}", player.getName()).replace("%kills%", String.valueOf(kills)).replace("{kills}", String.valueOf(kills)).replace("%deaths%", String.valueOf(deaths)).replace("{deaths}", String.valueOf(deaths)).replace("%best_streak%", String.valueOf(bestStreak)).replace("{best_streak}", String.valueOf(bestStreak)).replace("%streak%", String.valueOf(currentStreak)).replace("{streak}", String.valueOf(currentStreak)).replace("%kd%", kdStr).replace("{kd}", kdStr).replace("%arena%", this.plugin.getFFAManager().getFFAArenaByPlayer(player) != null ? this.plugin.getFFAManager().getFFAArenaByPlayer(player).getDisplayName() : "N/A").replace("%online%", String.valueOf(this.plugin.getFFAManager().getPlayerCount())).replace("{global_online}", String.valueOf(this.plugin.getFFAManager().getPlayerCount())).replace("%ping%", String.valueOf(this.getPlayerPing(player))).replace("{ping}", String.valueOf(this.getPlayerPing(player)));
        replaced = this.applyCommonPlaceholders(replaced, player);
        return this.finalizeText(this.applyPapi(player, replaced));
    }

    private String replacePlaceholdersMatch(String text, Player player, Match match, int opponentPing, String opponentName) {
        long duration = System.currentTimeMillis() - match.getStartTime();
        String durationStr = this.formatDuration(duration);
        UUID uuid = player.getUniqueId();
        UUID oppUuid = match.getOpponent(uuid);
        String playerBed = match.isBedBroken(1) ? "\u00a7c\u2718" : "\u00a7a\u2714";
        String oppBed = match.isBedBroken(2) ? "\u00a7c\u2718" : "\u00a7a\u2714";
        String string = oppBed;
        if (match.isPlayer2(player)) {
            playerBed = match.isBedBroken(2) ? "\u00a7c\u2718" : "\u00a7a\u2714";
            oppBed = match.isBedBroken(1) ? "\u00a7c\u2718" : "\u00a7a\u2714";
        }
        String replaced = text.replace("%opponent%", opponentName).replace("{opponent_name}", opponentName).replace("%duration%", durationStr).replace("{match_time}", durationStr).replace("%ping%", String.valueOf(this.getPlayerPing(player))).replace("{my_ping}", String.valueOf(this.getPlayerPing(player))).replace("%opponent_ping%", String.valueOf(opponentPing)).replace("{opponent_ping}", String.valueOf(opponentPing)).replace("%player%", player.getName()).replace("{player_name}", player.getName()).replace("%player_score%", String.valueOf(match.getPlayerScore(uuid))).replace("%opponent_score%", String.valueOf(match.getOpponentScore(uuid))).replace("%player_hits%", String.valueOf(match.getPlayerHits(uuid))).replace("%opponent_hits%", String.valueOf(match.getOpponentHits(uuid))).replace("%hits%", "\u00a7eHits: \u00a7f" + match.getPlayerHits(uuid) + " \u00a77- \u00a7f" + match.getOpponentHits(uuid)).replace("%score%", "\u00a7bScore: \u00a7f" + match.getPlayerScore(uuid) + " \u00a77- \u00a7f" + match.getOpponentScore(uuid)).replace("%bed%", "\u00a7dYour Bed: " + playerBed + " \u00a77| \u00a7dOpponent: " + oppBed).replace("%round%", String.valueOf(match.getCurrentRound())).replace("%max_rounds%", match.getKit() != null ? String.valueOf(match.getKit().getRounds()) : "1");
        replaced = this.applyCommonPlaceholders(replaced, player);
        return this.finalizeText(this.applyPapi(player, replaced));
    }

    private String replacePlaceholdersQueue(String text, Player player, String kitName, String pingRangeStatus) {
        String replaced = text.replace("%kit%", kitName).replace("{kit_name}", kitName).replace("%type%", "Casual").replace("%ping%", String.valueOf(this.getPlayerPing(player))).replace("{ping}", String.valueOf(this.getPlayerPing(player))).replace("%time%", "00:00").replace("{time}", "00:00").replace("%ping_range%", pingRangeStatus).replace("{ping_range_status}", pingRangeStatus).replace("%player%", player.getName()).replace("{player_name}", player.getName());
        replaced = this.applyCommonPlaceholders(replaced, player);
        return this.finalizeText(this.applyPapi(player, replaced));
    }

    public String replacePlaceholdersLobby(String text, Player player, int wins, int globalOnline, int regionOnline, int matches, int queue, String rank) {
        String rankDisplay = rank;
        if (this.plugin.getRankManager() != null) {
            try {
                RankManager.RankTier tier = this.plugin.getRankManager().getCurrentRank(player);
                if (tier != null) {
                    rankDisplay = tier.getDisplayFormatted();
                }
            } catch (Exception exception) {
                // empty catch block
            }
        }
        text = text.replace("{wins}", String.valueOf(wins));
        text = text.replace("{global_online}", String.valueOf(globalOnline));
        text = text.replace("{max_players}", String.valueOf(Bukkit.getMaxPlayers()));
        text = text.replace("{region_online}", String.valueOf(regionOnline));
        text = text.replace("{matches}", String.valueOf(matches));
        text = text.replace("{queue}", String.valueOf(queue));
        text = text.replace("{rank}", rankDisplay);
        text = text.replace("{player_name}", player.getName());
        text = text.replace("{coins}", String.valueOf(this.plugin.getPlayerDataManager().getCoins(player.getUniqueId())));
        text = text.replace("{kills}", String.valueOf(this.plugin.getPlayerDataManager().getKills(player.getUniqueId())));
        text = text.replace("{deaths}", String.valueOf(this.plugin.getPlayerDataManager().getDeaths(player.getUniqueId())));
        text = text.replace("{ping}", String.valueOf(this.getPlayerPing(player)));
        text = text.replace("%wins%", String.valueOf(wins)).replace("%online%", String.valueOf(globalOnline)).replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers())).replace("%region_online%", String.valueOf(regionOnline)).replace("%matches%", String.valueOf(matches)).replace("%queue%", String.valueOf(queue)).replace("%rank%", rankDisplay).replace("%player%", player.getName()).replace("%kills%", String.valueOf(this.plugin.getPlayerDataManager().getKills(player.getUniqueId()))).replace("%deaths%", String.valueOf(this.plugin.getPlayerDataManager().getDeaths(player.getUniqueId()))).replace("%ping%", String.valueOf(this.getPlayerPing(player)));
        return this.finalizeText(this.applyPapi(player, this.applyCommonPlaceholders(text, player)));
    }

    private String replacePlaceholdersPostMatch(String text, Player player, String result, String duration, String winner) {
        String replaced = text.replace("{result}", result).replace("{duration}", duration).replace("{winner}", winner);
        replaced = replaced.replace("%result%", result).replace("%duration%", duration).replace("%winner%", winner);
        replaced = replaced.replace("%player%", player.getName()).replace("{player}", player.getName());
        return this.finalizeText(this.applyPapi(player, this.applyCommonPlaceholders(replaced, player)));
    }

    private String applyCommonPlaceholders(String text, Player player) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return text.replace("%date%", sdf.format(new Date())).replace("{date}", sdf.format(new Date()));
    }

    private String applyPapi(Player player, String text) {
        try {
            if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
                return PlaceholderAPI.setPlaceholders((Player)player, (String)text);
            }
        } catch (Throwable throwable) {
            // empty catch block
        }
        return text;
    }

    private String finalizeText(String text) {
        return StringUtil.translateHexColors(text);
    }

    public Scoreboard getOrCreateBoard(Player player) {
        Scoreboard board = this.playerScoreboards.computeIfAbsent(player.getUniqueId(), k -> Bukkit.getScoreboardManager().getNewScoreboard());
        player.setScoreboard(board);
        return board;
    }

    public void showPostMatchScoreboard(Player player, Match match) {
        this.postMatchEndTime.put(player.getUniqueId(), System.currentTimeMillis() + 4000L);
        this.updateScoreboard(player);
    }

    private int getPlayerPing(Player player) {
        try {
            int ping = player.getPing();
            if (ping <= 0) {
                try {
                    Object entityPlayer = player.getClass().getMethod("getHandle", new Class[0]).invoke(player, new Object[0]);
                    Object playerConnection = entityPlayer.getClass().getField("playerConnection").get(entityPlayer);
                    Object networkManager = playerConnection.getClass().getField("networkManager").get(playerConnection);
                    Object channel = networkManager.getClass().getField("channel").get(networkManager);
                    Object object = channel.getClass().getMethod("remoteAddress", new Class[0]).invoke(channel, new Object[0]);
                } catch (Exception exception) {
                    // empty catch block
                }
            }
            return Math.max(0, ping);
        } catch (Exception e) {
            return 0;
        }
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000L;
        long minutes = seconds / 60L;
        seconds %= 60L;
        if (minutes > 0L) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }

    private int getRegionOnlineCount(Player player) {
        int count = 0;
        for (Player p : this.plugin.getServer().getOnlinePlayers()) {
            if (!p.getWorld().equals((Object)player.getWorld())) continue;
            ++count;
        }
        return count;
    }

    public void removeScoreboard(Player player) {
        this.playerScoreboards.remove(player.getUniqueId());
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        player.setScoreboard(board);
    }
}

