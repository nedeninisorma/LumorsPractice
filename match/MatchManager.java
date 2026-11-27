package me.arzolk.practice.match;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.Arena;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.arena.ArenaManager;
import me.arzolk.practice.arena.ArenaMatchSession;
import me.arzolk.practice.arena.MatchArena;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.match.Match;
import me.arzolk.practice.gui.SettingsGUI;
import me.arzolk.practice.util.ItemUtil;
import me.arzolk.practice.util.KitPopularityUtil;
import me.arzolk.practice.util.SoundUtil;
import me.arzolk.practice.util.TitleAnimationUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class MatchManager {
    private final PracticePlugin plugin;
    private final Map<UUID, Match> playerMatches;
    private final Map<UUID, Match> matches;

    public MatchManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.playerMatches = new HashMap<UUID, Match>();
        this.matches = new HashMap<UUID, Match>();
    }

    public Collection<Match> getActiveMatches() {
        return this.matches.values();
    }

    public void startMatch(Player player1, Player player2, Kit kit, boolean ranked) {
        ArenaManager arenaManager = this.plugin.getArenaManager();
        if (arenaManager == null) {
            player1.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cArena sistemi başlatılamadı!");
            player2.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cArena sistemi başlatılamadı!");
            return;
        }
        TemplateArena template = arenaManager.findAvailableTemplateArena(kit, kit.isBuild());
        if (template == null) {
            player1.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cBu kit için uygun bir arena bulunamadı: " + kit.getName());
            player2.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cBu kit için uygun bir arena bulunamadı: " + kit.getName());
            return;
        }

        player1.sendTitle("§6§lMAÇ BULUNDU!", "§eArena hazırlanıyor...", 10, 80, 10);
        player2.sendTitle("§6§lMAÇ BULUNDU!", "§eArena hazırlanıyor...", 10, 80, 10);
        player1.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 1));
        player2.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 1));
        SoundUtil.playMatchEnter(player1);
        SoundUtil.playMatchEnter(player2);

        Match match = new Match(player1.getUniqueId(), player2.getUniqueId(), kit, ranked);
        this.matches.put(match.getMatchId(), match);
        this.playerMatches.put(player1.getUniqueId(), match);
        this.playerMatches.put(player2.getUniqueId(), match);

        MatchArena matchArena = arenaManager.createMatchArena(template, match);
        if (matchArena == null) {
            player1.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cMaç arenası oluşturulamadı!");
            player2.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cMaç arenası oluşturulamadı!");
            this.playerMatches.remove(player1.getUniqueId());
            this.playerMatches.remove(player2.getUniqueId());
            this.matches.remove(match.getMatchId());
            return;
        }
        match.setArena(matchArena);
        match.setPlayer1Spawn(matchArena.getSpawn1());
        match.setPlayer2Spawn(matchArena.getSpawn2());

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (match.hasEnded()) return;
            if (player1.isOnline()) this.preparePlayer(player1, match.getPlayer1Spawn(), kit);
            if (player2.isOnline()) this.preparePlayer(player2, match.getPlayer2Spawn(), kit);
        }, 80L);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (match.hasEnded()) return;
            player1.removePotionEffect(PotionEffectType.DARKNESS);
            player2.removePotionEffect(PotionEffectType.DARKNESS);
            player1.resetTitle();
            player2.resetTitle();
            this.startCountdown(match, player1, player2);
        }, 90L);

        if (!ranked) {
            KitPopularityUtil.incrementKitPlayCount(this.plugin, kit.getName());
        }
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
        if (kitName.equalsIgnoreCase("crystal")) {
            int activeLayout = this.plugin.getPlayerDataManager().getActiveCrystalLayout(player.getUniqueId());
            if (activeLayout <= 0) activeLayout = 1;
            kitName = "crystal_" + activeLayout;
        }
        PlayerDataManager.PlayerKitData customData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), kitName);
        if (customData != null) {
            ItemStack[] customInv = customData.getInventory();
            for (int i = 0; i < customInv.length; ++i) {
                if (customInv[i] == null || customInv[i].getType() != Material.ARMOR_STAND && customInv[i].getType() != Material.ITEM_FRAME) continue;
                customInv[i] = null;
            }
            player.getInventory().setContents(customInv);
            ItemStack[] customArmor = customData.getArmor();
            for (int i = 0; i < customArmor.length; ++i) {
                if (customArmor[i] == null || customArmor[i].getType() != Material.ARMOR_STAND && customArmor[i].getType() != Material.ITEM_FRAME) continue;
                customArmor[i] = null;
            }
            player.getInventory().setArmorContents(customArmor);
            ItemStack customOffhand = customData.getOffhand();
            if (customOffhand != null && (customOffhand.getType() == Material.ARMOR_STAND || customOffhand.getType() == Material.ITEM_FRAME)) {
                customOffhand = null;
            }
            player.getInventory().setItemInOffHand(customOffhand);
            this.plugin.getLogger().info("Applied custom kit for " + player.getName() + ": " + kitName);
        } else {
            kit.apply(player);
            this.plugin.getLogger().info("Applied base kit for " + player.getName() + ": " + kitName);
        }
        String p = customData != null ? customData.getTrimPattern() : kit.getTrimPattern();
        String m = customData != null ? customData.getTrimMaterial() : kit.getTrimMaterial();
        this.plugin.getPlayerListener().applyTrimsToEquippedArmor(player, p, m);
    }

    public void handleDeath(final Player victim) {
        final Match match = this.getMatch(victim);
        if (match == null || match.getState() != Match.MatchState.IN_PROGRESS || match.isDrawHandled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (match.getLastDeathTime() == -1L) {
            match.setLastDeathTime(now);
            new BukkitRunnable(){

                public void run() {
                    if (match.isDrawHandled()) {
                        return;
                    }
                    MatchManager.this.processFinalDeath(victim, match);
                }
            }.runTaskLater((Plugin)this.plugin, 2L);
        } else if (now - match.getLastDeathTime() < 200L) {
            match.setDrawHandled(true);
            this.handleDraw(match);
        } else {
            this.processFinalDeath(victim, match);
        }
    }

    private void processFinalDeath(Player victim, Match match) {
        if (match.getState() != Match.MatchState.IN_PROGRESS || match.isDrawHandled()) {
            return;
        }
        UUID winnerUuid = match.getOpponent(victim.getUniqueId());
        Player winner = Bukkit.getPlayer(winnerUuid);
        MatchArena matchArena = (MatchArena)match.getArena();
        TemplateArena template = matchArena.getTemplate();
        int totalRounds = template.getRounds();

        if (template.getGameMode() != null && template.getGameMode().getType() == ArenaGameMode.GameModeType.BEDFIGHT) {
            int victimNum = match.isPlayer1(victim) ? 1 : 2;
            if (!match.isBedBroken(victimNum)) {
                victim.sendMessage("§eÖldün ama yatağın hala duruyor! Yeniden doğuyorsun...");
                this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> { if (!match.hasEnded() && victim.isOnline()) this.preparePlayer(victim, victimNum == 1 ? match.getPlayer1Spawn() : match.getPlayer2Spawn(), match.getKit()); }, 40L);
                match.setLastDeathTime(-1L);
                return;
            }
        }

        // Add round win and check for match end
        match.addRoundWin(winnerUuid);
        int winnerRoundsCount = match.getRoundWins(winnerUuid);
        int majorityWins = (totalRounds / 2) + 1;

        if (winnerRoundsCount >= majorityWins || totalRounds <= 1 || match.getCurrentRound() >= totalRounds) {
            // Match finished
            if (winner != null) executeKillEffect(winner, victim);
            this.endMatch(match, winnerUuid);
        } else {
            // Next round
            match.nextRound();
            match.setLastDeathTime(-1L);
            
            String roundMsg = "§6§lROUND §e§l" + match.getCurrentRound();
            if (winner != null) {
                winner.sendTitle(roundMsg, "§aRoundu kazandın!", 10, 40, 10);
                SoundUtil.playSuccess(winner);
            }
            victim.sendTitle(roundMsg, "§cRoundu kaybettin!", 10, 40, 10);
            SoundUtil.playFail(victim);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Player p1 = Bukkit.getPlayer(match.getPlayer1());
                Player p2 = Bukkit.getPlayer(match.getPlayer2());
                if (match.hasEnded()) return;
                if (p1 != null) this.preparePlayer(p1, match.getPlayer1Spawn(), match.getKit());
                if (p2 != null) this.preparePlayer(p2, match.getPlayer2Spawn(), match.getKit());
                this.startCountdown(match, p1, p2);
            }, 60L);
        }
    }

    private void handleDraw(final Match match) {
        final Player p1 = Bukkit.getPlayer((UUID)match.getPlayer1());
        final Player p2 = Bukkit.getPlayer((UUID)match.getPlayer2());
        String title = "\u00a7e\u00a7lBERABERE!";
        String subtitle = "\u00a77Ma\u00e7 tekrar ba\u015fl\u0131yor...";
        if (p1 != null) {
            p1.sendTitle(title, subtitle, 10, 40, 10);
        }
        if (p2 != null) {
            p2.sendTitle(title, subtitle, 10, 40, 10);
        }
        match.getArena().rollbackArena(match);
        match.clearBlockChanges();
        new BukkitRunnable(){

            public void run() {
                if (match.hasEnded()) return;
                if (p1 == null || !p1.isOnline() || p2 == null || !p2.isOnline()) {
                    MatchManager.this.endMatch(match, null);
                    return;
                }
                match.setLastDeathTime(-1L);
                match.setDrawHandled(false);
                match.setState(Match.MatchState.STARTING);
                MatchManager.this.preparePlayer(p1, match.getPlayer1Spawn(), match.getKit());
                MatchManager.this.preparePlayer(p2, match.getPlayer2Spawn(), match.getKit());
                MatchManager.this.startCountdown(match, p1, p2);
            }
        }.runTaskLater((Plugin)this.plugin, 60L);
    }
    
    public void executeKillEffect(Player killer, Player victim) {
        SettingsGUI.PlayerSettings settings = SettingsGUI.getInstance().getSettings(killer);
        SettingsGUI.KillEffect effect = settings.getKillEffect();
        Location loc = victim.getLocation();
        
        switch (effect) {
            case LIGHTNING:
                loc.getWorld().strikeLightningEffect(loc);
                SoundUtil.playLightning(loc);
                break;
            case DISCO:
                new BukkitRunnable() {
                    int ticks = 0;
                    @Override
                    public void run() {
                        if (ticks >= 20) { this.cancel(); return; }
                        for (int i = 0; i < 5; i++) {
                            loc.getWorld().spawnParticle(org.bukkit.Particle.DUST, loc.clone().add(Math.random()-0.5, Math.random()*2, Math.random()-0.5), 1, new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB((int)(Math.random()*255), (int)(Math.random()*255), (int)(Math.random()*255)), 1));
                        }
                        if (ticks % 4 == 0) SoundUtil.playNote(loc);
                        ticks++;
                    }
                }.runTaskTimer(plugin, 0L, 2L);
                break;
            case NETHERITE:
                org.bukkit.entity.FallingBlock block = loc.getWorld().spawnFallingBlock(loc.clone().add(0, 5, 0), Bukkit.createBlockData(Material.NETHERITE_BLOCK));
                block.setDropItem(false);
                block.setHurtEntities(false);
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (block.isDead() || block.isOnGround()) {
                            this.cancel();
                            Location landLoc = block.getLocation().getBlock().getLocation().add(0.5, 0, 0.5);
                            landLoc.getBlock().setType(Material.NETHERITE_BLOCK);
                            org.bukkit.entity.ArmorStand as = landLoc.getWorld().spawn(landLoc.clone().add(0, 1, 0), org.bukkit.entity.ArmorStand.class);
                            as.setVisible(false);
                            as.setGravity(false);
                            as.setCustomNameVisible(true);
                            as.setCustomName("\u00a78\u00a7l" + victim.getName() + " \u00a7c\u2620"); // Skull emoji
                            as.setSmall(true);
                            as.setMarker(true);
                            SoundUtil.playNetherite(landLoc);
                            
                            new BukkitRunnable() {
                                @Override
                                public void run() {
                                    as.remove();
                                    landLoc.getBlock().setType(Material.AIR);
                                }
                            }.runTaskLater(plugin, 100L);
                        }
                    }
                }.runTaskTimer(plugin, 0L, 5L);
                break;
            case FIRE:
                new BukkitRunnable() {
                    int ticks = 0;
                    @Override
                    public void run() {
                        if (ticks >= 20) { this.cancel(); return; }
                        loc.getWorld().spawnParticle(org.bukkit.Particle.FLAME, loc.clone().add(Math.random()-0.5, Math.random()*2, Math.random()-0.5), 5, 0.1, 0.1, 0.1, 0.05);
                        if (ticks % 5 == 0) SoundUtil.playFire(loc);
                        ticks++;
                    }
                }.runTaskTimer(plugin, 0L, 2L);
                break;
            case HEARTS:
                new BukkitRunnable() {
                    int ticks = 0;
                    @Override
                    public void run() {
                        if (ticks >= 15) { this.cancel(); return; }
                        loc.getWorld().spawnParticle(org.bukkit.Particle.HEART, loc.clone().add(Math.random()-0.5, 1.5 + Math.random(), Math.random()-0.5), 1, 0.2, 0.2, 0.2, 0);
                        ticks++;
                    }
                }.runTaskTimer(plugin, 0L, 3L);
                break;
            case SMOKE:
                loc.getWorld().spawnParticle(org.bukkit.Particle.LARGE_SMOKE, loc.clone().add(0, 1, 0), 50, 0.5, 1, 0.5, 0.1);
                SoundUtil.playExplode(loc);
                break;
            default: break;
        }
    }

    private void startCountdown(final Match match, final Player player1, final Player player2) {
        new BukkitRunnable(){
            int countdown = 5;

            public void run() {
                if (match.hasEnded() || player1 == null || player2 == null || !player1.isOnline() || !player2.isOnline()) {
                    MatchManager.this.cancelMatch(match, null);
                    this.cancel();
                    return;
                }
                if (this.countdown > 0) {
                    String message = MatchManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7eMa\u00e7 ba\u015fl\u0131yor: \u00a76" + this.countdown;
                    player1.sendMessage(message);
                    player2.sendMessage(message);
                    player1.sendTitle("\u00a76" + this.countdown, "", 0, 20, 10);
                    player2.sendTitle("\u00a76" + this.countdown, "", 0, 20, 10);
                    SoundUtil.playCountdownTick(player1, this.countdown);
                    SoundUtil.playCountdownTick(player2, this.countdown);
                    --this.countdown;
                } else {
                    ArenaGameMode gamemode;
                    MatchArena matchArena;
                    Arena arena;
                    match.setState(Match.MatchState.IN_PROGRESS);
                    player1.sendTitle("§a§lDÖVÜŞ!", "", 0, 40, 20);
                    player2.sendTitle("§a§lDÖVÜŞ!", "", 0, 40, 20);
                    SoundUtil.playMatchStart(player1);
                    SoundUtil.playMatchStart(player2);
                    if (MatchManager.this.plugin.getAutoPotionCommand() != null) {
                        arena = match.getArena();
                        if (arena instanceof MatchArena && (matchArena = (MatchArena)arena).getTemplate() != null) {
                            String arenaName = matchArena.getTemplate().getName();
                            MatchManager.this.plugin.getAutoPotionCommand().applyArenaPotion(player1, arenaName);
                            MatchManager.this.plugin.getAutoPotionCommand().applyArenaPotion(player2, arenaName);
                        }
                        MatchManager.this.plugin.getAutoPotionCommand().applyAutoPotion(player1, match.getKit().getName());
                        MatchManager.this.plugin.getAutoPotionCommand().applyAutoPotion(player2, match.getKit().getName());
                    }
                    MatchManager.this.plugin.getScoreboardManager().updateScoreboard(player1);
                    MatchManager.this.plugin.getScoreboardManager().updateScoreboard(player2);
                    MatchManager.this.plugin.setPlayerNameColor(player1, "\u00a7a", player1, player2);
                    MatchManager.this.plugin.setPlayerNameColor(player2, "\u00a7c", player1);
                    MatchManager.this.plugin.setPlayerNameColor(player2, "\u00a7a", player2);
                    MatchManager.this.plugin.setPlayerNameColor(player1, "\u00a7c", player2);
                    arena = match.getArena();
                    if (arena instanceof MatchArena && (matchArena = (MatchArena)arena).getTemplate() != null && (gamemode = matchArena.getTemplate().getGameMode()) != null && gamemode.getType() != ArenaGameMode.GameModeType.NORMAL) {
                        ArenaMatchSession session = new ArenaMatchSession(match, gamemode);
                        match.setGameSession(session);
                        MatchManager.this.plugin.getLogger().info("Started game mode session (restart): " + String.valueOf((Object)gamemode.getType()));
                    }
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 20L);
    }

    public void handleGoal(Match match, Player player) {
        if (match.getState() != Match.MatchState.IN_PROGRESS) {
            return;
        }
        match.addScore(player.getUniqueId());
        int score = match.getPlayerScore(player.getUniqueId());
        Bukkit.broadcastMessage((String)("\u00a7b\u00a7lGOAL \u00a78\u00bb \u00a7f" + player.getName() + " \u00a7eskore ula\u015ft\u0131! (" + score + "/5)"));
        if (score >= 5) {
            this.endMatch(match, player.getUniqueId());
        } else {
            Player p1 = Bukkit.getPlayer((UUID)match.getPlayer1());
            Player p2 = Bukkit.getPlayer((UUID)match.getPlayer2());
            if (p1 != null) {
                this.preparePlayer(p1, match.getPlayer1Spawn(), match.getKit());
            }
            if (p2 != null) {
                this.preparePlayer(p2, match.getPlayer2Spawn(), match.getKit());
            }
        }
    }

    public void handleHit(Player damager, Player victim) {
        Match match = this.getMatch(damager);
        if (match == null || match.getState() != Match.MatchState.IN_PROGRESS) {
            return;
        }
        match.addHit(damager.getUniqueId());
        int hits = match.getPlayerHits(damager.getUniqueId());
        if (match.getKit().getGameMode() != null && match.getKit().getGameMode().getType() == ArenaGameMode.GameModeType.BOXING && hits >= 100) {
            this.endMatch(match, damager.getUniqueId());
        }
    }

    public void endMatch(final Match match, UUID winner) {
        if (match.hasEnded()) return;
        if (winner == null) {
            this.cancelMatch(match, null);
            return;
        }
        match.setWinner(winner);
        final Player winnerPlayer = Bukkit.getPlayer((UUID)winner);
        UUID loser = match.getOpponent(winner);
        final Player loserPlayer = Bukkit.getPlayer((UUID)loser);
        String subtitle = "";
        TemplateArena template = ((MatchArena)match.getArena()).getTemplate();
        if (template.getRounds() > 1) {
            int winnerScore = match.getRoundWins(winner);
            int loserScore = match.getRoundWins(loser);
            subtitle = "&aSen: &7" + winnerScore + " &8- &cRakip: &7" + loserScore;
        }

        if (winnerPlayer != null && winnerPlayer.isOnline()) {
            TitleAnimationUtil.startAnimation(this.plugin, winnerPlayer,
                TitleAnimationUtil.WIN_FRAMES, subtitle, 5L);
            winnerPlayer.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§aMaçı kazandın!");
            SoundUtil.playMatchWin(winnerPlayer);
            this.plugin.getPlayerDataManager().addCoins(winner, 5);
        }
        
        if (loserPlayer != null && loserPlayer.isOnline()) {
            String lSubtitle = "";
             if (template.getRounds() > 1) {
                int winnerScore = match.getRoundWins(winner);
                int loserScore = match.getRoundWins(loser);
                lSubtitle = "&aSen: &7" + loserScore + " &8- &cRakip: &7" + winnerScore;
            }
            TitleAnimationUtil.startAnimation(this.plugin, loserPlayer,
                TitleAnimationUtil.LOSS_FRAMES, lSubtitle, 8L);
            loserPlayer.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cMaçı kaybettin!");
            SoundUtil.playMatchLose(loserPlayer);
            loserPlayer.setGameMode(GameMode.SPECTATOR);
            loserPlayer.setAllowFlight(true);
            loserPlayer.setFlying(true);
        }
        String kitName = match.getKit().getName();
        if (match.isRanked()) {
            this.plugin.getPlayerDataManager().addWin(winner);
            this.plugin.getPlayerDataManager().addLoss(loser);
        } else {
            this.plugin.getPlayerDataManager().addUnrankedWin(winner);
            this.plugin.getPlayerDataManager().addUnrankedLoss(loser);
        }
        this.plugin.getPlayerDataManager().addKitDailyWin(winner, kitName);
        this.plugin.getPlayerDataManager().addKitDailyLoss(loser, kitName);
        this.plugin.getPlayerDataManager().addKitWin(winner, kitName);
        this.plugin.getPlayerDataManager().addKitLoss(loser, kitName);
        this.plugin.getPlayerDataManager().setLastKitName(winner, kitName);
        this.plugin.getPlayerDataManager().setLastMatchRanked(winner, match.isRanked());
        this.plugin.getPlayerDataManager().setLastKitName(loser, kitName);
        this.plugin.getPlayerDataManager().setLastMatchRanked(loser, match.isRanked());
        if (winnerPlayer == null || winnerPlayer.isOnline()) {
            // empty if block
        }
        this.plugin.getPlayerMatchHistory().addMatch(winner, loser, match.getKit(), match.isRanked());
        if (loserPlayer != null && loserPlayer.isOnline()) {
            loserPlayer.getInventory().clear();
            loserPlayer.getInventory().setItem(4, ItemUtil.getPlayAgainItem(match.getKit()));
        }
        if (winnerPlayer != null && winnerPlayer.isOnline()) {
            this.plugin.getScoreboardManager().showPostMatchScoreboard(winnerPlayer, match);
        }
        if (loserPlayer != null && loserPlayer.isOnline()) {
            this.plugin.getScoreboardManager().showPostMatchScoreboard(loserPlayer, match);
        }
        new BukkitRunnable(){

            public void run() {
                Location lobbyLoc = MatchManager.this.plugin.getPracticeConfig().getLobbyLocation();
                if (lobbyLoc == null) {
                    lobbyLoc = ((World)Bukkit.getWorlds().get(0)).getSpawnLocation();
                }
                if (winnerPlayer != null && winnerPlayer.isOnline()) {
                    TitleAnimationUtil.stopAnimation(winnerPlayer);
                    winnerPlayer.teleport(lobbyLoc);
                    winnerPlayer.getInventory().clear();
                    winnerPlayer.setGameMode(GameMode.SURVIVAL);
                    winnerPlayer.setHealth(winnerPlayer.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
                    winnerPlayer.setFoodLevel(20);
                    winnerPlayer.setSaturation(5.0f);
                    winnerPlayer.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 300, 0, false, false));
                    MatchManager.this.plugin.getPlayerListener().givePracticeItems(winnerPlayer);
                    MatchManager.this.plugin.getScoreboardManager().updateScoreboard(winnerPlayer);
                    MatchManager.this.plugin.resetPlayerNameColor(winnerPlayer);
                    if (MatchManager.this.plugin.getNPCManager() != null) {
                        MatchManager.this.plugin.getNPCManager().createNPCForPlayer(winnerPlayer);
                    }
                }
                if (loserPlayer != null && loserPlayer.isOnline()) {
                    TitleAnimationUtil.stopAnimation(loserPlayer);
                    loserPlayer.teleport(lobbyLoc);
                    loserPlayer.getInventory().clear();
                    loserPlayer.setGameMode(GameMode.SURVIVAL);
                    loserPlayer.setAllowFlight(false);
                    loserPlayer.setFlying(false);
                    loserPlayer.setHealth(loserPlayer.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
                    loserPlayer.setFoodLevel(20);
                    loserPlayer.setSaturation(5.0f);
                    loserPlayer.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 300, 0, false, false));
                    MatchManager.this.plugin.getPlayerListener().givePracticeItems(loserPlayer);
                    MatchManager.this.plugin.getScoreboardManager().updateScoreboard(loserPlayer);
                    MatchManager.this.plugin.resetPlayerNameColor(loserPlayer);
                    if (MatchManager.this.plugin.getNPCManager() != null) {
                        MatchManager.this.plugin.getNPCManager().createNPCForPlayer(loserPlayer);
                    }
                }
                if (MatchManager.this.plugin.getArenaManager() != null) {
                    MatchManager.this.plugin.getArenaManager().removeMatchArena(match.getMatchId());
                }
                if (match.getGameSession() != null) {
                    match.setGameSession(null);
                    MatchManager.this.plugin.getLogger().info("Cleaned up game mode session for match: " + String.valueOf(match.getMatchId()));
                }
            }
        }.runTaskLater((Plugin)this.plugin, 70L);
        if (this.plugin.getTournamentManager() != null) {
            this.plugin.getTournamentManager().onMatchEnd(match, winner);
        }
        this.playerMatches.remove(winner);
        this.playerMatches.remove(loser);
        this.matches.remove(match.getMatchId());
    }

    private void givePracticeItemsWithPlayAgain(Player player, Match match) {
        this.plugin.getPlayerListener().givePracticeItems(player);
        ItemStack playAgainItem = ItemUtil.getPlayAgainItem(match.getKit());
        PlayerInventory inv = player.getInventory();
        int slot = 8;
        if (inv.getItem(8) != null) {
            for (int i = 0; i < 9; ++i) {
                if (inv.getItem(i) != null) continue;
                slot = i;
                break;
            }
        }
        inv.setItem(slot, playAgainItem);
        player.updateInventory();
    }

    private ItemStack createRematchItem(Match match) {
        ItemStack item = new ItemStack(Material.EMERALD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7a\u00a7lRematch");
            meta.setLore(Arrays.asList("\u00a77Son ma\u00e7\u0131na tekrar gir", "\u00a77Kit: " + match.getKit().getDisplayName(), "\u00a77Mod: " + (match.isRanked() ? "\u00a7cRanked" : "\u00a7aUnranked"), "", "\u00a7eSa\u011f t\u0131kla ve rematch yap!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public void startDuoMatch(final Player p1, final Player p2, final Player p3, final Player p4, Kit kit, boolean ranked) {
        ArenaManager arenaManager = this.plugin.getArenaManager();
        if (arenaManager == null) {
            p1.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cArena sistemi başlatılamadı!");
            return;
        }
        TemplateArena template = arenaManager.findAvailableTemplateArena(kit, kit.isBuild());
        if (template == null) {
            p1.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cKullanılabilir arena bulunamadı!");
            return;
        }
        this.preparePlayer(p1, template.getSpawn1() != null ? template.getSpawn1() : template.getPos1(), kit);
        this.preparePlayer(p2, template.getSpawn1() != null ? template.getSpawn1() : template.getPos1(), kit);
        this.preparePlayer(p3, template.getSpawn2() != null ? template.getSpawn2() : template.getPos2(), kit);
        this.preparePlayer(p4, template.getSpawn2() != null ? template.getSpawn2() : template.getPos2(), kit);
        new BukkitRunnable(){
            int countdown = 5;

            public void run() {
                if (this.countdown > 0) {
                    String message = MatchManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7eMa\u00e7 ba\u015fl\u0131yor: \u00a76" + this.countdown;
                    p1.sendMessage(message);
                    p2.sendMessage(message);
                    p3.sendMessage(message);
                    p4.sendMessage(message);
                    --this.countdown;
                } else {
                    p1.sendMessage(MatchManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMa\u00e7 ba\u015flad\u0131!");
                    p2.sendMessage(MatchManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMa\u00e7 ba\u015flad\u0131!");
                    p3.sendMessage(MatchManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMa\u00e7 ba\u015flad\u0131!");
                    p4.sendMessage(MatchManager.this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMa\u00e7 ba\u015flad\u0131!");
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 20L);
    }

    public void rematch(Player player1, Player player2, Kit kit, boolean ranked) {
        this.startMatch(player1, player2, kit, ranked);
    }

    public Match getMatch(Player player) {
        return this.playerMatches.get(player.getUniqueId());
    }

    public Match getMatchById(UUID matchId) {
        return this.matches.get(matchId);
    }

    public int getPlayersInKitMatches(String kitName) {
        int count = 0;
        for (Match match : this.matches.values()) {
            if (!match.getKit().getName().equalsIgnoreCase(kitName) || match.getState() != Match.MatchState.IN_PROGRESS) continue;
            count += 2;
        }
        return count;
    }

    public int getActiveMatchCount() {
        return this.matches.size();
    }

    public int getActiveMatchCountForKit(String kitName) {
        int count = 0;
        for (Match match : this.matches.values()) {
            if (match.getKit() == null || !match.getKit().getName().equalsIgnoreCase(kitName)) continue;
            ++count;
        }
        return count;
    }

    public void handleQuit(Player player) {
        Match match = this.getMatch(player);
        if (match != null) {
            this.cancelMatch(match, player.getUniqueId());
        }
    }

    private void cancelMatch(Match match, UUID departing) {
        if (match.hasEnded()) return;
        match.setState(Match.MatchState.FINISHED);
        this.matches.remove(match.getMatchId(), match);
        this.playerMatches.remove(match.getPlayer1(), match);
        this.playerMatches.remove(match.getPlayer2(), match);
        match.setGameSession(null);
        try {
            this.resetCancelledPlayer(match.getPlayer1(), departing);
            this.resetCancelledPlayer(match.getPlayer2(), departing);
        } finally {
            this.plugin.getArenaManager().removeMatchArena(match.getMatchId());
        }
    }

    private void resetCancelledPlayer(UUID id, UUID departing) {
        Player player = Bukkit.getPlayer(id);
        if (player == null || !player.isOnline()) return;
        TitleAnimationUtil.stopAnimation(player);
        player.setGameMode(GameMode.SURVIVAL);
        player.setFlying(false);
        player.setAllowFlight(false);
        if (id.equals(departing)) return;
        Location lobby = this.plugin.getPracticeConfig().getLobbyLocation();
        if (lobby != null) player.teleport(lobby);
        this.plugin.getPlayerListener().givePracticeItems(player);
        this.plugin.getScoreboardManager().setScoreboardType(player, "lobby");
        this.plugin.resetPlayerNameColor(player);
    }

    public void shutdown() {
        for (Match match : new ArrayList<Match>(this.matches.values())) {
            if (match.getState() != Match.MatchState.IN_PROGRESS) continue;
            UUID player1 = match.getPlayer1();
            UUID player2 = match.getPlayer2();
            this.playerMatches.remove(player1);
            this.playerMatches.remove(player2);
            Player p1 = Bukkit.getPlayer((UUID)player1);
            Player p2 = Bukkit.getPlayer((UUID)player2);
            if (p1 != null && p1.isOnline()) {
                p1.teleport(((World)Bukkit.getWorlds().get(0)).getSpawnLocation());
            }
            if (p2 == null || !p2.isOnline()) continue;
            p2.teleport(((World)Bukkit.getWorlds().get(0)).getSpawnLocation());
        }
        this.matches.clear();
        this.playerMatches.clear();
    }
}

