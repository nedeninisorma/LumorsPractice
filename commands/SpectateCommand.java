package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.ArrayList;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.match.Match;
import org.bukkit.entity.Player;

@CommandAlias(value="spectate|spec|watch")
public class SpectateCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public SpectateCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        List<Match> ongoingMatches = this.getOngoingMatches();
        if (ongoingMatches.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c\u015eu anda devam eden ma\u00e7 yok!");
            return;
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a76Devam Eden Ma\u00e7lar:");
        for (int i = 0; i < Math.min(10, ongoingMatches.size()); ++i) {
            Match match = ongoingMatches.get(i);
            Player p1 = this.plugin.getServer().getPlayer(match.getPlayer1());
            Player p2 = this.plugin.getServer().getPlayer(match.getPlayer2());
            if (p1 == null || p2 == null) continue;
            player.sendMessage("\u00a77" + (i + 1) + ". \u00a7e" + p1.getName() + " \u00a77vs \u00a7e" + p2.getName() + " \u00a77(" + match.getKit().getDisplayName() + ")");
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77/spectate <oyuncu> \u00a77ile ma\u00e7\u0131 izle!");
    }

    @Subcommand(value="leave|quit")
    public void onLeave(Player player) {
        if (!this.plugin.getSpectatorManager().isSpectating(player)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSpectator modunda de\u011filsin!");
            return;
        }
        this.plugin.getSpectatorManager().removeSpectator(player);
    }

    private List<Match> getOngoingMatches() {
        ArrayList<Match> matches = new ArrayList<Match>();
        return matches;
    }
}

