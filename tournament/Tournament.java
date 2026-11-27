package me.arzolk.practice.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.kit.Kit;
import org.bukkit.entity.Player;

public class Tournament {
    private final String id;
    private final String name;
    private final Kit kit;
    private final int maxPlayers;
    private final Map<UUID, TournamentParticipant> participants;
    private final List<UUID> winners;
    private final Map<UUID, UUID> currentMatches;
    private TournamentState state;
    private UUID currentWinner;
    private RewardType rewardType;
    private String rewardValue;
    private long scheduledTime;
    private String description;
    private String creatorName;
    private UUID creatorUUID;

    public Tournament(String id, String name, Kit kit, int maxPlayers) {
        this.id = id;
        this.name = name;
        this.kit = kit;
        this.maxPlayers = maxPlayers;
        this.participants = new ConcurrentHashMap<UUID, TournamentParticipant>();
        this.winners = new ArrayList<UUID>();
        this.currentMatches = new ConcurrentHashMap<UUID, UUID>();
        this.state = TournamentState.WAITING;
        this.rewardType = RewardType.NONE;
        this.rewardValue = "";
        this.scheduledTime = 0L;
        this.description = "";
        this.creatorName = "";
        this.creatorUUID = null;
    }

    public RewardType getRewardType() {
        return this.rewardType;
    }

    public void setRewardType(RewardType rewardType) {
        this.rewardType = rewardType;
    }

    public String getRewardValue() {
        return this.rewardValue;
    }

    public void setRewardValue(String rewardValue) {
        this.rewardValue = rewardValue;
    }

    public long getScheduledTime() {
        return this.scheduledTime;
    }

    public void setScheduledTime(long scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatorName() {
        return this.creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public UUID getCreatorUUID() {
        return this.creatorUUID;
    }

    public void setCreatorUUID(UUID creatorUUID) {
        this.creatorUUID = creatorUUID;
    }

    public String getRewardDisplay() {
        if (this.rewardType == RewardType.NONE || this.rewardValue == null || this.rewardValue.isEmpty()) {
            return "Belirtilmemi\u015f";
        }
        String suffix = "";
        if (this.rewardType == RewardType.REAL_MONEY) {
            suffix = " TL";
        }
        if (this.rewardType == RewardType.GAME_MONEY) {
            suffix = " Coin";
        }
        return this.rewardValue + suffix;
    }

    public boolean isScheduled() {
        return this.scheduledTime > System.currentTimeMillis();
    }

    public long getTimeUntilStart() {
        if (this.scheduledTime <= System.currentTimeMillis()) {
            return 0L;
        }
        return this.scheduledTime - System.currentTimeMillis();
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public Kit getKit() {
        return this.kit;
    }

    public int getMaxPlayers() {
        return this.maxPlayers;
    }

    public TournamentState getState() {
        return this.state;
    }

    public void setState(TournamentState state) {
        this.state = state;
    }

    public Map<UUID, TournamentParticipant> getParticipants() {
        return this.participants;
    }

    public int getParticipantCount() {
        return this.participants.size();
    }

    public boolean isFull() {
        return this.participants.size() >= this.maxPlayers;
    }

    public boolean addParticipant(Player player) {
        if (this.participants.size() < this.maxPlayers && !this.participants.containsKey(player.getUniqueId())) {
            this.participants.put(player.getUniqueId(), new TournamentParticipant(player.getUniqueId(), player.getName()));
            return true;
        }
        return false;
    }

    public void removeParticipant(UUID uuid) {
        this.participants.remove(uuid);
    }

    public List<UUID> getWinners() {
        return this.winners;
    }

    public Map<UUID, UUID> getMatches() {
        return this.currentMatches;
    }

    public UUID getCurrentWinner() {
        return this.currentWinner;
    }

    public void setCurrentWinner(UUID currentWinner) {
        this.currentWinner = currentWinner;
    }

    public static enum TournamentState {
        WAITING,
        IN_PROGRESS,
        FINISHED,
        CANCELLED;

    }

    public static enum RewardType {
        NONE,
        VIP,
        REAL_MONEY,
        GAME_MONEY;

    }

    public static class TournamentParticipant {
        private final UUID uuid;
        private final String name;
        private int wins;
        private int losses;

        public TournamentParticipant(UUID uuid, String name) {
            this.uuid = uuid;
            this.name = name;
            this.wins = 0;
            this.losses = 0;
        }

        public UUID getUuid() {
            return this.uuid;
        }

        public String getName() {
            return this.name;
        }

        public int getWins() {
            return this.wins;
        }

        public void addWin() {
            ++this.wins;
        }

        public int getLosses() {
            return this.losses;
        }

        public void addLoss() {
            ++this.losses;
        }
    }
}

