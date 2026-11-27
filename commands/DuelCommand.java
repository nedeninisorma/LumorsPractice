package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.DuelKitSelectionGUI;
import me.arzolk.practice.kit.Kit;
import org.bukkit.entity.Player;

@CommandAlias(value="duel|d")
public class DuelCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public DuelCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player, String[] args) {
        if (args.length == 0) {
            this.plugin.getDuelManager().openRequestGUI(player);
            return;
        }
        String targetName = args[0];
        Player target = this.plugin.getServer().getPlayer(targetName);
        if (target == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cOyuncu bulunamadı: §6" + targetName);
            return;
        }
        if (target.equals((Object)player)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cKendine düello teklif edemezsin!");
            return;
        }
        if (args.length == 1) {
            new DuelKitSelectionGUI(this.plugin).open(player, target);
            return;
        }
        String kitName = args[1];
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cKit bulunamadı: §6" + kitName);
            return;
        }
        this.plugin.getDuelManager().sendRequest(player, target, kit, false);
    }

    @Subcommand(value="accept|kabul")
    public void onAccept(Player player, String requesterName) {
        Player requester = this.plugin.getServer().getPlayer(requesterName);
        if (requester == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cOyuncu bulunamad\u0131: \u00a76" + requesterName);
            return;
        }
        if (!this.plugin.getDuelManager().acceptRequest(player, requester.getUniqueId())) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSize gelen bir d\u00fcello iste\u011fi yok!");
        }
    }

    @Subcommand(value="deny|reddet")
    public void onDeny(Player player, String requesterName) {
        Player requester = this.plugin.getServer().getPlayer(requesterName);
        if (requester == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cOyuncu bulunamad\u0131: \u00a76" + requesterName);
            return;
        }
        if (!this.plugin.getDuelManager().denyRequest(player, requester.getUniqueId())) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSize gelen bir d\u00fcello iste\u011fi yok!");
        }
    }

    @Subcommand(value="list|liste|istekler")
    public void onList(Player player) {
        this.plugin.getDuelManager().openRequestGUI(player);
    }
}

