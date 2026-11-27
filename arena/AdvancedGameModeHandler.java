package me.arzolk.practice.arena;

import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaMatchSession;
import me.arzolk.practice.arena.GameModeHandler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

public class AdvancedGameModeHandler
implements Listener {
    private final PracticePlugin plugin;
    private final GameModeHandler baseModeHandler;

    public AdvancedGameModeHandler(PracticePlugin plugin, GameModeHandler baseModeHandler) {
        this.plugin = plugin;
        this.baseModeHandler = baseModeHandler;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)plugin);
    }

    public void handlePortalJump(Player player, Location portalLocation) {
        ArenaMatchSession session = this.baseModeHandler.getSessionByPlayer(player);
        if (session == null || !session.getGameMode().isTheBridge()) {
            return;
        }
        session.addScore(player.getUniqueId(), 1);
        int score = session.getScore(player.getUniqueId());
        player.sendMessage("\u00a7a\u00a7lGOL! \u00a7e" + score + " \u00a77/ 5");
        UUID opponent = session.getOpponent(player.getUniqueId());
        Player opponentPlayer = Bukkit.getPlayer((UUID)opponent);
        if (opponentPlayer != null) {
            opponentPlayer.sendMessage("\u00a7c\u00a7l" + player.getName() + " GOL ATTI! \u00a77(" + score + "/5)");
        }
        if (score >= 5) {
            this.plugin.getMatchManager().endMatch(this.plugin.getMatchManager().getMatchById(session.getMatchId()), player.getUniqueId());
        } else {
            this.respawnTheBridgePlayers(session);
        }
    }

    private void respawnTheBridgePlayers(ArenaMatchSession session) {
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            Player p1 = Bukkit.getPlayer((UUID)session.getPlayer1());
            Player p2 = Bukkit.getPlayer((UUID)session.getPlayer2());
            if (p1 != null) {
                p1.sendMessage("\u00a7eRespawning...");
            }
            if (p2 != null) {
                p2.sendMessage("\u00a7eRespawning...");
            }
        }, 60L);
    }

    public void handlePlayerFall(Player player) {
        ArenaMatchSession session = this.baseModeHandler.getSessionByPlayer(player);
        if (session == null || !session.getGameMode().isPearlFight()) {
            return;
        }
        UUID opponent = session.getOpponent(player.getUniqueId());
        session.addScore(opponent, 1);
        int opponentScore = session.getScore(opponent);
        Player opponentPlayer = Bukkit.getPlayer((UUID)opponent);
        player.sendMessage("\u00a7c\u00a7lD\u00dc\u015eT\u00dcN! \u00a77Rakip: \u00a7e" + opponentScore + " \u00a77/ 5");
        if (opponentPlayer != null) {
            opponentPlayer.sendMessage("\u00a7a\u00a7lSKOR! \u00a7e" + opponentScore + " \u00a77/ 5");
        }
        if (opponentScore >= 5) {
            this.plugin.getMatchManager().endMatch(this.plugin.getMatchManager().getMatchById(session.getMatchId()), opponent);
        } else {
            this.respawnPearlFightPlayer(player, session);
        }
    }

    private void respawnPearlFightPlayer(Player player, ArenaMatchSession session) {
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> player.sendMessage("\u00a7aRespawning..."), 20L);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ArenaMatchSession session = this.baseModeHandler.getSessionByPlayer(player);
        if (session == null || !session.getGameMode().isFireballFight()) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.FIRE_CHARGE) {
            return;
        }
        if (event.getAction().name().contains("RIGHT")) {
            event.setCancelled(true);
            Fireball fireball = (Fireball)player.launchProjectile(Fireball.class);
            fireball.setYield(0.0f);
            fireball.setIsIncendiary(false);
            fireball.setVelocity(player.getLocation().getDirection().multiply(2));
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GHAST_SHOOT, 1.0f, 1.0f);
            if (item.getAmount() > 1) {
                item.setAmount(item.getAmount() - 1);
            } else {
                player.getInventory().remove(item);
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Fireball)) {
            return;
        }
        if (!(event.getEntity().getShooter() instanceof Player)) {
            return;
        }
        Player shooter = (Player)event.getEntity().getShooter();
        ArenaMatchSession session = this.baseModeHandler.getSessionByPlayer(shooter);
        if (session == null || !session.getGameMode().isFireballFight()) {
            return;
        }
        Fireball fireball = (Fireball)event.getEntity();
        Location hitLoc = fireball.getLocation();
        for (Entity nearby : fireball.getNearbyEntities(4.0, 4.0, 4.0)) {
            if (!(nearby instanceof Player)) continue;
            Player victim = (Player)nearby;
            Vector direction = victim.getLocation().toVector().subtract(hitLoc.toVector()).normalize();
            direction.setY(Math.max(direction.getY(), 0.5));
            victim.setVelocity(direction.multiply(1.5));
            victim.playSound(victim.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.2f);
        }
        hitLoc.getWorld().spawnParticle(Particle.EXPLOSION, hitLoc, 1);
        hitLoc.getWorld().playSound(hitLoc, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 1.0f);
    }
}

