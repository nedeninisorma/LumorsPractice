package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Flags;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.annotation.Syntax;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.TournamentRewardGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.tournament.Tournament;
import me.arzolk.practice.util.ChatUtil;
import me.arzolk.practice.util.TimeParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

@CommandAlias(value="admin|padmin")
@CommandPermission(value="practice.admin")
public class AdminCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public AdminCommand() {
        this.plugin = null;
    }

    public AdminCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    private PracticePlugin getPlugin() {
        if (this.plugin != null) {
            return this.plugin;
        }
        return Bukkit.getPluginManager().getPlugin("Practice") instanceof PracticePlugin ? (PracticePlugin)Bukkit.getPluginManager().getPlugin("Practice") : null;
    }

    @Default
    public void onDefault(Player player) {
        player.sendMessage("");
        player.sendMessage(ChatUtil.translate("&6&lAdmin Commands"));
        player.sendMessage(ChatUtil.translate(" &f\u25cf &6/arena <komut> &7| Arena y\u00f6netim komutlar\u0131 i\u00e7in /arena yaz\u0131n"));
        player.sendMessage(ChatUtil.translate(" &f\u25cf &6/practice reload &7| Plugin'i yeniden y\u00fckle"));
        player.sendMessage(ChatUtil.translate(" &f\u25cf &6/admin turnuva olu\u015ftur <kit> <ki\u015fi> <s\u00fcre> <a\u00e7\u0131klama> &7| Turnuva olu\u015ftur"));
        player.sendMessage("");
    }

    @Subcommand(value="turnuva olu\u015ftur")
    @CommandPermission(value="practice.admin.tournament.create")
    @Syntax(value="<kit> <ki\u015fi> <s\u00fcre> <a\u00e7\u0131klama>")
    public void onCreateTournament(Player player, String kitName, int maxPlayers, String timeString, @Flags(value="joined") String description) {
        Kit kit;
        PracticePlugin plugin = this.getPlugin();
        if (plugin == null) {
            player.sendMessage("\u00a7cPlugin bulunamad\u0131!");
            return;
        }
        if (description == null) {
            description = "";
        }
        if ((kit = plugin.getKitManager().getKit(kitName)) == null) {
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a7e" + kitName);
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + "\u00a77Kullan\u0131m: \u00a7e/admin turnuva olu\u015ftur <kit> <ki\u015fi say\u0131s\u0131> <s\u00fcre> <a\u00e7\u0131klama>");
            return;
        }
        if (maxPlayers < 2 || maxPlayers > 64) {
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + "\u00a7cMaksimum oyuncu say\u0131s\u0131 2-64 aras\u0131nda olmal\u0131!");
            return;
        }
        long timeInMillis = TimeParser.parseTime(timeString);
        if (timeInMillis <= 0L) {
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + "\u00a7cGe\u00e7ersiz zaman format\u0131! \u00d6rnek: 1s, 1d, 1saniye, 1saat, 1dk");
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + "\u00a77Kullan\u0131m: \u00a7e/admin turnuva olu\u015ftur <kit> <ki\u015fi say\u0131s\u0131> <s\u00fcre> <a\u00e7\u0131klama>");
            return;
        }
        long scheduledTime = System.currentTimeMillis() + timeInMillis;
        Tournament tournament = plugin.getTournamentManager().createTournament("Turnuva", kit, maxPlayers);
        tournament.setScheduledTime(scheduledTime);
        tournament.setDescription(description);
        tournament.setCreatorName(player.getName());
        tournament.setCreatorUUID(player.getUniqueId());
        player.sendMessage(plugin.getPracticeConfig().getPrefix() + "\u00a7aTurnuva olu\u015fturuldu! \u015eimdi \u00f6d\u00fcl se\u00e7in.");
        player.setMetadata("creating_tournament_id", (MetadataValue)new FixedMetadataValue((Plugin)plugin, (Object)tournament.getId()));
        new TournamentRewardGUI(plugin, tournament).open(player);
    }
}

