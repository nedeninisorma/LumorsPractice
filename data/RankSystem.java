package me.arzolk.practice.data;

import me.arzolk.practice.PracticePlugin;
import org.bukkit.ChatColor;

import java.util.UUID;

public class RankSystem {

    private final PracticePlugin plugin;

    public RankSystem(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public Rank getRank(UUID uuid) {
        int elo = plugin.getPlayerDataManager().getWins(uuid);
        return Rank.getRankByElo(elo);
    }

    public String getRankDisplay(UUID uuid) {
        return getRank(uuid).getDisplay();
    }

    public enum Rank {
        UNRANKED(0, "§7Unranked", "§7", 0),
        BRONZE_I(1000, "§cBronze I", "§c", 1),
        BRONZE_II(1100, "§cBronze II", "§c", 2),
        BRONZE_III(1200, "§cBronze III", "§c", 3),
        SILVER_I(1300, "§7Silver I", "§7", 4),
        SILVER_II(1400, "§7Silver II", "§7", 5),
        SILVER_III(1500, "§7Silver III", "§7", 6),
        GOLD_I(1600, "§6Gold I", "§6", 7),
        GOLD_II(1700, "§6Gold II", "§6", 8),
        GOLD_III(1800, "§6Gold III", "§6", 9),
        PLATINUM_I(1900, "§bPlatinum I", "§b", 10),
        PLATINUM_II(2000, "§bPlatinum II", "§b", 11),
        PLATINUM_III(2100, "§bPlatinum III", "§b", 12),
        DIAMOND_I(2200, "§9Diamond I", "§9", 13),
        DIAMOND_II(2300, "§9Diamond II", "§9", 14),
        DIAMOND_III(2400, "§9Diamond III", "§9", 15),
        MASTER(2500, "§5Master", "§5", 16),
        GRANDMASTER(2700, "§dGrandmaster", "§d", 17),
        CHALLENGER(3000, "§e§lChallenger", "§e§l", 18);

        private final int minElo;
        private final String display;
        private final String color;
        private final int level;

        Rank(int minElo, String display, String color, int level) {
            this.minElo = minElo;
            this.display = display;
            this.color = color;
            this.level = level;
        }

        public static Rank getRankByElo(int elo) {
            Rank current = UNRANKED;
            for (Rank rank : values()) {
                if (elo >= rank.minElo && rank.level > current.level) {
                    current = rank;
                }
            }
            return current;
        }

        public int getMinElo() {
            return minElo;
        }

        public String getDisplay() {
            return display;
        }

        public String getColor() {
            return color;
        }

        public int getLevel() {
            return level;
        }
    }
}

