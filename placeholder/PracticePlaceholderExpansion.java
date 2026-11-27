package me.arzolk.practice.placeholder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.match.Match;
import me.arzolk.practice.rank.RankManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PracticePlaceholderExpansion
extends PlaceholderExpansion {
    private final PracticePlugin plugin;
    private final Map<String, List<PlayerDataManager.TopPlayer>> leaderboardCache;
    private final Map<String, Long> lastCacheUpdate;
    private static final long CACHE_DURATION = 30000L;

    public PracticePlaceholderExpansion(PracticePlugin plugin) {
        this.plugin = plugin;
        this.leaderboardCache = new HashMap<String, List<PlayerDataManager.TopPlayer>>();
        this.lastCacheUpdate = new HashMap<String, Long>();
    }

    public String getIdentifier() {
        return "practice";
    }

    public String getAuthor() {
        return "ArzoLK";
    }

    public String getVersion() {
        return this.plugin.getDescription().getVersion();
    }

    public boolean persist() {
        return true;
    }

    public String onPlaceholderRequest(Player player, String identifier) {
        if (player == null || PracticePlugin.disabling) {
            return "";
        }
        if (identifier.startsWith("top_")) {
            return this.handleTopLeaderboard(identifier);
        }
        if (identifier.startsWith("lb_")) {
            return this.handleLeaderboard(identifier);
        }
        UUID uuid = player.getUniqueId();
        PlayerDataManager pdm = this.plugin.getPlayerDataManager();
        switch (identifier) {
            case "player_wins": {
                return String.valueOf(pdm.getWins(uuid) + pdm.getUnrankedWins(uuid));
            }
            case "player_ranked_wins": {
                return String.valueOf(pdm.getWins(uuid));
            }
            case "player_unranked_wins": {
                return String.valueOf(pdm.getUnrankedWins(uuid));
            }
            case "player_losses": {
                return String.valueOf(pdm.getLosses(uuid) + pdm.getUnrankedLosses(uuid));
            }
            case "player_ranked_losses": {
                return String.valueOf(pdm.getLosses(uuid));
            }
            case "player_unranked_losses": {
                return String.valueOf(pdm.getUnrankedLosses(uuid));
            }
            case "player_kills": {
                return String.valueOf(pdm.getKills(uuid));
            }
            case "player_deaths": {
                return String.valueOf(pdm.getDeaths(uuid));
            }
            case "player_coins": {
                return String.valueOf(pdm.getCoins(uuid));
            }
            case "player_win_streak": {
                return String.valueOf(pdm.getWinStreak(uuid));
            }
            case "player_best_win_streak": {
                return String.valueOf(pdm.getBestWinStreak(uuid));
            }
            case "player_best_kill_streak": {
                return String.valueOf(pdm.getBestKillStreak(uuid));
            }
            case "player_rank": {
                return pdm.getRank(uuid);
            }
            case "player_balance": {
                return String.valueOf(pdm.getCoins(uuid));
            }
            case "player_ping": {
                return String.valueOf(player.getPing());
            }
            case "match_my_ping": {
                return String.valueOf(player.getPing());
            }
            case "server_online_global": {
                return String.valueOf(Bukkit.getOnlinePlayers().size());
            }
            case "server_matches_total": {
                return String.valueOf(this.plugin.getMatchManager().getActiveMatchCount());
            }
            case "server_party_count": {
                return String.valueOf(this.plugin.getPartyManager().getPartyCount());
            }
            case "server_queue_solo": {
                return String.valueOf(this.plugin.getQueueManager().getTotalQueueCount());
            }
            case "server_queue_duo": {
                return String.valueOf(this.plugin.getDuoQueueManager().getTotalQueueSize());
            }
            case "server_party_members_total": {
                return String.valueOf(this.plugin.getPartyManager().getTotalPartyMembers());
            }
            case "server_playing_solo": {
                return String.valueOf(this.plugin.getMatchManager().getActiveMatchCount() * 2);
            }
        }
        if (identifier.equals("player_kdr")) {
            int kills = pdm.getKills(uuid);
            int deaths = pdm.getDeaths(uuid);
            return deaths == 0 ? (kills > 0 ? String.valueOf(kills) : "0.00") : String.format("%.2f", (double)kills / (double)deaths);
        }
        if (identifier.startsWith("player_wins_rank")) {
            int rank = pdm.getPlayerRank(uuid, "wins");
            return identifier.contains("formatted") ? "#" + rank : String.valueOf(rank);
        }
        if (identifier.startsWith("player_kills_rank")) {
            int rank = pdm.getPlayerRank(uuid, "kills");
            return identifier.contains("formatted") ? "#" + rank : String.valueOf(rank);
        }
        if (identifier.startsWith("player_deaths_rank")) {
            int rank = pdm.getPlayerRank(uuid, "deaths");
            return identifier.contains("formatted") ? "#" + rank : String.valueOf(rank);
        }
        if (identifier.equals("player_rank_display")) {
            if (this.plugin.getRankManager() != null) {
                try {
                    RankManager.RankTier tier = this.plugin.getRankManager().getCurrentRank(player);
                    if (tier != null) {
                        return tier.getDisplayFormatted();
                    }
                } catch (Exception tier) {
                    // empty catch block
                }
            }
            return "";
        }
        Match match = this.plugin.getMatchManager().getMatch(player);
        if (match != null) {
            switch (identifier) {
                case "match_state": {
                    return match.getState().toString();
                }
                case "match_kit_name": {
                    return match.getKit().getName();
                }
                case "match_kit_display": {
                    return match.getKit().getDisplayName();
                }
                case "match_ranked": {
                    return String.valueOf(match.isRanked());
                }
                case "match_duration_seconds": {
                    return String.valueOf((System.currentTimeMillis() - match.getStartTime()) / 1000L);
                }
            }
            if (identifier.equals("match_opponent_name")) {
                Player opp = Bukkit.getPlayer((UUID)match.getOpponent(uuid));
                return opp != null ? opp.getName() : "";
            }
        }
        return null;
    }

    private String handleTopLeaderboard(String identifier) {
        String[] parts = identifier.split("_");
        if (parts.length < 3) {
            return "";
        }
        try {
            String stat = parts[1];
            int position = Integer.parseInt(parts[2]);
            PlayerDataManager.TopPlayer entry = this.getLeaderboardEntry(stat, position);
            if (entry == null) {
                return "N/A";
            }
            if (parts.length >= 4) {
                if (parts[3].equals("name")) {
                    return entry.getName();
                }
                if (parts[3].equals("value")) {
                    return String.valueOf(entry.getWins());
                }
            }
            return position + ". " + entry.getName() + " - " + entry.getWins();
        } catch (Exception e) {
            return "";
        }
    }

    private String handleLeaderboard(String identifier) {
        String[] parts = identifier.split("_");
        if (parts.length < 4) {
            return "";
        }
        try {
            String stat = parts[1];
            int position = Integer.parseInt(parts[3]);
            PlayerDataManager.TopPlayer entry = this.getLeaderboardEntry(stat, position);
            if (entry == null) {
                return "N/A";
            }
            if (parts.length >= 5) {
                if (parts[4].equals("name")) {
                    return entry.getName();
                }
                if (parts[4].equals("value") || parts[4].equals(stat)) {
                    return String.valueOf(entry.getWins());
                }
            }
            return entry.getName() + " (" + entry.getWins() + ")";
        } catch (Exception e) {
            return "";
        }
    }

    private PlayerDataManager.TopPlayer getLeaderboardEntry(String stat, int position) {
        List<PlayerDataManager.TopPlayer> entries;
        long now = System.currentTimeMillis();
        if (now - this.lastCacheUpdate.getOrDefault(stat, 0L) > 30000L) {
            this.leaderboardCache.put(stat, this.plugin.getPlayerDataManager().getTopPlayers(stat, 10));
            this.lastCacheUpdate.put(stat, now);
        }
        if ((entries = this.leaderboardCache.get(stat)) == null || position < 1 || position > entries.size()) {
            return null;
        }
        return entries.get(position - 1);
    }
}

