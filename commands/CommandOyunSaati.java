package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias(value="oyunsaati")
@CommandPermission(value="practice.admin")
@Description(value="Oyuncu oyun saatini y\u00f6net")
public class CommandOyunSaati
extends BaseCommand {
    private final PracticePlugin plugin;

    public CommandOyunSaati(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(" ");
        sender.sendMessage("\u00a7b\u00a7l\u00a7m---\u00a7r \u00a73\u00a7lOYUN SAAT\u0130 Y\u00d6NET\u0130M\u0130 \u00a7b\u00a7l\u00a7m---");
        sender.sendMessage("\u00a78\u00bb \u00a7b/oyunsaati ayarla <oyuncu> <dakika>");
        sender.sendMessage("\u00a78\u00bb \u00a7b/oyunsaati al <oyuncu> <dakika>");
        sender.sendMessage("\u00a78\u00bb \u00a7b/oyunsaati ver <oyuncu> <dakika>");
        sender.sendMessage("\u00a7b\u00a7l\u00a7m---------------------------");
        sender.sendMessage(" ");
    }

    @Subcommand(value="ayarla")
    @CommandCompletion(value="@players")
    public void onSet(CommandSender sender, String targetName, int minutes) {
        OfflinePlayer target = Bukkit.getOfflinePlayer((String)targetName);
        UUID uuid = target.getUniqueId();
        this.plugin.getPlayerDataManager().setPlaytime(uuid, minutes);
        sender.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7f" + targetName + " isimli oyuncunun oyun saati \u00a7e" + minutes + " dakika \u00a7folarak ayarland\u0131.");
        if (target.isOnline()) {
            ((Player)target).sendMessage("\u00a7e\u00a7lSAAT! \u00a7fOyun saatin admin taraf\u0131ndan \u00a7e" + minutes + " dakika \u00a7folarak ayarland\u0131.");
        }
    }

    @Subcommand(value="al")
    @CommandCompletion(value="@players")
    public void onTake(CommandSender sender, String targetName, int minutes) {
        OfflinePlayer target = Bukkit.getOfflinePlayer((String)targetName);
        UUID uuid = target.getUniqueId();
        this.plugin.getPlayerDataManager().removePlaytime(uuid, minutes);
        sender.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7f" + targetName + " isimli oyuncudan \u00a7e" + minutes + " dakika \u00a7foyun saati al\u0131nd\u0131.");
        if (target.isOnline()) {
            ((Player)target).sendMessage("\u00a7c\u00a7lSAAT! \u00a7fHesab\u0131ndan \u00a7e" + minutes + " dakika \u00a7foyun saati al\u0131nd\u0131.");
        }
    }

    @Subcommand(value="ver")
    @CommandCompletion(value="@players")
    public void onGive(CommandSender sender, String targetName, int minutes) {
        OfflinePlayer target = Bukkit.getOfflinePlayer((String)targetName);
        UUID uuid = target.getUniqueId();
        this.plugin.getPlayerDataManager().addPlaytime(uuid, minutes);
        sender.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7f" + targetName + " isimli oyuncuya \u00a7e" + minutes + " dakika \u00a7foyun saati verildi.");
        if (target.isOnline()) {
            ((Player)target).sendMessage("\u00a7a\u00a7lSAAT! \u00a7fHesab\u0131na \u00a7e" + minutes + " dakika \u00a7foyun saati eklendi.");
        }
    }
}

