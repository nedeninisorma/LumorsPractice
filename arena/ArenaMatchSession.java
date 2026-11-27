package me.arzolk.practice.arena;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.match.Match;
import org.bukkit.Location;

public class ArenaMatchSession {
    private final UUID matchId;
    private final UUID player1;
    private final UUID player2;
    private final ArenaGameMode gameMode;
    private final Map<UUID, Integer> playerScores;
    private final Map<UUID, Integer> roundWins;
    private int currentRound;
    private final Map<UUID, Location> playerBeds;
    private final Set<UUID> bedsBroken;
    private final Map<UUID, Integer> hitCounts;
    private final Set<Location> placedBlocks;

    public ArenaMatchSession(UUID matchId, UUID player1, UUID player2, ArenaGameMode gameMode) {
        this.matchId = matchId;
        this.player1 = player1;
        this.player2 = player2;
        this.gameMode = gameMode;
        this.playerScores = new HashMap<UUID, Integer>();
        this.roundWins = new HashMap<UUID, Integer>();
        this.playerBeds = new HashMap<UUID, Location>();
        this.bedsBroken = new HashSet<UUID>();
        this.hitCounts = new HashMap<UUID, Integer>();
        this.placedBlocks = new HashSet<Location>();
        this.currentRound = 1;
        this.playerScores.put(player1, 0);
        this.playerScores.put(player2, 0);
        this.roundWins.put(player1, 0);
        this.roundWins.put(player2, 0);
        this.hitCounts.put(player1, 0);
        this.hitCounts.put(player2, 0);
    }

    public ArenaMatchSession(Match match, ArenaGameMode gameMode) {
        this(match.getMatchId(), match.getPlayer1(), match.getPlayer2(), gameMode);
    }

    public void addScore(UUID player, int amount) {
        this.playerScores.put(player, this.playerScores.getOrDefault(player, 0) + amount);
    }

    public int getScore(UUID player) {
        return this.playerScores.getOrDefault(player, 0);
    }

    public void addRoundWin(UUID player) {
        this.roundWins.put(player, this.roundWins.getOrDefault(player, 0) + 1);
    }

    public int getRoundWins(UUID player) {
        return this.roundWins.getOrDefault(player, 0);
    }

    public void nextRound() {
        ++this.currentRound;
    }

    public int getCurrentRound() {
        return this.currentRound;
    }

    public void setBedLocation(UUID player, Location location) {
        this.playerBeds.put(player, location);
    }

    public Location getBedLocation(UUID player) {
        return this.playerBeds.get(player);
    }

    public void breakBed(UUID player) {
        this.bedsBroken.add(player);
    }

    public boolean isBedBroken(UUID player) {
        return this.bedsBroken.contains(player);
    }

    public boolean canRespawn(UUID player) {
        if (this.gameMode.isBedFight() || this.gameMode.isFireballFight()) {
            return !this.isBedBroken(player);
        }
        return false;
    }

    public void addHit(UUID attacker) {
        this.hitCounts.put(attacker, this.hitCounts.getOrDefault(attacker, 0) + 1);
    }

    public int getHitCount(UUID player) {
        return this.hitCounts.getOrDefault(player, 0);
    }

    public boolean hasReachedHitLimit(UUID player) {
        return this.gameMode.isBoxing() && this.getHitCount(player) >= 100;
    }

    public void addPlacedBlock(Location location) {
        this.placedBlocks.add(location);
    }

    public boolean isPlacedBlock(Location location) {
        return this.placedBlocks.contains(location);
    }

    public void removePlacedBlock(Location location) {
        this.placedBlocks.remove(location);
    }

    public Set<Location> getPlacedBlocks() {
        return new HashSet<Location>(this.placedBlocks);
    }

    public void clearPlacedBlocks() {
        this.placedBlocks.clear();
    }

    public UUID checkWinner() {
        if (this.gameMode.isTheBridge()) {
            if (this.getScore(this.player1) >= 5) {
                return this.player1;
            }
            if (this.getScore(this.player2) >= 5) {
                return this.player2;
            }
        }
        if (this.gameMode.isPearlFight()) {
            if (this.getScore(this.player1) >= 5) {
                return this.player1;
            }
            if (this.getScore(this.player2) >= 5) {
                return this.player2;
            }
        }
        if (this.gameMode.isBoxing()) {
            if (this.getHitCount(this.player1) >= 100) {
                return this.player1;
            }
            if (this.getHitCount(this.player2) >= 100) {
                return this.player2;
            }
        }
        return null;
    }

    public UUID getOpponent(UUID player) {
        return player.equals(this.player1) ? this.player2 : this.player1;
    }

    public UUID getMatchId() {
        return this.matchId;
    }

    public UUID getPlayer1() {
        return this.player1;
    }

    public UUID getPlayer2() {
        return this.player2;
    }

    public ArenaGameMode getGameMode() {
        return this.gameMode;
    }
}

