package me.arzolk.practice.nametag;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.rank.RankManager;
import me.arzolk.practice.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class NametagManager {
    private final PracticePlugin plugin;

    public NametagManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.startUpdateTask();
    }

    private void startUpdateTask() {
        this.plugin.getServer().getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.updateNametag(player);
            }
        }, 0L, 20L);
    }

    public void updateNametag(Player player) {
        if (this.plugin.getRankManager() == null) {
            return;
        }
        String rankDisplay = "";
        try {
            RankManager.RankTier tier = this.plugin.getRankManager().getCurrentRank(player);
            if (tier != null) {
                rankDisplay = tier.getDisplayFormatted();
            }
        } catch (Exception tier) {
            // empty catch block
        }
        double health = Math.ceil(player.getHealth());
        int kills = this.plugin.getPlayerDataManager().getKills(player.getUniqueId());
        Object prefix = rankDisplay.isEmpty() ? "" : rankDisplay + " ";
        String suffix = "";
        String healthColor = "&#FF0000";
        String swordColor = "&#00A2FF";
        suffix = StringUtil.translateHexColors(healthColor + "\u2764\ufe0e&f" + (int)health + " &7| " + swordColor + "\ud83d\udde1&f" + kills);
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            String teamName;
            Team team;
            Scoreboard scoreboard = viewer.getScoreboard();
            if (scoreboard == null) {
                scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
                viewer.setScoreboard(scoreboard);
            }
            if ((team = scoreboard.getTeam(teamName = "nt_" + player.getName().substring(0, Math.min(10, player.getName().length())))) == null) {
                team = scoreboard.registerNewTeam(teamName);
            }
            if (!team.hasEntry(player.getName())) {
                team.addEntry(player.getName());
            }
            team.setPrefix((String)prefix);
            team.setSuffix(" " + suffix);
        }
    }

    public void removeNametag(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            String teamName;
            Team team;
            Scoreboard scoreboard = viewer.getScoreboard();
            if (scoreboard == null || (team = scoreboard.getTeam(teamName = "nt_" + player.getName().substring(0, Math.min(10, player.getName().length())))) == null) continue;
            team.removeEntry(player.getName());
            if (!team.getEntries().isEmpty()) continue;
            team.unregister();
        }
    }
}

