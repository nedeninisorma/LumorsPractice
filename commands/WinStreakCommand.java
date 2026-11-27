package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@CommandAlias(value="winstreak")
@CommandPermission(value="practice.admin")
public class WinStreakCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public WinStreakCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Subcommand(value="set")
    public void onSet(Player player, String targetName, String kitName, int amount) {
        Player target = Bukkit.getPlayer((String)targetName);
        if (target == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cOyuncu bulunamad\u0131: \u00a76" + targetName);
            return;
        }
        UUID uuid = target.getUniqueId();
        this.plugin.getPlayerDataManager().setWinStreak(uuid, amount);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + target.getName() + " adl\u0131 oyuncunun galibiyet serisi \u00a76" + amount + " \u00a7aolarak ayarland\u0131.");
    }

    @Subcommand(value="give")
    public void onGive(Player player, String targetName, String kitName, int amount) {
        Player target = Bukkit.getPlayer((String)targetName);
        if (target == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cOyuncu bulunamad\u0131: \u00a76" + targetName);
            return;
        }
        UUID uuid = target.getUniqueId();
        int current = this.plugin.getPlayerDataManager().getWinStreak(uuid);
        this.plugin.getPlayerDataManager().setWinStreak(uuid, current + amount);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + target.getName() + " adl\u0131 oyuncuya \u00a76" + amount + " \u00a7agalibiyet serisi eklendi.");
    }

    @Subcommand(value="take")
    public void onTake(Player player, String targetName, String kitName, int amount) {
        Player target = Bukkit.getPlayer((String)targetName);
        if (target == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cOyuncu bulunamad\u0131: \u00a76" + targetName);
            return;
        }
        UUID uuid = target.getUniqueId();
        int current = this.plugin.getPlayerDataManager().getWinStreak(uuid);
        this.plugin.getPlayerDataManager().setWinStreak(uuid, Math.max(0, current - amount));
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + target.getName() + " adl\u0131 oyuncudan \u00a76" + amount + " \u00a7agalibiyet serisi al\u0131nd\u0131.");
    }
}

