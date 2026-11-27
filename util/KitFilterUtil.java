package me.arzolk.practice.util;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;

public class KitFilterUtil {
    private static final List<String> CASUAL_KITS = Arrays.asList("mace", "sword", "crystal", "diamondsmp", "fireballfight", "uhc", "axe", "bridge", "bedfight", "creeper", "netheritepotion", "smp", "fireballmace", "shieldlessuhc", "pearlfight", "sumo", "cart", "skywars", "diamondpotion");
    private static final List<String> DUO_KITS = Arrays.asList("mace", "sword", "crystal", "diamondsmp");
    private static final List<String> COMPETITIVE_KITS = Arrays.asList("mace", "sword", "crystal", "diamondsmp", "fireballfight", "uhc", "axe", "bridge", "bedfight", "netheritepotion", "smp", "shieldlessuhc", "cart", "skywars", "diamondpotion");

    public static List<Kit> getCasualKits(PracticePlugin plugin) {
        return plugin.getKitManager().getKits().stream().filter(kit -> CASUAL_KITS.contains(kit.getName().toLowerCase())).collect(Collectors.toList());
    }

    public static List<Kit> getDuoKits(PracticePlugin plugin) {
        return plugin.getKitManager().getKits().stream().filter(kit -> DUO_KITS.contains(kit.getName().toLowerCase())).collect(Collectors.toList());
    }

    public static List<Kit> getCompetitiveKits(PracticePlugin plugin) {
        return plugin.getKitManager().getKits().stream().filter(kit -> COMPETITIVE_KITS.contains(kit.getName().toLowerCase())).collect(Collectors.toList());
    }

    public static int getPlayingCount(PracticePlugin plugin, String kitName) {
        int queueCount = plugin.getQueueManager().getQueueSize(kitName, false) + plugin.getQueueManager().getQueueSize(kitName, true);
        int matchCount = plugin.getMatchManager().getPlayersInKitMatches(kitName);
        return queueCount + matchCount;
    }

    public static boolean isCasualKit(String kitName) {
        return CASUAL_KITS.contains(kitName.toLowerCase());
    }

    public static boolean isDuoKit(String kitName) {
        return DUO_KITS.contains(kitName.toLowerCase());
    }

    public static boolean isCompetitiveKit(String kitName) {
        return COMPETITIVE_KITS.contains(kitName.toLowerCase());
    }
}

