package me.arzolk.practice;

import co.aikar.commands.PaperCommandManager;
import java.lang.reflect.Field;
import java.util.Random;
import me.arzolk.practice.arena.AdvancedGameModeHandler;
import me.arzolk.practice.arena.ArenaCommand;
import me.arzolk.practice.arena.ArenaManager;
import me.arzolk.practice.arena.FFAArena;
import me.arzolk.practice.arena.GameModeHandler;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.commands.AdminCommand;
import me.arzolk.practice.commands.AutoPotionCommand;
import me.arzolk.practice.commands.CommandOyunSaati;
import me.arzolk.practice.commands.CommandPara;
import me.arzolk.practice.commands.CustomKitCommand;
import me.arzolk.practice.commands.DuelCommand;
import me.arzolk.practice.commands.FFACommand;
import me.arzolk.practice.commands.KitCommand;
import me.arzolk.practice.commands.KitEditorCommand;
import me.arzolk.practice.commands.LeaderboardCommand;
import me.arzolk.practice.commands.LeaveCommand;
import me.arzolk.practice.commands.PCCommand;
import me.arzolk.practice.commands.PartyCommand;
import me.arzolk.practice.commands.PracticeCommand;
import me.arzolk.practice.commands.QueueCommand;
import me.arzolk.practice.commands.RankCommand;
import me.arzolk.practice.commands.SettingsCommand;
import me.arzolk.practice.commands.SpectateCommand;
import me.arzolk.practice.commands.WinCommand;
import me.arzolk.practice.commands.WinStreakCommand;
import me.arzolk.practice.commands.YukariCommand;
import me.arzolk.practice.config.PracticeConfig;
import me.arzolk.practice.config.ScoreboardConfig;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.data.PlayerMatchHistory;
import me.arzolk.practice.duel.DuelManager;
import me.arzolk.practice.kit.CustomKitManager;
import me.arzolk.practice.kit.KitManager;
import me.arzolk.practice.listener.AdvancedMatchListener;
import me.arzolk.practice.listener.CrystalKitEditorListener;
import me.arzolk.practice.listener.CustomKitEditorHandler;
import me.arzolk.practice.listener.NPCListener;
import me.arzolk.practice.listener.PlayerListener;
import me.arzolk.practice.match.FFAManager;
import me.arzolk.practice.match.Match;
import me.arzolk.practice.match.MatchManager;
import me.arzolk.practice.nametag.NametagManager;
import me.arzolk.practice.npc.NPCManager;
import me.arzolk.practice.party.PartyEventManager;
import me.arzolk.practice.party.PartyManager;
import me.arzolk.practice.placeholder.PracticePlaceholderExpansion;
import me.arzolk.practice.queue.DuoQueueManager;
import me.arzolk.practice.queue.QueueManager;
import me.arzolk.practice.rank.RankManager;
import me.arzolk.practice.scoreboard.ScoreboardManager;
import me.arzolk.practice.spectator.SpectatorManager;
import me.arzolk.practice.tournament.TournamentCommand;
import me.arzolk.practice.tournament.TournamentManager;
import me.arzolk.practice.util.FFACuboid;
import me.arzolk.practice.util.FFAPolygon;
import me.arzolk.practice.util.KillFeed;
import me.arzolk.practice.util.KitPopularityUtil;
import me.arzolk.practice.util.SerializableLocation;
import me.arzolk.practice.util.TPSUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class PracticePlugin
extends JavaPlugin {
    private static PracticePlugin instance;
    private PracticeConfig config;
    private PlayerDataManager playerDataManager;
    private PlayerMatchHistory playerMatchHistory;
    private KitManager kitManager;
    private QueueManager queueManager;
    private DuoQueueManager duoQueueManager;
    private MatchManager matchManager;
    private ArenaManager arenaManager;
    private PartyManager partyManager;
    private DuelManager duelManager;
    private KillFeed killFeed;
    private SpectatorManager spectatorManager;
    private ScoreboardManager scoreboardManager;
    private ScoreboardConfig scoreboardConfig;
    private CustomKitManager customKitManager;
    private FFAManager ffaManager;
    private PlayerListener playerListener;
    private AdvancedMatchListener advancedMatchListener;
    private PaperCommandManager commandManager;
    private TournamentManager tournamentManager;
    private AutoPotionCommand autoPotionCommand;
    private NPCManager npcManager;
    private NametagManager nametagManager;
    private PartyEventManager partyEventManager;
    private RankManager rankManager;
    private GameModeHandler gameModeHandler;
    private AdvancedGameModeHandler advancedGameModeHandler;
    public static boolean disabling;
    public static Random random;

    public void onEnable() {
        PluginCommand arenaCommand;
        disabling = false;
        instance = this;
        this.getLogger().info("==========================================");
        this.getLogger().info("  Practice Plugini v1.0.0");
        this.getLogger().info("  Modern 1.21 Practice Sistemi");
        this.getLogger().info("==========================================");
        this.saveDefaultConfig();
        this.config = new PracticeConfig(this);
        this.playerDataManager = new PlayerDataManager(this);
        this.playerMatchHistory = new PlayerMatchHistory(this);
        this.kitManager = new KitManager(this);
        ConfigurationSerialization.registerClass(SerializableLocation.class, (String)"SerializableLocation");
        ConfigurationSerialization.registerClass(TemplateArena.class, (String)"TemplateArena");
        ConfigurationSerialization.registerClass(FFAArena.class, (String)"FFAArena");
        ConfigurationSerialization.registerClass(FFAPolygon.class, (String)"FFAPolygon");
        ConfigurationSerialization.registerClass(FFACuboid.class, (String)"FFACuboid");
        this.arenaManager = new ArenaManager(this);
        TPSUtil.initialize((Plugin)this);
        this.partyManager = new PartyManager(this);
        this.partyEventManager = new PartyEventManager(this);
        this.queueManager = new QueueManager(this);
        this.duoQueueManager = new DuoQueueManager(this);
        this.matchManager = new MatchManager(this);
        this.duelManager = new DuelManager(this);
        this.killFeed = new KillFeed(this);
        this.spectatorManager = new SpectatorManager(this);
        this.scoreboardConfig = new ScoreboardConfig(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.tournamentManager = new TournamentManager(this);
        this.customKitManager = new CustomKitManager(this);
        this.rankManager = new RankManager(this);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PracticePlaceholderExpansion(this).register();
            this.getLogger().info("PlaceholderAPI entegrasyonu aktif!");
        }
        this.commandManager = new PaperCommandManager((Plugin)this);
        this.commandManager.registerCommand(new PracticeCommand(this));
        this.commandManager.registerCommand(new QueueCommand(this));
        this.commandManager.registerCommand(new CustomKitCommand(this));
        this.commandManager.registerCommand(new AdminCommand(this));
        this.commandManager.registerCommand(new KitCommand(this));
        this.commandManager.registerCommand(new WinStreakCommand(this));
        this.commandManager.registerCommand(new WinCommand(this));
        this.commandManager.registerCommand(new LeaveCommand(this));
        if (this.getCommand("party") != null) {
            this.getCommand("party").setExecutor((CommandExecutor)new PartyCommand(this));
        }
        if (this.getCommand("pc") != null) {
            this.getCommand("pc").setExecutor((CommandExecutor)new PCCommand(this));
        }
        this.commandManager.registerCommand(new DuelCommand(this));
        this.commandManager.registerCommand(new SpectateCommand(this));
        this.commandManager.registerCommand(new TournamentCommand(this));
        this.commandManager.registerCommand(new SettingsCommand(this));
        this.commandManager.registerCommand(new KitEditorCommand(this));
        this.ffaManager = new FFAManager(this);
        this.commandManager.registerCommand(new FFACommand(this));
        this.commandManager.registerCommand(new YukariCommand(this));
        this.commandManager.registerCommand(new CommandPara(this));
        this.commandManager.registerCommand(new CommandOyunSaati(this));
        this.commandManager.registerCommand(new RankCommand(this));
        this.commandManager.registerCommand(new LeaderboardCommand(this));
        this.autoPotionCommand = new AutoPotionCommand(this);
        PluginCommand autoPotionCmd = this.getCommand("autopotion");
        if (autoPotionCmd != null) {
            autoPotionCmd.setExecutor((CommandExecutor)this.autoPotionCommand);
            autoPotionCmd.setTabCompleter((TabCompleter)this.autoPotionCommand);
        }
        this.playerListener = new PlayerListener(this);
        this.getServer().getPluginManager().registerEvents((Listener)this.playerListener, (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new CrystalKitEditorListener(this), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new CustomKitEditorHandler(this), (Plugin)this);
        this.advancedMatchListener = new AdvancedMatchListener(this);
        this.getServer().getPluginManager().registerEvents((Listener)this.advancedMatchListener, (Plugin)this);
        this.gameModeHandler = new GameModeHandler(this);
        this.advancedGameModeHandler = new AdvancedGameModeHandler(this, this.gameModeHandler);
        this.getLogger().info("Oyun Modu Sistemi haz\u0131rland\u0131 - 7 mod aktif!");
        this.npcManager = new NPCManager(this);
        if (Bukkit.getPluginManager().getPlugin("Citizens") != null) {
            this.getServer().getPluginManager().registerEvents((Listener)new NPCListener(this), (Plugin)this);
        }
        if ((arenaCommand = this.getCommand("arena")) != null) {
            arenaCommand.setExecutor((CommandExecutor)new ArenaCommand(this));
            this.getLogger().info("Arena command registered from plugin.yml");
        } else {
            try {
                Field commandMapField = this.getServer().getClass().getDeclaredField("commandMap");
                commandMapField.setAccessible(true);
                CommandMap commandMap = (CommandMap)commandMapField.get(this.getServer());
                Command simpleArenaCommand = new Command("arena"){
                    private final ArenaCommand executor;
                    {
                        this.executor = new ArenaCommand(PracticePlugin.this);
                    }

                    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
                        return this.executor.onCommand(sender, this, commandLabel, args);
                    }
                };
                simpleArenaCommand.setDescription("Arena management commands");
                simpleArenaCommand.setUsage("/arena <create|delete|pos1|pos2|center|corner1|corner2|build|kits|ffa|teleport|info|list|alerts>");
                simpleArenaCommand.setPermission("practice.admin");
                commandMap.register("practice", simpleArenaCommand);
                this.getLogger().info("Arena command registered manually via CommandMap (fallback)");
            } catch (Exception e) {
                this.getLogger().warning("Could not register arena command via fallback method: " + e.getMessage());
                this.getLogger().warning("Please make sure 'arena' command is defined in plugin.yml");
            }
        }
        this.kitManager.loadKits();
        KitPopularityUtil.loadKitStats(this);
        this.startTabListUpdateTask();
        this.startNightVisionTask();
        this.nametagManager = new NametagManager(this);
        this.getLogger().info("Practice Plugin ba\u015far\u0131yla y\u00fcklendi!");
    }

    private void startTabListUpdateTask() {
        this.getServer().getScheduler().runTaskTimer((Plugin)this, () -> {}, 0L, 40L);
    }

    private void startNightVisionTask() {
        this.getServer().getScheduler().runTaskTimer((Plugin)this, () -> {
            for (Player player : this.getServer().getOnlinePlayers()) {
                Match match = this.matchManager != null ? this.matchManager.getMatch(player) : null;
                boolean isSpectator = this.spectatorManager != null && this.spectatorManager.isSpectating(player);
                boolean bl = isSpectator;
                if (match != null || isSpectator) continue;
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 300, 0, false, false), true);
            }
        }, 0L, 100L);
    }

    public void onDisable() {
        disabling = true;
        if (this.matchManager != null) {
            this.matchManager.shutdown();
        }
        if (this.queueManager != null) {
            this.queueManager.shutdown();
        }
        if (this.duoQueueManager != null) {
            this.duoQueueManager.shutdown();
        }
        if (this.tournamentManager != null) {
            this.tournamentManager.shutdown();
        }
        if (this.npcManager != null) {
            this.npcManager.shutdown();
        }
        if (this.arenaManager != null) {
            this.arenaManager.saveTemplateArenas();
            this.arenaManager.shutdown();
        }
        this.getLogger().info("Practice Plugin kapat\u0131ld\u0131!");
    }

    public static PracticePlugin getInstance() {
        return instance;
    }

    public PracticeConfig getPracticeConfig() {
        return this.config;
    }

    public PlayerDataManager getPlayerDataManager() {
        return this.playerDataManager;
    }

    public KitManager getKitManager() {
        return this.kitManager;
    }

    public QueueManager getQueueManager() {
        return this.queueManager;
    }

    public MatchManager getMatchManager() {
        return this.matchManager;
    }

    public PartyManager getPartyManager() {
        return this.partyManager;
    }

    public PartyEventManager getPartyEventManager() {
        return this.partyEventManager;
    }

    public DuoQueueManager getDuoQueueManager() {
        return this.duoQueueManager;
    }

    public PlayerMatchHistory getPlayerMatchHistory() {
        return this.playerMatchHistory;
    }

    public DuelManager getDuelManager() {
        return this.duelManager;
    }

    public KillFeed getKillFeed() {
        return this.killFeed;
    }

    public SpectatorManager getSpectatorManager() {
        return this.spectatorManager;
    }

    public PlayerListener getPlayerListener() {
        return this.playerListener;
    }

    public ScoreboardManager getScoreboardManager() {
        return this.scoreboardManager;
    }

    public ScoreboardConfig getScoreboardConfig() {
        return this.scoreboardConfig;
    }

    public RankManager getRankManager() {
        return this.rankManager;
    }

    public TournamentManager getTournamentManager() {
        return this.tournamentManager;
    }

    public CustomKitManager getCustomKitManager() {
        return this.customKitManager;
    }

    public ArenaManager getArenaManager() {
        return this.arenaManager;
    }

    public AutoPotionCommand getAutoPotionCommand() {
        return this.autoPotionCommand;
    }

    public FFAManager getFFAManager() {
        return this.ffaManager;
    }

    public NPCManager getNPCManager() {
        return this.npcManager;
    }

    public NametagManager getNametagManager() {
        return this.nametagManager;
    }

    public void setPlayerNameColor(Player player, String color, Player ... viewers) {
        for (Player viewer : viewers) {
            if (viewer == null || !viewer.isOnline()) continue;
            Scoreboard board = this.scoreboardManager.getOrCreateBoard(viewer);
            Team team = board.getTeam("match_" + player.getName());
            if (team == null) {
                team = board.registerNewTeam("match_" + player.getName());
            }
            Object rankPrefix = "";
            if (this.rankManager != null) {
                try {
                    RankManager.RankTier tier = this.rankManager.getCurrentRank(player);
                    if (tier != null) {
                        rankPrefix = tier.getDisplayFormatted() + " ";
                    }
                } catch (Exception exception) {
                    // empty catch block
                }
            }
            team.setPrefix((String)rankPrefix + color);
            if (team.hasEntry(player.getName())) continue;
            team.addEntry(player.getName());
        }
    }

    public void resetPlayerNameColor(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Scoreboard board = this.scoreboardManager.getOrCreateBoard(viewer);
            Team team = board.getTeam("match_" + player.getName());
            if (team == null) continue;
            team.removeEntry(player.getName());
            team.unregister();
        }
        this.updatePlayerDisplay(player);
    }

    public void updatePlayerDisplay(Player player) {
        if (this.rankManager == null) {
            return;
        }
        String prefix = this.rankManager.getRankDisplayFormatted(player);
        String name = (String)(prefix.isEmpty() ? "" : prefix + " ") + player.getName();
        player.setDisplayName(name);
        player.setPlayerListName(name);
    }

    public GameModeHandler getGameModeHandler() {
        return this.gameModeHandler;
    }

    public AdvancedGameModeHandler getAdvancedGameModeHandler() {
        return this.advancedGameModeHandler;
    }

    public void onDisableInternal() {
        disabling = true;
        this.onDisable();
    }

    static {
        disabling = false;
        random = new Random();
    }
}

