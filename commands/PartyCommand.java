package me.arzolk.practice.commands;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.party.Party;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PartyCommand
implements CommandExecutor {
    private final PracticePlugin plugin;

    public PartyCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub;
        if (!(sender instanceof Player)) {
            sender.sendMessage("\u00a7cBu komutu sadece oyuncular kullanabilir.");
            return true;
        }
        Player player = (Player)sender;
        if (args.length == 0 || args[0].equalsIgnoreCase("help") || args[0].equalsIgnoreCase("yard\u0131m")) {
            this.sendHelp(player);
            return true;
        }
        switch (sub = args[0].toLowerCase()) {
            case "create": 
            case "olu\u015ftur": {
                this.plugin.getPartyManager().createParty(player);
                break;
            }
            case "leave": 
            case "ayr\u0131l": 
            case "disband": 
            case "da\u011f\u0131t": {
                this.plugin.getPartyManager().leaveParty(player);
                break;
            }
            case "info": 
            case "list": 
            case "liste": 
            case "pl": {
                this.handleList(player);
                break;
            }
            case "invite": 
            case "davet": {
                if (args.length < 2) {
                    player.sendMessage("\u00a7cKullan\u0131m: /party davet <oyuncu>");
                    return true;
                }
                Player inviteTarget = Bukkit.getPlayer((String)args[1]);
                if (inviteTarget == null) {
                    player.sendMessage("\u00a7cOyuncu bulunamad\u0131.");
                    return true;
                }
                this.plugin.getPartyManager().invitePlayer(player, inviteTarget);
                break;
            }
            case "accept": 
            case "kabul": 
            case "join": 
            case "kat\u0131l": {
                if (args.length == 2) {
                    Player targetLeader = Bukkit.getPlayer((String)args[1]);
                    if (targetLeader == null) {
                        player.sendMessage("\u00a7cOyuncu bulunamad\u0131.");
                        return true;
                    }
                    this.plugin.getPartyManager().joinPublicParty(player, targetLeader);
                    break;
                }
                this.plugin.getPartyManager().acceptInvite(player);
                break;
            }
            case "deny": 
            case "reddet": {
                this.plugin.getPartyManager().denyInvite(player);
                break;
            }
            case "kick": 
            case "at": {
                if (args.length < 2) {
                    player.sendMessage("\u00a7cKullan\u0131m: /party at <oyuncu>");
                    return true;
                }
                Player kickTarget = Bukkit.getPlayer((String)args[1]);
                if (kickTarget == null) {
                    player.sendMessage("\u00a7cOyuncu bulunamad\u0131.");
                    return true;
                }
                this.plugin.getPartyManager().kickPlayer(player, kickTarget);
                break;
            }
            case "promote": 
            case "terfi": {
                if (args.length < 2) {
                    player.sendMessage("\u00a7cKullan\u0131m: /party terfi <oyuncu>");
                    return true;
                }
                Player promoTarget = Bukkit.getPlayer((String)args[1]);
                if (promoTarget == null) {
                    player.sendMessage("\u00a7cOyuncu bulunamad\u0131.");
                    return true;
                }
                this.plugin.getPartyManager().promoteLeader(player, promoTarget);
                break;
            }
            case "open": 
            case "a\u00e7": {
                this.plugin.getPartyManager().toggleOpen(player);
                break;
            }
            case "setallinvite": 
            case "davetleria\u00e7": {
                this.plugin.getPartyManager().toggleAllInvite(player);
                break;
            }
            case "setlimit": 
            case "limitbelirle": {
                if (args.length < 2) {
                    player.sendMessage("\u00a7cKullan\u0131m: /party limitbelirle <say\u0131>");
                    return true;
                }
                try {
                    int limit = Integer.parseInt(args[1]);
                    this.plugin.getPartyManager().setPartyLimit(player, limit);
                } catch (NumberFormatException e) {
                    player.sendMessage("\u00a7cKullan\u0131m: /party limitbelirle <say\u0131>");
                }
                break;
            }
            case "announce": 
            case "duyur": {
                Party party = this.plugin.getPartyManager().getParty(player);
                if (party != null && party.isLeader(player.getUniqueId())) {
                    if (!party.isOpen()) {
                        player.sendMessage("\u00a7cPartiniz a\u00e7\u0131k de\u011fil! \u00d6nce /party a\u00e7 yaz\u0131n.");
                        return true;
                    }
                    Bukkit.broadcastMessage((String)("\u00a78[\u00a7bParti\u00a78] \u00a7a" + player.getName() + " \u00a77herkese a\u00e7\u0131k bir parti olu\u015fturdu! \u00a7e/party kat\u0131l " + player.getName()));
                    break;
                }
                player.sendMessage("\u00a7cBir partinin lideri olmal\u0131s\u0131n\u0131z.");
                break;
            }
            case "chat": 
            case "sohbet": {
                player.sendMessage("\u00a7cKullan\u0131m: /pc <mesaj>");
                break;
            }
            default: {
                this.sendHelp(player);
            }
        }
        return true;
    }

    private void handleList(Player player) {
        Party party = this.plugin.getPartyManager().getParty(player);
        if (party == null) {
            player.sendMessage("\u00a7cBir partide de\u011filsin.");
            return;
        }
        List names = party.getMembers().stream().map(uuid -> {
            Player p = Bukkit.getPlayer((UUID)uuid);
            return p != null ? (party.isLeader((UUID)uuid) ? "\u00a7a*" + p.getName() : "\u00a77" + p.getName()) : "\u00a77Offline";
        }).collect(Collectors.toList());
        player.sendMessage("\u00a78\u00a7m------------------------");
        player.sendMessage("\u00a76Parti \u00dcyeleri (" + party.getSize() + "/" + party.getMaxSize() + ")");
        player.sendMessage("\u00a7f" + String.join((CharSequence)", ", names));
        player.sendMessage("\u00a78\u00a7m------------------------");
    }

    private void sendHelp(Player player) {
        player.sendMessage("\u00a7d=== Parti Komutlar\u0131 Yard\u0131m ===");
        player.sendMessage("\u00a7e/party olu\u015ftur \u00a7f- Parti olu\u015fturur.");
        player.sendMessage("\u00a7e/party davet <oyuncu> \u00a7f- Bir oyuncuyu davet eder.");
        player.sendMessage("\u00a7e/party kat\u0131l <oyuncu> \u00a7f- Herkese a\u00e7\u0131k bi partiye kat\u0131l\u0131r.");
        player.sendMessage("\u00a7e/party kabul \u00a7f- Daveti kabul eder.");
        player.sendMessage("\u00a7e/party ayr\u0131l \u00a7f- Partiden ayr\u0131l\u0131r.");
        player.sendMessage("\u00a7e/party liste \u00a7f- Partideki oyuncular\u0131 listeler.");
        player.sendMessage("\u00a7e/party at <oyuncu> \u00a7f- Oyuncuyu partiden atar.");
        player.sendMessage("\u00a7e/party terfi <oyuncu> \u00a7f- Oyuncuyu lider yapar.");
        player.sendMessage("\u00a7e/party a\u00e7 \u00a7f- Partiyi a\u00e7ar/kapat\u0131r.");
        player.sendMessage("\u00a7e/party limitbelirle <say\u0131> \u00a7f- Parti limitini ayarlar.");
        player.sendMessage("\u00a7e/party davetleria\u00e7 \u00a7f- \u00dcyelerin davet etmesine izin verir.");
        player.sendMessage("\u00a7e/party duyur \u00a7f- Partiyi duyurur.");
        player.sendMessage("\u00a7e/pc <mesaj> \u00a7f- Parti sohbeti.");
    }
}

