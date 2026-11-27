package me.arzolk.practice.match;

import java.util.UUID;

public class MatchStatistics {
    private final UUID player;
    private int hits;
    private int criticalHits;
    private double damageDealt;
    private double damageTaken;
    private int combos;
    private int maxCombo;
    private int blocksPlaced;
    private int blocksBroken;
    private long matchStartTime;

    public MatchStatistics(UUID player) {
        this.player = player;
        this.matchStartTime = System.currentTimeMillis();
    }

    public void addHit() {
        ++this.hits;
    }

    public void addCriticalHit() {
        ++this.criticalHits;
    }

    public void addDamageDealt(double damage) {
        this.damageDealt += damage;
    }

    public void addDamageTaken(double damage) {
        this.damageTaken += damage;
    }

    public void addCombo() {
        ++this.combos;
    }

    public void setMaxCombo(int combo) {
        if (combo > this.maxCombo) {
            this.maxCombo = combo;
        }
    }

    public void addBlockPlaced() {
        ++this.blocksPlaced;
    }

    public void addBlockBroken() {
        ++this.blocksBroken;
    }

    public UUID getPlayer() {
        return this.player;
    }

    public int getHits() {
        return this.hits;
    }

    public int getCriticalHits() {
        return this.criticalHits;
    }

    public double getDamageDealt() {
        return this.damageDealt;
    }

    public double getDamageTaken() {
        return this.damageTaken;
    }

    public int getCombos() {
        return this.combos;
    }

    public int getMaxCombo() {
        return this.maxCombo;
    }

    public int getBlocksPlaced() {
        return this.blocksPlaced;
    }

    public int getBlocksBroken() {
        return this.blocksBroken;
    }

    public long getMatchDuration() {
        return System.currentTimeMillis() - this.matchStartTime;
    }
}

