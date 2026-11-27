package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.rank.RankManager;
import org.bukkit.entity.Player;

@CommandAlias(value="rankup|rank")
public class RankCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public RankCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onRankup(Player player) {
        RankManager rankManager = this.plugin.getRankManager();
        RankManager.RankTier current = rankManager.getCurrentRank(player);
        RankManager.RankTier next = rankManager.getNextRank(player);
        if (next == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aEn y\u00fcksek r\u00fctbedesin!");
            return;
        }
        double hours = rankManager.getPlayHours(player);
        int coins = this.plugin.getPlayerDataManager().getCoins(player.getUniqueId());
        player.sendMessage("\u00a78\u00a7m---------------------------");
        player.sendMessage("\u00a77Mevcut R\u00fctbe: \u00a7e" + current.getDisplayFormatted());
        player.sendMessage("\u00a77Sonraki R\u00fctbe: \u00a7a" + next.getDisplayFormatted());
        player.sendMessage("\u00a77Gereken S\u00fcre: \u00a7c" + next.getHours() + "s \u00a78| \u00a77Sen: \u00a7f" + String.format("%.1f", hours) + "s");
        player.sendMessage("\u00a77Gereken Para: \u00a7c" + next.getCost() + " \u00a78| \u00a77Sen: \u00a7f" + coins);
        if (!rankManager.canRankUp(player)) {
            player.sendMessage("\u00a7cR\u00fctbe atlamak i\u00e7in yeterli s\u00fcren ya da paran yok!");
            player.sendMessage("\u00a78\u00a7m---------------------------");
            return;
        }
        if (rankManager.rankUp(player)) {
            player.sendMessage("\u00a7aR\u00fctbe atlad\u0131n: \u00a7e" + next.getDisplayFormatted());
            this.plugin.updatePlayerDisplay(player);
        } else {
            player.sendMessage("\u00a7cR\u00fctbe atlanamad\u0131!");
        }
        player.sendMessage("\u00a78\u00a7m---------------------------");
    }
}

