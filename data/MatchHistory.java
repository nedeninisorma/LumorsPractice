package me.arzolk.practice.data;

import java.util.UUID;
import me.arzolk.practice.kit.Kit;

public class MatchHistory {
    private final UUID player1;
    private final UUID player2;
    private final String kitName;
    private final boolean ranked;
    private final long timestamp;

    public MatchHistory(UUID player1, UUID player2, Kit kit, boolean ranked) {
        this.player1 = player1;
        this.player2 = player2;
        this.kitName = kit.getName();
        this.ranked = ranked;
        this.timestamp = System.currentTimeMillis();
    }

    public UUID getPlayer1() {
        return this.player1;
    }

    public UUID getPlayer2() {
        return this.player2;
    }

    public String getKitName() {
        return this.kitName;
    }

    public boolean isRanked() {
        return this.ranked;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public UUID getOpponent(UUID player) {
        if (this.player1.equals(player)) {
            return this.player2;
        }
        if (this.player2.equals(player)) {
            return this.player1;
        }
        return null;
    }
}

