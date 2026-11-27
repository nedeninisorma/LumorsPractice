package me.arzolk.practice.party;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.match.Match;

public class PartyEvent {
    private final UUID eventId = UUID.randomUUID();
    private final UUID partyLeader;
    private final EventType type;
    private final List<UUID> participants;
    private final List<UUID> eliminated;
    private final List<UUID> alive;
    private Kit kit;
    private EventState state;
    private UUID winner;
    private int currentRound;
    private UUID currentPlayer1;
    private UUID currentPlayer2;
    private Match currentMatch;
    private List<UUID> team1;
    private List<UUID> team2;

    public PartyEvent(UUID partyLeader, EventType type, List<UUID> participants) {
        this.partyLeader = partyLeader;
        this.type = type;
        this.participants = new ArrayList<UUID>(participants);
        this.eliminated = new ArrayList<UUID>();
        this.alive = new ArrayList<UUID>(participants);
        this.state = EventState.WAITING;
        this.currentRound = 0;
    }

    public UUID getEventId() {
        return this.eventId;
    }

    public UUID getPartyLeader() {
        return this.partyLeader;
    }

    public EventType getType() {
        return this.type;
    }

    public List<UUID> getParticipants() {
        return new ArrayList<UUID>(this.participants);
    }

    public List<UUID> getEliminated() {
        return new ArrayList<UUID>(this.eliminated);
    }

    public List<UUID> getAlive() {
        return new ArrayList<UUID>(this.alive);
    }

    public Kit getKit() {
        return this.kit;
    }

    public void setKit(Kit kit) {
        this.kit = kit;
    }

    public EventState getState() {
        return this.state;
    }

    public void setState(EventState state) {
        this.state = state;
    }

    public UUID getWinner() {
        return this.winner;
    }

    public void setWinner(UUID winner) {
        this.winner = winner;
        this.state = EventState.FINISHED;
    }

    public int getCurrentRound() {
        return this.currentRound;
    }

    public void setCurrentRound(int currentRound) {
        this.currentRound = currentRound;
    }

    public UUID getCurrentPlayer1() {
        return this.currentPlayer1;
    }

    public void setCurrentPlayer1(UUID currentPlayer1) {
        this.currentPlayer1 = currentPlayer1;
    }

    public UUID getCurrentPlayer2() {
        return this.currentPlayer2;
    }

    public void setCurrentPlayer2(UUID currentPlayer2) {
        this.currentPlayer2 = currentPlayer2;
    }

    public Match getCurrentMatch() {
        return this.currentMatch;
    }

    public void setCurrentMatch(Match currentMatch) {
        this.currentMatch = currentMatch;
    }

    public List<UUID> getTeam1() {
        return this.team1 != null ? new ArrayList<UUID>(this.team1) : new ArrayList();
    }

    public void setTeam1(List<UUID> team1) {
        this.team1 = new ArrayList<UUID>(team1);
    }

    public List<UUID> getTeam2() {
        return this.team2 != null ? new ArrayList<UUID>(this.team2) : new ArrayList();
    }

    public void setTeam2(List<UUID> team2) {
        this.team2 = new ArrayList<UUID>(team2);
    }

    public void eliminatePlayer(UUID playerId) {
        if (this.alive.contains(playerId)) {
            this.alive.remove(playerId);
            this.eliminated.add(playerId);
        }
    }

    public boolean isAlive(UUID playerId) {
        return this.alive.contains(playerId);
    }

    public int getParticipantCount() {
        return this.participants.size();
    }

    public int getAliveCount() {
        return this.alive.size();
    }

    public boolean isFinished() {
        return this.state == EventState.FINISHED;
    }

    public void createRandomTeams() {
        ArrayList<UUID> shuffled = new ArrayList<UUID>(this.participants);
        Collections.shuffle(shuffled);
        int half = shuffled.size() / 2;
        this.team1 = new ArrayList<UUID>(shuffled.subList(0, half));
        this.team2 = new ArrayList<UUID>(shuffled.subList(half, shuffled.size()));
    }

    public static enum EventType {
        SPLIT,
        FFA,
        REDOVER;

    }

    public static enum EventState {
        WAITING,
        STARTING,
        IN_PROGRESS,
        FINISHED;

    }
}

