package me.arzolk.practice.spectator;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.match.Match;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class SpectatorManager {
    private final PracticePlugin plugin;
    private final Set<UUID> spectators;
    private final Map<UUID, UUID> spectating;

    public SpectatorManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.spectators = new HashSet<UUID>();
        this.spectating = new HashMap<UUID, UUID>();
    }

    public void addSpectator(Player spectator, Match match) {
        this.spectators.add(spectator.getUniqueId());
        this.spectating.put(spectator.getUniqueId(), match.getMatchId());
        spectator.setGameMode(GameMode.SPECTATOR);
        spectator.setAllowFlight(true);
        spectator.setFlying(true);
        Player player1 = this.plugin.getServer().getPlayer(match.getPlayer1());
        if (player1 != null && player1.isOnline()) {
            spectator.teleport(player1.getLocation());
        }
        for (Player player : this.plugin.getServer().getOnlinePlayers()) {
            if (this.spectators.contains(player.getUniqueId())) continue;
            player.hidePlayer((Plugin)this.plugin, spectator);
        }
        spectator.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Spectator moduna ge\u00e7tin! \u00a7e/spectate leave \u00a77ile \u00e7\u0131kabilirsin.");
    }

    public void removeSpectator(Player spectator) {
        this.spectators.remove(spectator.getUniqueId());
        this.spectating.remove(spectator.getUniqueId());
        spectator.setGameMode(GameMode.ADVENTURE);
        spectator.setAllowFlight(false);
        spectator.setFlying(false);
        for (Player player : this.plugin.getServer().getOnlinePlayers()) {
            player.showPlayer((Plugin)this.plugin, spectator);
        }
        spectator.teleport(((World)this.plugin.getServer().getWorlds().get(0)).getSpawnLocation());
        if (this.plugin.getPlayerListener() != null) {
            this.plugin.getPlayerListener().givePracticeItems(spectator);
        }
        spectator.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Spectator modundan \u00e7\u0131kt\u0131n!");
    }

    public boolean isSpectating(Player player) {
        return this.spectators.contains(player.getUniqueId());
    }

    public Match getSpectatingMatch(Player player) {
        UUID matchId = this.spectating.get(player.getUniqueId());
        if (matchId == null) {
            return null;
        }
        return this.plugin.getMatchManager().getMatchById(matchId);
    }

    public void removeAllSpectators() {
        for (UUID uuid : new HashSet<UUID>(this.spectators)) {
            Player player = this.plugin.getServer().getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;
            this.removeSpectator(player);
        }
    }
}

