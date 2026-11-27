package me.arzolk.practice.listener;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.Arena;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.match.Match;
import org.bukkit.Material;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

public class AdvancedMatchListener
implements Listener {
    private final PracticePlugin plugin;

    public AdvancedMatchListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSumoMove(PlayerMoveEvent event) {
        Material type;
        Player player = event.getPlayer();
        Match match = this.plugin.getMatchManager().getMatch(player);
        if (match == null || match.getState() != Match.MatchState.IN_PROGRESS) {
            return;
        }
        Arena arena = match.getArena();
        if (arena.getGameMode() != null && arena.getGameMode().getType() == ArenaGameMode.GameModeType.SUMO && ((type = player.getLocation().getBlock().getType()) == Material.WATER || type == Material.LAVA)) {
            this.plugin.getMatchManager().handleDeath(player);
            player.sendMessage("\u00a7cSuya d\u00fc\u015ft\u00fcn!");
        }
    }

    @EventHandler
    public void onBoxingDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) {
            return;
        }
        Player damager = (Player)event.getDamager();
        Match match = this.plugin.getMatchManager().getMatch(damager);
        if (match == null || match.getState() != Match.MatchState.IN_PROGRESS) {
            return;
        }
        Arena arena = match.getArena();
        if (arena.getGameMode() != null && arena.getGameMode().getType() == ArenaGameMode.GameModeType.BOXING) {
            event.setDamage(0.0);
            this.plugin.getMatchManager().handleHit(damager, (Player)event.getEntity());
        }
    }

    @EventHandler
    public void onTheBridgePortal(PlayerMoveEvent event) {
        Material type;
        Player player = event.getPlayer();
        Match match = this.plugin.getMatchManager().getMatch(player);
        if (match == null || match.getState() != Match.MatchState.IN_PROGRESS) {
            return;
        }
        Arena arena = match.getArena();
        if (!(arena.getGameMode() == null || arena.getGameMode().getType() != ArenaGameMode.GameModeType.THEBRIDGE && arena.getGameMode().getType() != ArenaGameMode.GameModeType.PEARLFIGHT || (type = player.getLocation().getBlock().getType()) != Material.END_PORTAL && type != Material.NETHER_PORTAL)) {
            this.plugin.getMatchManager().handleGoal(match, player);
        }
    }

    @EventHandler
    public void onFireballLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Fireball)) {
            return;
        }
        Fireball fireball = (Fireball)event.getEntity();
        if (!(fireball.getShooter() instanceof Player)) {
            return;
        }
        Player player = (Player)fireball.getShooter();
        Match match = this.plugin.getMatchManager().getMatch(player);
        if (match == null) {
            return;
        }
        Arena arena = match.getArena();
        if (arena.getGameMode() != null && arena.getGameMode().getType() == ArenaGameMode.GameModeType.BEDFIGHT) {
            Vector velocity = player.getEyeLocation().getDirection().multiply(1.5);
            fireball.setVelocity(velocity);
        }
    }
}

