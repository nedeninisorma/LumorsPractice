package me.arzolk.practice.duel;

import java.util.UUID;
import me.arzolk.practice.kit.Kit;

public class DuelRequest {
    private final UUID requester;
    private final UUID target;
    private final Kit kit;
    private final boolean ranked;
    private final long timestamp;

    public DuelRequest(UUID requester, UUID target, Kit kit, boolean ranked) {
        this.requester = requester;
        this.target = target;
        this.kit = kit;
        this.ranked = ranked;
        this.timestamp = System.currentTimeMillis();
    }

    public UUID getRequester() {
        return this.requester;
    }

    public UUID getTarget() {
        return this.target;
    }

    public Kit getKit() {
        return this.kit;
    }

    public boolean isRanked() {
        return this.ranked;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - this.timestamp > 60000L;
    }
}

