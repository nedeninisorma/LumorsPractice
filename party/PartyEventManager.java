package me.arzolk.practice.party;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaManager;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.party.Party;
import me.arzolk.practice.party.PartyEvent;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class PartyEventManager {
    private final PracticePlugin plugin;
    private final Map<UUID, PartyEvent> activeEvents;
    private final Map<UUID, PartyEvent> playerEvents;

    public PartyEventManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.activeEvents = new ConcurrentHashMap<UUID, PartyEvent>();
        this.playerEvents = new ConcurrentHashMap<UUID, PartyEvent>();
    }

    public boolean startSplitEvent(Player leader, Kit kit) {
        Party party = this.plugin.getPartyManager().getParty(leader);
        if (party == null) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBir partide de\u011filsin!");
            return false;
        }
        if (!party.isLeader(leader.getUniqueId())) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSadece parti lideri event ba\u015flatabilir!");
            return false;
        }
        List<Player> members = party.getOnlineMembers();
        if (members.size() < 2) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cParti b\u00f6lme i\u00e7in en az 2 oyuncu gerekli!");
            return false;
        }
        if (this.activeEvents.containsKey(leader.getUniqueId())) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cZaten aktif bir parti event'in var!");
            return false;
        }
        ArrayList<UUID> participants = new ArrayList<UUID>();
        for (Player player : members) {
            participants.add(player.getUniqueId());
        }
        PartyEvent event = new PartyEvent(leader.getUniqueId(), PartyEvent.EventType.SPLIT, participants);
        event.setKit(kit);
        event.createRandomTeams();
        this.activeEvents.put(leader.getUniqueId(), event);
        for (UUID uUID : participants) {
            this.playerEvents.put(uUID, event);
        }
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a\u00a7lParti B\u00f6lme Event'i Ba\u015fl\u0131yor!");
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Kit: \u00a7e" + kit.getDisplayName());
        StringBuilder stringBuilder = new StringBuilder("\u00a7c\u00a7lTak\u0131m 1: ");
        for (UUID uuid : event.getTeam1()) {
            Player p = Bukkit.getPlayer((UUID)uuid);
            if (p == null) continue;
            stringBuilder.append("\u00a7c").append(p.getName()).append(" ");
        }
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + stringBuilder.toString());
        StringBuilder stringBuilder2 = new StringBuilder("\u00a79\u00a7lTak\u0131m 2: ");
        for (UUID uuid : event.getTeam2()) {
            Player p = Bukkit.getPlayer((UUID)uuid);
            if (p == null) continue;
            stringBuilder2.append("\u00a79").append(p.getName()).append(" ");
        }
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + stringBuilder2.toString());
        this.startSplitMatch(event);
        return true;
    }

    public boolean startFFAEvent(Player leader, Kit kit) {
        Party party = this.plugin.getPartyManager().getParty(leader);
        if (party == null) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBir partide de\u011filsin!");
            return false;
        }
        if (!party.isLeader(leader.getUniqueId())) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSadece parti lideri event ba\u015flatabilir!");
            return false;
        }
        List<Player> members = party.getOnlineMembers();
        if (members.size() < 2) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cFFA i\u00e7in en az 2 oyuncu gerekli!");
            return false;
        }
        if (this.activeEvents.containsKey(leader.getUniqueId())) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cZaten aktif bir parti event'in var!");
            return false;
        }
        ArrayList<UUID> participants = new ArrayList<UUID>();
        for (Player p : members) {
            participants.add(p.getUniqueId());
        }
        PartyEvent event = new PartyEvent(leader.getUniqueId(), PartyEvent.EventType.FFA, participants);
        event.setKit(kit);
        this.activeEvents.put(leader.getUniqueId(), event);
        for (UUID uuid : participants) {
            this.playerEvents.put(uuid, event);
        }
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c\u00a7lParti FFA Event'i Ba\u015fl\u0131yor!");
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Kit: \u00a7e" + kit.getDisplayName());
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Hayatta kalan son oyuncu kazan\u0131r!");
        this.startFFAMatch(event);
        return true;
    }

    public boolean startRedoverEvent(Player leader, Kit kit) {
        Party party = this.plugin.getPartyManager().getParty(leader);
        if (party == null) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBir partide de\u011filsin!");
            return false;
        }
        if (!party.isLeader(leader.getUniqueId())) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSadece parti lideri event ba\u015flatabilir!");
            return false;
        }
        List<Player> members = party.getOnlineMembers();
        if (members.size() < 2) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cRedover i\u00e7in en az 2 oyuncu gerekli!");
            return false;
        }
        if (this.activeEvents.containsKey(leader.getUniqueId())) {
            leader.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cZaten aktif bir parti event'in var!");
            return false;
        }
        ArrayList<UUID> participants = new ArrayList<UUID>();
        for (Player p : members) {
            participants.add(p.getUniqueId());
        }
        PartyEvent event = new PartyEvent(leader.getUniqueId(), PartyEvent.EventType.REDOVER, participants);
        event.setKit(kit);
        event.setCurrentRound(1);
        this.activeEvents.put(leader.getUniqueId(), event);
        for (UUID uuid : participants) {
            this.playerEvents.put(uuid, event);
        }
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a74\u00a7lRedover Event'i Ba\u015fl\u0131yor!");
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Kit: \u00a7e" + kit.getDisplayName());
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a771v1 turnuva - Son kalan kazan\u0131r!");
        this.startNextRedoverRound(event);
        return true;
    }

    private void startSplitMatch(PartyEvent event) {
        Player p;
        Location spawn2;
        event.setState(PartyEvent.EventState.STARTING);
        ArenaManager arenaManager = this.plugin.getArenaManager();
        if (arenaManager == null) {
            this.broadcastToEvent(event, "\u00a7cArena sistemi ba\u015flat\u0131lmad\u0131!");
            this.endEvent(event, null);
            return;
        }
        TemplateArena template = arenaManager.findAvailableTemplateArena(event.getKit(), event.getKit().isBuild());
        if (template == null) {
            this.broadcastToEvent(event, "\u00a7cUygun arena bulunamad\u0131!");
            this.endEvent(event, null);
            return;
        }
        List<UUID> team1 = event.getTeam1();
        List<UUID> team2 = event.getTeam2();
        if (team1.isEmpty() || team2.isEmpty()) {
            this.broadcastToEvent(event, "\u00a7cTak\u0131mlar olu\u015fturulamad\u0131!");
            this.endEvent(event, null);
            return;
        }
        Location spawn1 = template.getSpawn1() != null ? template.getSpawn1() : template.getPos1();
        Location location = spawn2 = template.getSpawn2() != null ? template.getSpawn2() : template.getPos2();
        if (spawn1 == null || spawn2 == null) {
            this.broadcastToEvent(event, "\u00a7cArena spawn noktalar\u0131 ayarlanmam\u0131\u015f!");
            this.endEvent(event, null);
            return;
        }
        for (UUID uuid : team1) {
            p = Bukkit.getPlayer((UUID)uuid);
            if (p == null || !p.isOnline()) continue;
            this.preparePlayer(p, spawn1, event.getKit());
        }
        for (UUID uuid : team2) {
            p = Bukkit.getPlayer((UUID)uuid);
            if (p == null || !p.isOnline()) continue;
            this.preparePlayer(p, spawn2, event.getKit());
        }
        this.startCountdown(event);
    }

    private void startFFAMatch(PartyEvent event) {
        event.setState(PartyEvent.EventState.STARTING);
        ArenaManager arenaManager = this.plugin.getArenaManager();
        if (arenaManager == null) {
            this.broadcastToEvent(event, "\u00a7cArena sistemi ba\u015flat\u0131lmad\u0131!");
            this.endEvent(event, null);
            return;
        }
        TemplateArena template = arenaManager.findAvailableTemplateArena(event.getKit(), event.getKit().isBuild());
        if (template == null) {
            this.broadcastToEvent(event, "\u00a7cUygun arena bulunamad\u0131!");
            this.endEvent(event, null);
            return;
        }
        Location center = template.getCenter();
        if (center == null) {
            Location pos1 = template.getPos1();
            Location pos2 = template.getPos2();
            if (pos1 != null && pos2 != null) {
                center = pos1.clone().add(pos2).multiply(0.5);
            }
        }
        if (center == null) {
            this.broadcastToEvent(event, "\u00a7cArena merkezi bulunamad\u0131!");
            this.endEvent(event, null);
            return;
        }
        List<UUID> participants = event.getParticipants();
        double radius = 10.0;
        double angleStep = Math.PI * 2 / (double)participants.size();
        for (int i = 0; i < participants.size(); ++i) {
            UUID uuid = participants.get(i);
            Player p = Bukkit.getPlayer((UUID)uuid);
            if (p == null || !p.isOnline()) continue;
            double angle = angleStep * (double)i;
            Location spawn = center.clone().add(radius * Math.cos(angle), 0.0, radius * Math.sin(angle));
            spawn.setDirection(center.toVector().subtract(spawn.toVector()));
            this.preparePlayer(p, spawn, event.getKit());
        }
        this.startCountdown(event);
    }

    public void startNextRedoverRound(final PartyEvent event) {
        Location spawn2;
        List<UUID> alive = event.getAlive();
        if (alive.size() <= 1) {
            UUID winner = alive.isEmpty() ? null : alive.get(0);
            this.endEvent(event, winner);
            return;
        }
        event.setState(PartyEvent.EventState.STARTING);
        UUID player1 = alive.get(0);
        UUID player2 = alive.get(1);
        event.setCurrentPlayer1(player1);
        event.setCurrentPlayer2(player2);
        final Player p1 = Bukkit.getPlayer((UUID)player1);
        final Player p2 = Bukkit.getPlayer((UUID)player2);
        if (p1 == null || p2 == null || !p1.isOnline() || !p2.isOnline()) {
            if (p1 == null || !p1.isOnline()) {
                event.eliminatePlayer(player1);
            }
            if (p2 == null || !p2.isOnline()) {
                event.eliminatePlayer(player2);
            }
            this.startNextRedoverRound(event);
            return;
        }
        this.broadcastToEvent(event, "\u00a74\u00a7lRound " + event.getCurrentRound() + ": \u00a7c" + p1.getName() + " \u00a77vs \u00a7c" + p2.getName());
        ArenaManager arenaManager = this.plugin.getArenaManager();
        if (arenaManager == null) {
            this.broadcastToEvent(event, "\u00a7cArena sistemi ba\u015flat\u0131lmad\u0131!");
            this.endEvent(event, null);
            return;
        }
        TemplateArena template = arenaManager.findAvailableTemplateArena(event.getKit(), event.getKit().isBuild());
        if (template == null) {
            this.broadcastToEvent(event, "\u00a7cUygun arena bulunamad\u0131!");
            this.endEvent(event, null);
            return;
        }
        Location spawn1 = template.getSpawn1() != null ? template.getSpawn1() : template.getPos1();
        Location location = spawn2 = template.getSpawn2() != null ? template.getSpawn2() : template.getPos2();
        if (spawn1 == null || spawn2 == null) {
            this.broadcastToEvent(event, "\u00a7cArena spawn noktalar\u0131 ayarlanmam\u0131\u015f!");
            this.endEvent(event, null);
            return;
        }
        this.preparePlayer(p1, spawn1, event.getKit());
        this.preparePlayer(p2, spawn2, event.getKit());
        for (UUID uuid : event.getParticipants()) {
            Player spectator;
            if (uuid.equals(player1) || uuid.equals(player2) || (spectator = Bukkit.getPlayer((UUID)uuid)) == null || !spectator.isOnline()) continue;
            spectator.setGameMode(GameMode.SPECTATOR);
            spectator.teleport(spawn1.clone().add(0.0, 5.0, 0.0));
            spectator.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77\u0130zleyici moduna ge\u00e7tin. \u00a7c" + p1.getName() + " \u00a77vs \u00a7c" + p2.getName());
        }
        new BukkitRunnable(){
            int countdown = 5;

            public void run() {
                if (this.countdown > 0) {
                    String message = PartyEventManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7eMa\u00e7 ba\u015fl\u0131yor: \u00a76" + this.countdown;
                    p1.sendMessage(message);
                    p2.sendMessage(message);
                    p1.sendTitle("\u00a76" + this.countdown, "", 0, 20, 10);
                    p2.sendTitle("\u00a76" + this.countdown, "", 0, 20, 10);
                    SoundUtil.playCountdownTick(p1, this.countdown);
                    SoundUtil.playCountdownTick(p2, this.countdown);
                    --this.countdown;
                } else {
                    event.setState(PartyEvent.EventState.IN_PROGRESS);
                    p1.sendMessage(PartyEventManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMa\u00e7 ba\u015flad\u0131!");
                    p2.sendMessage(PartyEventManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMa\u00e7 ba\u015flad\u0131!");
                    p1.sendTitle("\u00a7a\u00a7lFIGHT!", "", 0, 40, 20);
                    p2.sendTitle("\u00a7a\u00a7lFIGHT!", "", 0, 40, 20);
                    SoundUtil.playMatchStart(p1);
                    SoundUtil.playMatchStart(p2);
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 20L);
    }

    private void preparePlayer(Player player, Location spawn, Kit kit) {
        player.getInventory().clear();
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20.0f);
        player.setGameMode(GameMode.SURVIVAL);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.teleport(spawn);
        String kitName = kit.getName();
        PlayerDataManager.PlayerKitData customData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), kitName);
        if (customData != null) {
            player.getInventory().setContents(customData.getInventory());
            player.getInventory().setArmorContents(customData.getArmor());
            player.getInventory().setItemInOffHand(customData.getOffhand());
        } else {
            kit.apply(player);
        }
        String p = customData != null ? customData.getTrimPattern() : kit.getTrimPattern();
        String m = customData != null ? customData.getTrimMaterial() : kit.getTrimMaterial();
        this.plugin.getPlayerListener().applyTrimsToEquippedArmor(player, p, m);
    }

    private void startCountdown(final PartyEvent event) {
        new BukkitRunnable(){
            int countdown = 5;

            public void run() {
                if (this.countdown > 0) {
                    PartyEventManager.this.broadcastToEvent(event, "\u00a7eMa\u00e7 ba\u015fl\u0131yor: \u00a76" + this.countdown);
                    for (UUID uuid : event.getParticipants()) {
                        Player p = Bukkit.getPlayer((UUID)uuid);
                        if (p == null || !p.isOnline()) continue;
                        p.sendTitle("\u00a76" + this.countdown, "", 0, 20, 10);
                        SoundUtil.playCountdownTick(p, this.countdown);
                    }
                    --this.countdown;
                } else {
                    event.setState(PartyEvent.EventState.IN_PROGRESS);
                    PartyEventManager.this.broadcastToEvent(event, "\u00a7a\u00a7lMa\u00e7 ba\u015flad\u0131! FIGHT!");
                    for (UUID uuid : event.getParticipants()) {
                        Player p = Bukkit.getPlayer((UUID)uuid);
                        if (p == null || !p.isOnline()) continue;
                        p.sendTitle("\u00a7a\u00a7lFIGHT!", "", 0, 40, 20);
                        SoundUtil.playMatchStart(p);
                    }
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 20L);
    }

    public void onPlayerDeath(Player player, Player killer) {
        final PartyEvent event = this.getPlayerEvent(player);
        if (event == null) {
            return;
        }
        UUID playerId = player.getUniqueId();
        switch (event.getType()) {
            case FFA: {
                event.eliminatePlayer(playerId);
                player.setGameMode(GameMode.SPECTATOR);
                this.broadcastToEvent(event, "\u00a7c" + player.getName() + " \u00a77elendi! \u00a78(Kalan: " + event.getAliveCount() + ")");
                if (event.getAliveCount() != 1) break;
                UUID winnerId = event.getAlive().get(0);
                this.endEvent(event, winnerId);
                break;
            }
            case REDOVER: {
                event.eliminatePlayer(playerId);
                player.setGameMode(GameMode.SPECTATOR);
                UUID winnerId = player.getUniqueId().equals(event.getCurrentPlayer1()) ? event.getCurrentPlayer2() : event.getCurrentPlayer1();
                Player winnerPlayer = Bukkit.getPlayer((UUID)winnerId);
                String winnerName = winnerPlayer != null ? winnerPlayer.getName() : "Bilinmeyen";
                this.broadcastToEvent(event, "\u00a7a" + winnerName + " \u00a77round " + event.getCurrentRound() + " kazand\u0131!");
                ArrayList<UUID> alive = new ArrayList<UUID>(event.getAlive());
                alive.remove(winnerId);
                alive.add(0, winnerId);
                new BukkitRunnable(){

                    public void run() {
                        event.setCurrentRound(event.getCurrentRound() + 1);
                        PartyEventManager.this.startNextRedoverRound(event);
                    }
                }.runTaskLater((Plugin)this.plugin, 60L);
                break;
            }
            case SPLIT: {
                event.eliminatePlayer(playerId);
                player.setGameMode(GameMode.SPECTATOR);
                List<UUID> team1 = event.getTeam1();
                List<UUID> team2 = event.getTeam2();
                int team1Alive = 0;
                int team2Alive = 0;
                for (UUID uuid : team1) {
                    if (!event.isAlive(uuid)) continue;
                    ++team1Alive;
                }
                for (UUID uuid : team2) {
                    if (!event.isAlive(uuid)) continue;
                    ++team2Alive;
                }
                if (team1Alive == 0) {
                    this.broadcastToEvent(event, "\u00a79\u00a7lTak\u0131m 2 Kazand\u0131!");
                    this.endEvent(event, team2.isEmpty() ? null : team2.get(0));
                    break;
                }
                if (team2Alive == 0) {
                    this.broadcastToEvent(event, "\u00a7c\u00a7lTak\u0131m 1 Kazand\u0131!");
                    this.endEvent(event, team1.isEmpty() ? null : team1.get(0));
                    break;
                }
                this.broadcastToEvent(event, "\u00a7c" + player.getName() + " \u00a77elendi!");
            }
        }
    }

    public void endEvent(final PartyEvent event, UUID winnerId) {
        event.setState(PartyEvent.EventState.FINISHED);
        if (winnerId != null) {
            event.setWinner(winnerId);
            Player winner = Bukkit.getPlayer((UUID)winnerId);
            String winnerName = winner != null ? winner.getName() : "Bilinmeyen";
            this.broadcastToEvent(event, "\u00a7a\u00a7l" + winnerName + " \u00a7akazand\u0131!");
        } else {
            this.broadcastToEvent(event, "\u00a7cEvent sona erdi!");
        }
        new BukkitRunnable(){

            public void run() {
                Location lobbyLoc = PartyEventManager.this.plugin.getPracticeConfig().getLobbyLocation();
                if (lobbyLoc == null) {
                    lobbyLoc = ((World)Bukkit.getWorlds().get(0)).getSpawnLocation();
                }
                for (UUID uuid : event.getParticipants()) {
                    Player p = Bukkit.getPlayer((UUID)uuid);
                    if (p != null && p.isOnline()) {
                        p.teleport(lobbyLoc);
                        p.setGameMode(GameMode.SURVIVAL);
                        p.getInventory().clear();
                        PartyEventManager.this.plugin.getPlayerListener().givePracticeItems(p);
                        PartyEventManager.this.plugin.getScoreboardManager().updateScoreboard(p);
                    }
                    PartyEventManager.this.playerEvents.remove(uuid);
                }
                PartyEventManager.this.activeEvents.remove(event.getPartyLeader());
            }
        }.runTaskLater((Plugin)this.plugin, 60L);
    }

    public PartyEvent getPlayerEvent(Player player) {
        return this.playerEvents.get(player.getUniqueId());
    }

    public boolean isInEvent(Player player) {
        return this.playerEvents.containsKey(player.getUniqueId());
    }

    private void broadcastToEvent(PartyEvent event, String message) {
        String fullMessage = this.plugin.getPracticeConfig().getPrefix() + message;
        for (UUID uuid : event.getParticipants()) {
            Player p = Bukkit.getPlayer((UUID)uuid);
            if (p == null || !p.isOnline()) continue;
            p.sendMessage(fullMessage);
        }
    }

    public PartyEvent getActiveEvent(UUID leaderUUID) {
        return this.activeEvents.get(leaderUUID);
    }
}

