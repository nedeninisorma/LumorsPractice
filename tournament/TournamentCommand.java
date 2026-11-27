package me.arzolk.practice.tournament;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.tournament.Tournament;
import org.bukkit.entity.Player;

@CommandAlias(value="turnuva|tournament|tour")
public class TournamentCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public TournamentCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Turnuva Komutlar\u0131:");
        player.sendMessage("\u00a7e/turnuva create <isim> <kit> <max> \u00a77- Turnuva olu\u015ftur");
        player.sendMessage("\u00a7e/turnuva join <id> \u00a77- Turnuvaya kat\u0131l");
        player.sendMessage("\u00a7e/turnuva leave \u00a77- Turnuvadan ayr\u0131l");
        player.sendMessage("\u00a7e/turnuva list \u00a77- Aktif turnuvalar\u0131 listele");
        player.sendMessage("\u00a7e/turnuva info \u00a77- Turnuva bilgisi");
    }

    @Subcommand(value="create")
    @CommandPermission(value="practice.tournament.create")
    public void onCreate(Player player, String name, String kitName, int maxPlayers) {
        if (maxPlayers < 2 || maxPlayers > 64) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cMaksimum oyuncu say\u0131s\u0131 2-64 aras\u0131nda olmal\u0131!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a7e" + kitName);
            return;
        }
        Tournament tournament = this.plugin.getTournamentManager().createTournament(name, kit, maxPlayers);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aTurnuva olu\u015fturuldu! \u00a77ID: \u00a7e" + tournament.getId());
        this.plugin.getTournamentManager().broadcastTournamentJoin(tournament);
    }

    @Subcommand(value="join")
    public void onJoin(Player player, String tournamentId) {
        if (!this.plugin.getTournamentManager().joinTournament(player, tournamentId)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuvaya kat\u0131lamad\u0131n!");
        }
    }

    @Subcommand(value="leave")
    public void onLeave(Player player) {
        this.plugin.getTournamentManager().leaveTournament(player);
    }

    @Subcommand(value="list")
    public void onList(Player player) {
        List<Tournament> activeTournaments = this.plugin.getTournamentManager().getActiveTournaments();
        if (activeTournaments == null || activeTournaments.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Aktif turnuva yok!");
            return;
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a76\u00a7lAktif Turnuvalar:");
        for (Tournament tournament : activeTournaments) {
            player.sendMessage("\u00a77- \u00a7e" + tournament.getName() + " \u00a77(" + tournament.getParticipantCount() + "/" + tournament.getMaxPlayers() + ") \u00a77ID: \u00a7e" + tournament.getId());
        }
    }

    @Subcommand(value="info")
    public void onInfo(Player player) {
        Tournament tournament = this.plugin.getTournamentManager().getPlayerTournament(player.getUniqueId());
        if (tournament == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cHerhangi bir turnuvada de\u011filsin!");
            return;
        }
        player.sendMessage("\u00a78\u00a7m--------------------------------");
        player.sendMessage("\u00a76\u00a7l" + tournament.getName());
        player.sendMessage("");
        player.sendMessage("\u00a77Kit: " + tournament.getKit().getDisplayName());
        player.sendMessage("\u00a77Durum: \u00a7e" + tournament.getState().name());
        player.sendMessage("\u00a77Kat\u0131l\u0131mc\u0131: \u00a7e" + tournament.getParticipantCount() + "/" + tournament.getMaxPlayers());
        player.sendMessage("\u00a78\u00a7m--------------------------------");
    }

    @Subcommand(value="start")
    @CommandPermission(value="practice.tournament.start")
    public void onStart(Player player, String tournamentId) {
        Tournament tournament = this.plugin.getTournamentManager().getTournament(tournamentId);
        if (tournament == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuva bulunamad\u0131!");
            return;
        }
        if (tournament.getState() != Tournament.TournamentState.WAITING) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu turnuva zaten ba\u015flam\u0131\u015f!");
            return;
        }
        this.plugin.getTournamentManager().startTournament(tournament);
    }

    @Subcommand(value="cancel")
    @CommandPermission(value="practice.tournament.cancel")
    public void onCancel(Player player, String tournamentId) {
        Tournament tournament = this.plugin.getTournamentManager().getTournament(tournamentId);
        if (tournament == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuva bulunamad\u0131!");
            return;
        }
        this.plugin.getTournamentManager().cancelTournament(tournament);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aTurnuva iptal edildi!");
    }
}

