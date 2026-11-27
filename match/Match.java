package me.arzolk.practice.match;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.arzolk.practice.arena.Arena;
import me.arzolk.practice.arena.ArenaMatchSession;
import me.arzolk.practice.arena.CachedBlockChange;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class Match {
    private final UUID matchId = UUID.randomUUID();
    private final UUID player1;
    private final UUID player2;
    private final Kit kit;
    private final boolean ranked;
    private final long startTime;
    private Location player1Spawn;
    private Location player2Spawn;
    private MatchState state;
    private UUID winner;
    private UUID loser;
    private Arena arena;
    private Set<CachedBlockChange> blockChanges;
    private final Map<UUID, Integer> scores = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> hits = new HashMap<UUID, Integer>();
    private int currentRound = 1;
    private final Map<UUID, Integer> roundWins = new HashMap<UUID, Integer>();
    private ArenaMatchSession gameSession;
    private boolean bedBroken1 = false;
    private boolean bedBroken2 = false;
    private long lastDeathTime = -1L;
    private boolean drawHandled = false;

    public Match(UUID player1, UUID player2, Kit kit, boolean ranked) {
        this.player1 = player1;
        this.player2 = player2;
        this.kit = kit;
        this.ranked = ranked;
        this.startTime = System.currentTimeMillis();
        this.state = MatchState.STARTING;
        this.blockChanges = new HashSet<CachedBlockChange>();
        this.scores.put(player1, 0);
        this.scores.put(player2, 0);
        this.hits.put(player1, 0);
        this.hits.put(player2, 0);
        this.roundWins.put(player1, 0);
        this.roundWins.put(player2, 0);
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

    public Kit getKit() {
        return this.kit;
    }

    public boolean isRanked() {
        return this.ranked;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public Location getPlayer1Spawn() {
        return this.player1Spawn;
    }

    public void setPlayer1Spawn(Location player1Spawn) {
        this.player1Spawn = player1Spawn;
    }

    public Location getPlayer2Spawn() {
        return this.player2Spawn;
    }

    public void setPlayer2Spawn(Location player2Spawn) {
        this.player2Spawn = player2Spawn;
    }

    public MatchState getState() {
        return this.state;
    }

    public void setState(MatchState state) {
        this.state = state;
    }

    public UUID getWinner() {
        return this.winner;
    }

    public void setWinner(UUID winner) {
        this.winner = winner;
        this.loser = winner.equals(this.player1) ? this.player2 : this.player1;
        this.state = MatchState.FINISHED;
    }

    public UUID getLoser() {
        return this.loser;
    }

    public boolean containsPlayer(UUID uuid) {
        return this.player1.equals(uuid) || this.player2.equals(uuid);
    }

    public UUID getOpponent(UUID uuid) {
        if (this.player1.equals(uuid)) {
            return this.player2;
        }
        if (this.player2.equals(uuid)) {
            return this.player1;
        }
        return null;
    }

    public boolean isPlayer1(Player player) {
        return this.player1.equals(player.getUniqueId());
    }

    public boolean isPlayer2(Player player) {
        return this.player2.equals(player.getUniqueId());
    }

    public boolean isBedBroken(int playerNum) {
        return playerNum == 1 ? this.bedBroken1 : this.bedBroken2;
    }

    public void setBedBroken(int playerNum, boolean broken) {
        if (playerNum == 1) {
            this.bedBroken1 = broken;
        } else {
            this.bedBroken2 = broken;
        }
    }

    public Arena getArena() {
        return this.arena;
    }

    public void setArena(Arena arena) {
        this.arena = arena;
    }

    public Set<CachedBlockChange> getBlockChanges() {
        return this.blockChanges;
    }

    public void addBlockChange(CachedBlockChange change) {
        this.blockChanges.add(change);
    }

    public void clearBlockChanges() {
        this.blockChanges.clear();
    }

    public boolean hasEnded() {
        return this.state == MatchState.FINISHED;
    }

    public int getPlayerScore(UUID uuid) {
        return this.scores.getOrDefault(uuid, 0);
    }

    public int getOpponentScore(UUID uuid) {
        UUID opponent = this.getOpponent(uuid);
        return opponent != null ? this.scores.getOrDefault(opponent, 0) : 0;
    }

    public void addScore(UUID uuid) {
        this.scores.put(uuid, this.getPlayerScore(uuid) + 1);
    }

    public int getPlayerHits(UUID uuid) {
        return this.hits.getOrDefault(uuid, 0);
    }

    public int getOpponentHits(UUID uuid) {
        UUID opponent = this.getOpponent(uuid);
        return opponent != null ? this.hits.getOrDefault(opponent, 0) : 0;
    }

    public void addHit(UUID uuid) {
        this.hits.put(uuid, this.getPlayerHits(uuid) + 1);
    }

    public int getCurrentRound() {
        return this.currentRound;
    }

    public void nextRound() {
        ++this.currentRound;
    }

    public void addRoundWin(UUID uuid) {
        this.roundWins.put(uuid, this.roundWins.getOrDefault(uuid, 0) + 1);
    }

    public int getRoundWins(UUID uuid) {
        return this.roundWins.getOrDefault(uuid, 0);
    }

    public ArenaMatchSession getGameSession() {
        return this.gameSession;
    }

    public void setGameSession(ArenaMatchSession session) {
        this.gameSession = session;
    }

    public long getLastDeathTime() {
        return this.lastDeathTime;
    }

    public void setLastDeathTime(long lastDeathTime) {
        this.lastDeathTime = lastDeathTime;
    }

    public boolean isDrawHandled() {
        return this.drawHandled;
    }

    public void setDrawHandled(boolean drawHandled) {
        this.drawHandled = drawHandled;
    }

    public static enum MatchState {
        STARTING,
        IN_PROGRESS,
        FINISHED;

    }
}

