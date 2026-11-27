package me.arzolk.practice.arena;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.arena.ArenaMatchSession;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;

public class GameModeHandler
implements Listener {
    private final PracticePlugin plugin;
    private final Map<UUID, ArenaMatchSession> activeSessions;

    public GameModeHandler(PracticePlugin plugin) {
        this.plugin = plugin;
        this.activeSessions = new HashMap<UUID, ArenaMatchSession>();
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)plugin);
    }

    public void startSession(UUID matchId, UUID player1, UUID player2, ArenaGameMode gameMode) {
        ArenaMatchSession session = new ArenaMatchSession(matchId, player1, player2, gameMode);
        this.activeSessions.put(matchId, session);
    }

    public void endSession(UUID matchId) {
        ArenaMatchSession session = this.activeSessions.remove(matchId);
        if (session != null) {
            for (Location loc : session.getPlacedBlocks()) {
                if (loc.getWorld() == null) continue;
                loc.getBlock().setType(Material.AIR);
            }
        }
    }

    public ArenaMatchSession getSession(UUID matchId) {
        return this.activeSessions.get(matchId);
    }

    public ArenaMatchSession getSessionByPlayer(Player player) {
        for (ArenaMatchSession session : this.activeSessions.values()) {
            if (!session.getPlayer1().equals(player.getUniqueId()) && !session.getPlayer2().equals(player.getUniqueId())) continue;
            return session;
        }
        return null;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        ArenaMatchSession session = this.getSessionByPlayer(player);
        if (session == null || !session.getGameMode().isSumo()) {
            return;
        }
        Location loc = player.getLocation();
        Material below = loc.clone().subtract(0.0, 1.0, 0.0).getBlock().getType();
        if (below == Material.WATER || below == Material.LAVA) {
            UUID opponent = session.getOpponent(player.getUniqueId());
            this.plugin.getMatchManager().endMatch(this.plugin.getMatchManager().getMatchById(session.getMatchId()), opponent);
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player)) {
            return;
        }
        Player attacker = (Player)event.getDamager();
        Player victim = (Player)event.getEntity();
        ArenaMatchSession session = this.getSessionByPlayer(attacker);
        if (session == null || !session.getGameMode().isBoxing()) {
            return;
        }
        session.addHit(attacker.getUniqueId());
        if (session.hasReachedHitLimit(attacker.getUniqueId())) {
            event.setDamage(0.0);
            this.plugin.getMatchManager().endMatch(this.plugin.getMatchManager().getMatchById(session.getMatchId()), attacker.getUniqueId());
        } else {
            event.setDamage(0.0);
            attacker.sendMessage("\u00a7a" + session.getHitCount(attacker.getUniqueId()) + " \u00a77/ 100 hits");
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ArenaMatchSession session = this.getSessionByPlayer(player);
        if (session == null) {
            return;
        }
        if (!session.getGameMode().canPlaceBlocks()) {
            event.setCancelled(true);
            return;
        }
        session.addPlacedBlock(event.getBlock().getLocation());
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        UUID opponent;
        Location opponentBed;
        Player player = event.getPlayer();
        ArenaMatchSession session = this.getSessionByPlayer(player);
        if (session == null) {
            return;
        }
        Location loc = event.getBlock().getLocation();
        if ((session.getGameMode().isBedFight() || session.getGameMode().isFireballFight()) && (opponentBed = session.getBedLocation(opponent = session.getOpponent(player.getUniqueId()))) != null && opponentBed.equals((Object)loc)) {
            session.breakBed(opponent);
            Player opponentPlayer = Bukkit.getPlayer((UUID)opponent);
            if (opponentPlayer != null) {
                opponentPlayer.sendMessage("\u00a7c\u00a7lYATA\u011eIN KIRILDI!");
            }
            player.sendMessage("\u00a7a\u00a7lRAK\u0130B\u0130N YATA\u011eINI KIRDIN!");
            event.setDropItems(false);
            return;
        }
        if (!session.getGameMode().canBreakBlocks() && !session.isPlacedBlock(loc)) {
            event.setCancelled(true);
            return;
        }
        session.removePlacedBlock(loc);
        event.setDropItems(false);
    }
}

