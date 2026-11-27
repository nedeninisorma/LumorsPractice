package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.match.Match;
import org.bukkit.entity.Player;

@CommandAlias(value="leave|leavematch")
public class LeaveCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public LeaveCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        Match match = this.plugin.getMatchManager().getMatch(player);
        if (match != null && match.getState() == Match.MatchState.IN_PROGRESS) {
            UUID opponent = match.getOpponent(player.getUniqueId());
            this.plugin.getMatchManager().endMatch(match, opponent);
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cMaçtan ayrıldın!");
        } else if (this.plugin.getQueueManager().isInQueue(player)) {
            this.plugin.getQueueManager().removeFromQueue(player);
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§aKuyruktan ayrıldın!");
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cBir maçta veya sıradasın değilsin!");
        }
    }
}

