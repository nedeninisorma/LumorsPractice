package me.arzolk.practice.party;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.party.Party;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PartyManager {
    private final PracticePlugin plugin;
    private final Map<UUID, Party> playerParties;
    private final Map<UUID, Party> parties;
    private final Map<UUID, UUID> pendingInvites;

    public PartyManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.playerParties = new HashMap<UUID, Party>();
        this.parties = new HashMap<UUID, Party>();
        this.pendingInvites = new HashMap<UUID, UUID>();
    }

    public Party createParty(Player leader) {
        UUID leaderUUID = leader.getUniqueId();
        if (this.playerParties.containsKey(leaderUUID)) {
            return null;
        }
        Party party = new Party(leaderUUID, 4);
        UUID partyId = UUID.randomUUID();
        this.parties.put(partyId, party);
        this.playerParties.put(leaderUUID, party);
        leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aParty created! \u00a77(Use /party invite <player> to invite)");
        SoundUtil.playPartyCreate(leader);
        if (this.plugin.getPlayerListener() != null) {
            this.plugin.getPlayerListener().givePracticeItems(leader);
        }
        return party;
    }

    public boolean invitePlayer(Player inviter, Player target) {
        Party party = this.getParty(inviter);
        if (party == null) {
            inviter.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBir partide de\u011filsin!");
            return false;
        }
        if (!party.isLeader(inviter.getUniqueId())) {
            inviter.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSadece parti lideri davet g\u00f6nderebilir!");
            return false;
        }
        if (party.isMember(target.getUniqueId())) {
            inviter.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu oyuncu zaten partide!");
            return false;
        }
        if (party.isFull()) {
            inviter.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cParti dolu!");
            return false;
        }
        this.pendingInvites.put(target.getUniqueId(), inviter.getUniqueId());
        inviter.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + target.getName() + " \u00a77oyuncusuna davet g\u00f6nderildi!");
        target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a76" + inviter.getName() + " \u00a77seni partisine davet etti!");
        target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7e/party accept \u00a77veya \u00a7e/party deny");
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.pendingInvites.containsKey(target.getUniqueId())) {
                this.pendingInvites.remove(target.getUniqueId());
                target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cDavet s\u00fcresi doldu!");
            }
        }, 1200L);
        return true;
    }

    public boolean acceptInvite(Player player) {
        UUID inviterUUID = this.pendingInvites.remove(player.getUniqueId());
        if (inviterUUID == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBekleyen davetin yok!");
            return false;
        }
        Player inviter = this.plugin.getServer().getPlayer(inviterUUID);
        if (inviter == null || !inviter.isOnline()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cDavet g\u00f6nderen oyuncu \u00e7evrimd\u0131\u015f\u0131!");
            return false;
        }
        Party party = this.getParty(inviter);
        if (party == null || party.isFull()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cParti art\u0131k mevcut de\u011fil veya dolu!");
            return false;
        }
        if (this.playerParties.containsKey(player.getUniqueId())) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cZaten bir partidesin!");
            return false;
        }
        party.addMember(player.getUniqueId());
        this.playerParties.put(player.getUniqueId(), party);
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + player.getName() + " \u00a77partiye kat\u0131ld\u0131! \u00a77(" + party.getSize() + "/" + party.getMaxSize() + ")");
        if (this.plugin.getPlayerListener() != null) {
            this.plugin.getPlayerListener().givePracticeItems(player);
        }
        return true;
    }

    public boolean denyInvite(Player player) {
        UUID inviterUUID = this.pendingInvites.remove(player.getUniqueId());
        if (inviterUUID == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBekleyen davetin yok!");
            return false;
        }
        Player inviter = this.plugin.getServer().getPlayer(inviterUUID);
        if (inviter != null && inviter.isOnline()) {
            inviter.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c" + player.getName() + " \u00a77davetini reddetti!");
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cDavet reddedildi!");
        return true;
    }

    public boolean leaveParty(Player player) {
        Party party = this.getParty(player);
        if (party == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBir partide de\u011filsin!");
            return false;
        }
        if (party.isLeader(player.getUniqueId())) {
            this.disbandParty(party);
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cParti da\u011f\u0131t\u0131ld\u0131!");
        } else {
            party.removeMember(player.getUniqueId());
            this.playerParties.remove(player.getUniqueId());
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c" + player.getName() + " \u00a77partiden ayr\u0131ld\u0131!");
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aPartiden ayr\u0131ld\u0131n!");
        if (this.plugin.getPlayerListener() != null) {
            this.plugin.getPlayerListener().givePracticeItems(player);
        }
        return true;
    }

    public void disbandParty(Party party) {
        ArrayList<Player> members = new ArrayList<Player>();
        for (UUID uUID : party.getMembers()) {
            this.playerParties.remove(uUID);
            Player player = this.plugin.getServer().getPlayer(uUID);
            if (player == null || !player.isOnline()) continue;
            members.add(player);
        }
        this.parties.values().remove(party);
        if (this.plugin.getPlayerListener() != null) {
            for (Player player : members) {
                SoundUtil.playPartyDisband(player);
                this.plugin.getPlayerListener().givePracticeItems(player);
            }
        }
    }

    public int getPartyCount() {
        return this.parties.size();
    }

    public int getTotalPartyMembers() {
        HashSet<UUID> unique = new HashSet<UUID>();
        for (Party party : this.parties.values()) {
            unique.addAll(party.getMembers());
        }
        return unique.size();
    }

    public Party getParty(Player player) {
        return this.playerParties.get(player.getUniqueId());
    }

    public boolean isInParty(Player player) {
        return this.playerParties.containsKey(player.getUniqueId());
    }

    public void removeFromParty(Player player) {
        Party party = this.getParty(player);
        if (party != null) {
            party.removeMember(player.getUniqueId());
            this.playerParties.remove(player.getUniqueId());
        }
    }

    public void kickPlayer(Player leader, Player target) {
        Party party = this.getParty(leader);
        if (party != null && party.isLeader(leader.getUniqueId()) && party.isMember(target.getUniqueId())) {
            party.removeMember(target.getUniqueId());
            this.playerParties.remove(target.getUniqueId());
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c" + target.getName() + " \u00a77partiden at\u0131ld\u0131!");
            target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cPartiden at\u0131ld\u0131n!");
            if (this.plugin.getPlayerListener() != null) {
                this.plugin.getPlayerListener().givePracticeItems(target);
            }
        }
    }

    public void promoteLeader(Player currentLeader, Player target) {
        Party party = this.getParty(currentLeader);
        if (party != null && party.isLeader(currentLeader.getUniqueId()) && party.isMember(target.getUniqueId())) {
            party.setLeader(target.getUniqueId());
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aParti lideri art\u0131k " + target.getName() + "!");
        }
    }

    public void setPartyLimit(Player leader, int limit) {
        Party party = this.getParty(leader);
        if (party != null && party.isLeader(leader.getUniqueId())) {
            if (limit < 2 || limit > 50) {
                leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cLimit 2-50 aras\u0131nda olmal\u0131d\u0131r!");
                return;
            }
            party.setMaxSize(limit);
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aParti limiti " + limit + " olarak ayarland\u0131!");
        }
    }

    public void toggleOpen(Player leader) {
        Party party = this.getParty(leader);
        if (party != null && party.isLeader(leader.getUniqueId())) {
            party.setOpen(!party.isOpen());
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aParti art\u0131k " + (party.isOpen() ? "\u00a7aA\u00e7\u0131k" : "\u00a7cKapal\u0131") + "!");
        }
    }

    public void toggleAllInvite(Player leader) {
        Party party = this.getParty(leader);
        if (party != null && party.isLeader(leader.getUniqueId())) {
            party.setAllInvite(!party.isAllInvite());
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aT\u00fcm \u00fcyeler davet edebilir: " + (party.isAllInvite() ? "\u00a7aEvet" : "\u00a7cHay\u0131r"));
        }
    }

    public void joinPublicParty(Player player, Player targetLeader) {
        Party party = this.getParty(targetLeader);
        if (party == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cParti bulunamad\u0131!");
            return;
        }
        if (!party.isOpen()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu parti davet gerektiriyor!");
            return;
        }
        if (party.isFull()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cParti dolu!");
            return;
        }
        if (this.isInParty(player)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cZaten bir partidesin!");
            return;
        }
        party.addMember(player.getUniqueId());
        this.playerParties.put(player.getUniqueId(), party);
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + player.getName() + " \u00a77partiye kat\u0131ld\u0131!");
        if (this.plugin.getPlayerListener() != null) {
            this.plugin.getPlayerListener().givePracticeItems(player);
        }
    }
}

