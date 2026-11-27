package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("elo")
@CommandPermission("practice.admin")
public class EloCommand extends BaseCommand {

    private final PracticePlugin plugin;

    public EloCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Subcommand("set")
    public void onSet(Player player, String targetName, String kitName, int amount) {
        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + 
                "§cOyuncu bulunamadı: §6" + targetName);
            return;
        }
        UUID uuid = target.getUniqueId();
        plugin.getPlayerDataManager().setWins(uuid, amount);
        player.sendMessage(plugin.getPracticeConfig().getPrefix() + 
            "§a" + target.getName() + " oyuncusunun kazanç sayısı §6" + amount + " §ayapıldı!");
    }

    @Subcommand("give")
    public void onGive(Player player, String targetName, String kitName, int amount) {
        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + 
                "§cOyuncu bulunamadı: §6" + targetName);
            return;
        }
        UUID uuid = target.getUniqueId();
        int current = plugin.getPlayerDataManager().getWins(uuid);
        plugin.getPlayerDataManager().setWins(uuid, current + amount);
        player.sendMessage(plugin.getPracticeConfig().getPrefix() + 
            "§a" + target.getName() + " oyuncusuna §6" + amount + " §akazanç eklendi!");
    }

    @Subcommand("take")
    public void onTake(Player player, String targetName, String kitName, int amount) {
        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + 
                "§cOyuncu bulunamadı: §6" + targetName);
            return;
        }
        UUID uuid = target.getUniqueId();
        int current = plugin.getPlayerDataManager().getWins(uuid);
        plugin.getPlayerDataManager().setWins(uuid, Math.max(0, current - amount));
        player.sendMessage(plugin.getPracticeConfig().getPrefix() + 
            "§a" + target.getName() + " oyuncusundan §6" + amount + " §akazanç alındı!");
    }
}

