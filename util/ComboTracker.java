package me.arzolk.practice.util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;

public class ComboTracker {
    private final Map<UUID, ComboData> combos = new HashMap<UUID, ComboData>();

    public void hit(Player player, Player target) {
        UUID playerUUID = player.getUniqueId();
        UUID targetUUID = target.getUniqueId();
        ComboData combo = this.combos.computeIfAbsent(playerUUID, k -> new ComboData());
        if (combo.getLastTarget() != null && combo.getLastTarget().equals(targetUUID)) {
            long timeSinceLastHit = System.currentTimeMillis() - combo.getLastHitTime();
            if (timeSinceLastHit < 2000L) {
                combo.incrementCombo();
            } else {
                combo.resetCombo(targetUUID);
            }
        } else {
            combo.resetCombo(targetUUID);
        }
        combo.setLastHitTime(System.currentTimeMillis());
    }

    public int getCombo(Player player) {
        ComboData combo = this.combos.get(player.getUniqueId());
        return combo != null ? combo.getCurrentCombo() : 0;
    }

    public void resetCombo(Player player) {
        this.combos.remove(player.getUniqueId());
    }

    private static class ComboData {
        private UUID lastTarget;
        private int currentCombo;
        private long lastHitTime;

        private ComboData() {
        }

        public void incrementCombo() {
            ++this.currentCombo;
        }

        public void resetCombo(UUID target) {
            this.lastTarget = target;
            this.currentCombo = 1;
        }

        public UUID getLastTarget() {
            return this.lastTarget;
        }

        public int getCurrentCombo() {
            return this.currentCombo;
        }

        public long getLastHitTime() {
            return this.lastHitTime;
        }

        public void setLastHitTime(long lastHitTime) {
            this.lastHitTime = lastHitTime;
        }
    }
}

