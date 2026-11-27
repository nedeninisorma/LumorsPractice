package me.arzolk.practice.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.MatchHistory;
import me.arzolk.practice.kit.Kit;
import org.bukkit.entity.Player;

public class PlayerMatchHistory {
    private final PracticePlugin plugin;
    private final Map<UUID, MatchHistory> lastMatches;

    public PlayerMatchHistory(PracticePlugin plugin) {
        this.plugin = plugin;
        this.lastMatches = new HashMap<UUID, MatchHistory>();
    }

    public void addMatch(UUID player1, UUID player2, Kit kit, boolean ranked) {
        MatchHistory history = new MatchHistory(player1, player2, kit, ranked);
        this.lastMatches.put(player1, history);
        this.lastMatches.put(player2, history);
    }

    public MatchHistory getLastMatch(Player player) {
        return this.lastMatches.get(player.getUniqueId());
    }

    public boolean hasLastMatch(Player player) {
        return this.lastMatches.containsKey(player.getUniqueId());
    }

    public void clearHistory(Player player) {
        this.lastMatches.remove(player.getUniqueId());
    }
}

