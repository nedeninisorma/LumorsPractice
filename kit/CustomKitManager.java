package me.arzolk.practice.kit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.CustomKit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class CustomKitManager {
    private final PracticePlugin plugin;
    private final Map<UUID, List<CustomKit>> playerCustomKits;

    public CustomKitManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.playerCustomKits = new ConcurrentHashMap<UUID, List<CustomKit>>();
    }

    public List<CustomKit> getPlayerKits(UUID playerUUID) {
        return this.playerCustomKits.getOrDefault(playerUUID, new ArrayList());
    }

    public CustomKit createCustomKit(Player player, String customName, String displayName, Material icon) {
        UUID playerUUID = player.getUniqueId();
        for (CustomKit kit : this.getPlayerKits(playerUUID)) {
            if (!kit.getCustomName().equalsIgnoreCase(customName)) continue;
            return null;
        }
        CustomKit kit = new CustomKit(playerUUID, customName, displayName, icon);
        this.playerCustomKits.computeIfAbsent(playerUUID, k -> new ArrayList()).add(kit);
        this.plugin.getKitManager().registerKit(kit);
        return kit;
    }

    public boolean deleteCustomKit(UUID playerUUID, String customName) {
        List<CustomKit> kits = this.playerCustomKits.get(playerUUID);
        if (kits == null) {
            return false;
        }
        CustomKit toRemove = null;
        for (CustomKit kit : kits) {
            if (!kit.getCustomName().equalsIgnoreCase(customName)) continue;
            toRemove = kit;
            break;
        }
        if (toRemove != null) {
            kits.remove(toRemove);
            this.plugin.getKitManager().unregisterKit(toRemove.getName());
            return true;
        }
        return false;
    }

    public CustomKit getCustomKit(UUID playerUUID, String customName) {
        for (CustomKit kit : this.getPlayerKits(playerUUID)) {
            if (!kit.getCustomName().equalsIgnoreCase(customName)) continue;
            return kit;
        }
        return null;
    }
}

