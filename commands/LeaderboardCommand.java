package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.LeaderboardGUI;
import org.bukkit.entity.Player;

@CommandAlias(value="s\u0131ralama|leaderboard|liderlik")
public class LeaderboardCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public LeaderboardCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        new LeaderboardGUI(this.plugin).open(player);
    }
}

