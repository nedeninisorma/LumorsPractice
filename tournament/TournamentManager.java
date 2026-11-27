package me.arzolk.practice.tournament;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.match.Match;
import me.arzolk.practice.tournament.Tournament;
import me.arzolk.practice.util.SoundUtil;
import me.arzolk.practice.util.TimeParser;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class TournamentManager {
    private final PracticePlugin plugin;
    private final Map<String, Tournament> tournaments;
    private final Map<UUID, String> playerTournaments;

    public TournamentManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.tournaments = new ConcurrentHashMap<String, Tournament>();
        this.playerTournaments = new ConcurrentHashMap<UUID, String>();
    }

    public Tournament createTournament(String name, Kit kit, int maxPlayers) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        Tournament tournament = new Tournament(id, name, kit, maxPlayers);
        this.tournaments.put(id, tournament);
        return tournament;
    }

    public void broadcastTournamentJoin(Tournament tournament) {
        String joinCommand = "/tournament join " + tournament.getId();
        TextComponent main = new TextComponent("\u00a7e\u00a7lTurnuva! \u00a77(\u00a7cT\u0131kla Kat\u0131l\u00a77)\n");
        TextComponent line1 = new TextComponent("\u00a7e\u2022 \u00a7fHost: \u00a7b" + tournament.getName() + "\n");
        TextComponent line2 = new TextComponent("\u00a7e\u2022 \u00a7fMod: \u00a7d" + tournament.getKit().getDisplayName() + "\n");
        TextComponent line3 = new TextComponent("\u00a7e\u2022 \u00a7fOyuncu: \u00a7a" + tournament.getParticipantCount() + "\u00a77/\u00a7c" + tournament.getMaxPlayers() + "\n");
        TextComponent line4 = new TextComponent("\u00a7e\u2022 \u00a7fDurum: \u00a7eBekliyor\n");
        TextComponent line5 = new TextComponent("\u00a7a\u00a7l(TIKLA VE KATIL)");
        line5.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, joinCommand));
        line5.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("\u00a7aKat\u0131lmak i\u00e7in t\u0131kla").create()));
        main.addExtra((BaseComponent)line1);
        main.addExtra((BaseComponent)line2);
        main.addExtra((BaseComponent)line3);
        main.addExtra((BaseComponent)line4);
        main.addExtra((BaseComponent)line5);
        Bukkit.spigot().broadcast((BaseComponent)main);
    }

    public boolean joinTournament(Player player, String tournamentId) {
        Tournament tournament = this.tournaments.get(tournamentId);
        if (tournament == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuva bulunamad\u0131!");
            return false;
        }
        if (tournament.isScheduled() && tournament.getTimeUntilStart() > 0L) {
            String timeUntil = TimeParser.formatTime(tournament.getTimeUntilStart());
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuva hen\u00fcz ba\u015flamad\u0131! Ba\u015flang\u0131\u00e7: \u00a7e" + timeUntil + " \u00a7csonra");
            return false;
        }
        if (tournament.isFull()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuva dolu!");
            return false;
        }
        if (tournament.getState() != Tournament.TournamentState.WAITING) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cTurnuva oyuncu kabul etmiyor!");
            return false;
        }
        if (tournament.addParticipant(player)) {
            this.playerTournaments.put(player.getUniqueId(), tournamentId);
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aTurnuvaya kat\u0131ld\u0131n: \u00a7e" + tournament.getName());
            return true;
        }
        return false;
    }

    public void leaveTournament(Player player) {
        String tournamentId = this.playerTournaments.remove(player.getUniqueId());
        if (tournamentId != null) {
            Tournament tournament = this.tournaments.get(tournamentId);
            if (tournament != null) {
                tournament.removeParticipant(player.getUniqueId());
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aLeft tournament: \u00a7e" + tournament.getName());
            }
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cYou are not in any tournament!");
        }
    }

    public List<Tournament> getActiveTournaments() {
        ArrayList<Tournament> active = new ArrayList<Tournament>();
        for (Tournament tournament : this.tournaments.values()) {
            if (tournament.getState() != Tournament.TournamentState.WAITING && tournament.getState() != Tournament.TournamentState.IN_PROGRESS) continue;
            active.add(tournament);
        }
        return active;
    }

    public Tournament getPlayerTournament(UUID playerUUID) {
        String tournamentId = this.playerTournaments.get(playerUUID);
        if (tournamentId != null) {
            return this.tournaments.get(tournamentId);
        }
        return null;
    }

    public Tournament getTournament(String tournamentId) {
        return this.tournaments.get(tournamentId);
    }

    public void startTournament(Tournament tournament) {
        if (tournament.getParticipantCount() < 2) {
            return;
        }
        tournament.setState(Tournament.TournamentState.IN_PROGRESS);
    }

    public void cancelTournament(Tournament tournament) {
        tournament.setState(Tournament.TournamentState.CANCELLED);
        for (UUID uuid : new ArrayList<UUID>(tournament.getParticipants().keySet())) {
            this.playerTournaments.remove(uuid);
        }
        this.tournaments.remove(tournament.getId());
    }

    public void onMatchEnd(Match match, UUID winner) {
    }

    public void scheduleTournamentBook(Tournament tournament) {
        long delay = tournament.getTimeUntilStart();
        if (delay <= 0L) {
            this.broadcastTournamentStart(tournament);
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.openTournamentBook(player, tournament);
            }
            return;
        }
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (tournament.getState() == Tournament.TournamentState.WAITING) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    this.openTournamentBook(player, tournament);
                }
                this.broadcastTournamentStart(tournament);
            }
        }, delay / 50L);
    }

    public void broadcastTournamentStart(Tournament tournament) {
        String joinCommand = "/turnuva join " + tournament.getId();
        String rewardText = tournament.getRewardDisplay();
        TextComponent main = new TextComponent("");
        main.addExtra("\u00a78\u00a7m------------------------------------------------\n");
        main.addExtra("             \u00a76\u00a7lLUMORS TURNUVA\n");
        main.addExtra("\u00a78\u00a7m------------------------------------------------\n");
        main.addExtra(" \u00a7eMod: \u00a7f" + tournament.getKit().getDisplayName() + "\n");
        main.addExtra(" \u00a7e\u00d6d\u00fcl: \u00a76" + rewardText + "\n");
        main.addExtra(" \u00a7eKat\u0131l\u0131mc\u0131: \u00a7a" + tournament.getParticipantCount() + "\u00a78/\u00a7c" + tournament.getMaxPlayers() + "\n\n");
        main.addExtra(" \u00a77Kat\u0131lmak i\u00e7in a\u015fa\u011f\u0131daki yaz\u0131ya t\u0131kla:\n");
        TextComponent click = new TextComponent("             \u00a7a\u00a7l[TIKLA KATIL]");
        click.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, joinCommand));
        click.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("\u00a7aTurnuvaya kat\u0131lmak i\u00e7in t\u0131kla").create()));
        main.addExtra((BaseComponent)click);
        main.addExtra("\n\u00a78\u00a7m------------------------------------------------");
        Bukkit.spigot().broadcast((BaseComponent)main);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle("\u00a76\u00a7lTURNUVA", "\u00a7eKat\u0131lmak i\u00e7in sohbete bak!", 10, 60, 20);
            SoundUtil.playTournamentStart(player);
        }
    }

    public void openTournamentBook(Player player, Tournament tournament) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta)book.getItemMeta();
        if (meta == null) {
            return;
        }
        meta.setTitle("Turnuva");
        meta.setAuthor("Practice");
        String timeUntil = tournament.isScheduled() ? TimeParser.formatTime(tournament.getTimeUntilStart()) + " sonra" : "\u015eimdi";
        String page = "\u00a76\u00a7lTURNUVA DETAYLARI\n\n\u00a70Kit: \u00a78" + tournament.getKit().getDisplayName() + "\n\u00a70Mod: \u00a78" + tournament.getMaxPlayers() + " Ki\u015filik\n\u00a70Kat\u0131l\u0131mc\u0131: \u00a72" + tournament.getParticipantCount() + "\u00a78/\u00a74" + tournament.getMaxPlayers() + "\n\u00a70\u00d6d\u00fcl: \u00a76" + tournament.getRewardDisplay() + "\n\n\u00a70Ba\u015flang\u0131\u00e7: \u00a71" + timeUntil + "\n\u00a70Host: \u00a79" + tournament.getCreatorName() + "\n\n\u00a70Kat\u0131lmak i\u00e7in:\n\u00a7n/turnuva join " + tournament.getId();
        meta.addPage(new String[]{page});
        if (!tournament.getDescription().isEmpty()) {
            meta.addPage(new String[]{"\u00a7c\u00a7lA\u00e7\u0131klama:\n\n\u00a70" + tournament.getDescription()});
        }
        book.setItemMeta((ItemMeta)meta);
        player.openBook(book);
    }

    public void shutdown() {
        this.tournaments.clear();
        this.playerTournaments.clear();
    }
}

