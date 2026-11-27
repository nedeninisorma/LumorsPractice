package me.arzolk.practice.commands;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.party.Party;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PCCommand
implements CommandExecutor {
    private final PracticePlugin plugin;

    public PCCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        Player player = (Player)sender;
        Party party = this.plugin.getPartyManager().getParty(player);
        if (party == null) {
            player.sendMessage("\u00a7cBir partide de\u011filsin!");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage("\u00a7cKullan\u0131m: /pc <mesaj>");
            return true;
        }
        StringBuilder message = new StringBuilder();
        for (String arg : args) {
            message.append(arg).append(" ");
        }
        String msg = message.toString().trim();
        String format = "\u00a7d[Party] \u00a7f" + player.getName() + ": \u00a7b" + msg;
        party.sendMessage(format);
        return true;
    }
}

