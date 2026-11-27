package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.FFAArena;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.data.MatchHistory;
import me.arzolk.practice.gui.MainMenuGUI;
import me.arzolk.practice.gui.SettingsGUI;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

@CommandAlias(value="practice|pvp|duel")
public class PracticeCommand
extends BaseCommand {
    private final PracticePlugin plugin;
    private final MainMenuGUI mainMenuGUI;

    public PracticeCommand(PracticePlugin plugin) {
        this.plugin = plugin;
        this.mainMenuGUI = new MainMenuGUI(plugin);
    }

    @Subcommand(value="menu")
    public void onMenu(Player player) {
        this.mainMenuGUI.open(player);
    }

    @Subcommand(value="leave|quit")
    public void onLeave(Player player) {
        if (this.plugin.getQueueManager().isInQueue(player)) {
            this.plugin.getQueueManager().removeFromQueue(player);
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKuyruktan ayr\u0131ld\u0131n!");
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cHerhangi bir kuyrukta de\u011filsin!");
        }
    }

    @Subcommand(value="stats|statistics")
    public void onStats(Player player) {
        int wins = this.plugin.getPlayerDataManager().getWins(player.getUniqueId());
        int losses = this.plugin.getPlayerDataManager().getLosses(player.getUniqueId());
        int winStreak = this.plugin.getPlayerDataManager().getWinStreak(player.getUniqueId());
        int bestStreak = this.plugin.getPlayerDataManager().getBestWinStreak(player.getUniqueId());
        int kills = this.plugin.getPlayerDataManager().getKills(player.getUniqueId());
        int deaths = this.plugin.getPlayerDataManager().getDeaths(player.getUniqueId());
        player.sendMessage("\u00a78\u00a7m--------------------------------");
        player.sendMessage("\u00a76\u00a7l" + player.getName() + " \u0130statistikleri");
        player.sendMessage("");
        player.sendMessage("\u00a77Ranked Kazanma: \u00a7a" + wins);
        player.sendMessage("\u00a77Ranked Kaybetme: \u00a7c" + losses);
        if (wins + losses > 0) {
            double winRate = (double)wins / (double)(wins + losses) * 100.0;
            player.sendMessage("\u00a77Kazanma Oran\u0131: \u00a7e" + String.format("%.1f", winRate) + "%");
        }
        player.sendMessage("");
        player.sendMessage("\u00a77Kazanma Serisi: \u00a7e" + winStreak);
        player.sendMessage("\u00a77En \u0130yi Seri: \u00a7e" + bestStreak);
        player.sendMessage("");
        player.sendMessage("\u00a77\u00d6ld\u00fcrme: \u00a7a" + kills);
        player.sendMessage("\u00a77\u00d6lme: \u00a7c" + deaths);
        if (deaths > 0) {
            double kdr = (double)kills / (double)deaths;
            player.sendMessage("\u00a77K/D Oran\u0131: \u00a7e" + String.format("%.2f", kdr));
        }
        player.sendMessage("\u00a78\u00a7m--------------------------------");
    }

    @Subcommand(value="reload")
    @CommandPermission(value="practice.admin")
    public void onReload(Player player) {
        this.plugin.reloadConfig();
        this.plugin.getPracticeConfig().reload();
        this.plugin.getScoreboardConfig().reloadConfig();
        this.plugin.getKitManager().loadKits();
        if (this.plugin.getRankManager() != null) {
            this.plugin.getRankManager().reload();
        }
        this.plugin.getScoreboardManager().forceReloadAll();
        for (Player online : this.plugin.getServer().getOnlinePlayers()) {
            this.plugin.updatePlayerDisplay(online);
        }
        this.plugin.getArenaManager().reload();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aPlugin, kitler, skor tablolar\u0131, ranklar ve ARENALAR yeniden y\u00fcklendi!");
    }

    @Subcommand(value="rematch|rm")
    public void onRematch(Player player) {
        MatchHistory lastMatch = this.plugin.getPlayerMatchHistory().getLastMatch(player);
        if (lastMatch == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSon oynad\u0131\u011f\u0131n bir ma\u00e7 bulunamad\u0131!");
            return;
        }
        UUID opponentUUID = lastMatch.getOpponent(player.getUniqueId());
        if (opponentUUID == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cRakip bulunamad\u0131!");
            return;
        }
        Player opponent = this.plugin.getServer().getPlayer(opponentUUID);
        if (opponent == null || !opponent.isOnline()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cRakip \u00e7evrimd\u0131\u015f\u0131!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(lastMatch.getKitName());
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131!");
            return;
        }
        this.plugin.getMatchManager().rematch(player, opponent, kit, lastMatch.isRanked());
    }

    @Subcommand(value="settings|ayarlar")
    public void onSettings(Player player) {
        this.plugin.getServer().dispatchCommand((CommandSender)player, "practice menu");
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> new SettingsGUI(this.plugin).open(player), 5L);
    }

    @Subcommand(value="help")
    public void onHelp(Player player) {
        player.sendMessage("\u00a78\u00a7m--------------------------------");
        player.sendMessage("\u00a7c\u00a7lPractice Komutlar\u0131");
        player.sendMessage("");
        player.sendMessage("\u00a7a\u00a7lOyuncu Komutlar\u0131:");
        player.sendMessage("\u00a7e/practice menu \u00a77- Ana men\u00fc");
        player.sendMessage("\u00a7e/queue <kit> \u00a77- Kuyru\u011fa gir");
        player.sendMessage("\u00a7e/queue leave \u00a77- Kuyruktan ayr\u0131l");
        player.sendMessage("\u00a7e/practice stats \u00a77- \u0130statistiklerini g\u00f6r\u00fcnt\u00fcle");
        player.sendMessage("\u00a7e/practice rematch \u00a77- Son ma\u00e7\u0131na tekrar gir");
        player.sendMessage("\u00a7e/party \u00a77- Parti yard\u0131m men\u00fcs\u00fc");
        player.sendMessage("\u00a7e/duel <oyuncu> \u00a77- D\u00fcello iste\u011fi");
        player.sendMessage("\u00a7e/spectate <oyuncu> \u00a77- Oyuncuyu izle");
        player.sendMessage("\u00a7e/rankup \u00a77- R\u00fctbe atlama men\u00fcs\u00fc");
        player.sendMessage("");
        player.sendMessage("\u00a7d\u00a7lTurnuva Komutlar\u0131:");
        player.sendMessage("\u00a7e/turnuva list \u00a77- Aktif turnuvalar");
        player.sendMessage("\u00a7e/turnuva join <id> \u00a77- Turnuvaya kat\u0131l");
        player.sendMessage("\u00a7e/turnuva leave \u00a77- Turnuvadan ayr\u0131l");
        player.sendMessage("\u00a7e/turnuva info \u00a77- Turnuva bilgisi");
        player.sendMessage("");
        player.sendMessage("\u00a7c\u00a7lAdmin Komutlar\u0131:");
        player.sendMessage("\u00a7e/practice reload \u00a77- Plugin'i yeniden y\u00fckle");
        player.sendMessage("\u00a7e/turnuva create <isim> <kit> <max> \u00a77- Turnuva olu\u015ftur");
        player.sendMessage("\u00a7e/turnuva start <id> \u00a77- Turnuvay\u0131 ba\u015flat");
        player.sendMessage("\u00a7e/turnuva cancel <id> \u00a77- Turnuvay\u0131 iptal et");
        player.sendMessage("\u00a7e/practice admin \u00a77- Admin men\u00fcs\u00fc");
        player.sendMessage("\u00a78\u00a7m--------------------------------");
    }
}

