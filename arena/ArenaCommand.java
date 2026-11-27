package me.arzolk.practice.arena;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaManager;
import me.arzolk.practice.arena.FFAArena;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.commands.AutoPotionCommand;
import me.arzolk.practice.gui.ArenaSettingsGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.FFACuboid;
import me.arzolk.practice.util.FFAPolygon;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;

public class ArenaCommand
implements CommandExecutor,
TabCompleter {
    private final PracticePlugin plugin;

    public ArenaCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("\u00a7cBu komut sadece oyuncular taraf\u0131ndan kullan\u0131labilir!");
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("practice.admin")) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + this.plugin.getPracticeConfig().getNoPermission());
            return true;
        }
        if (args.length == 0) {
            this.sendHelp(player);
            return true;
        }
        String subCommand = args[0].toLowerCase();
        ArenaManager manager = this.plugin.getArenaManager();
        if (subCommand.equals("menu")) {
            this.openArenaSelectionGUI(player);
            return true;
        }
        switch (subCommand) {
            case "create": {
                this.handleCreate(player, args, manager);
                break;
            }
            case "delete": {
                this.handleDelete(player, args, manager);
                break;
            }
            case "pos1": {
                this.handlePos1(player, args, manager);
                break;
            }
            case "pos2": {
                this.handlePos2(player, args, manager);
                break;
            }
            case "center": {
                this.handleCenter(player, args, manager);
                break;
            }
            case "spawn1": {
                this.handleSpawn1(player, args, manager);
                break;
            }
            case "spawn2": {
                this.handleSpawn2(player, args, manager);
                break;
            }
            case "kits": {
                this.handleKits(player, args, manager);
                break;
            }
            case "build": {
                this.handleBuild(player, args, manager);
                break;
            }
            case "info": {
                this.handleInfo(player, args, manager);
                break;
            }
            case "list": {
                this.handleList(player, manager);
                break;
            }
            case "tp": {
                this.handleTeleport(player, args, manager);
                break;
            }
            case "potion": {
                this.handlePotion(player, args, manager);
                break;
            }
            case "ffa": {
                this.handleFFA(player, args, manager);
                break;
            }
            case "deathlevel": {
                this.handleDeathLevel(player, args, manager);
                break;
            }
            case "portal": {
                this.handlePortal(player, args, manager);
                break;
            }
            case "bed": {
                this.handleBed(player, args, manager);
                break;
            }
            case "corner1": {
                this.handleCorner1(player, args, manager);
                break;
            }
            case "corner2": {
                this.handleCorner2(player, args, manager);
                break;
            }
            default: {
                this.sendHelp(player);
            }
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("\u00a78\u00a7m----------\u00a7r \u00a76Arena Komutlar\u0131 \u00a78\u00a7m----------");
        player.sendMessage("\u00a7e/arena todo \u00a77- Arena ayarlar men\u00fcs\u00fcn\u00fc a\u00e7ar");
        player.sendMessage("\u00a7e/arena create <isim> \u00a77- Yeni bir arena olu\u015fturur");
        player.sendMessage("\u00a7e/arena delete <isim> \u00a77- Bir arenay\u0131 siler");
        player.sendMessage("\u00a7e/arena pos1 <isim> \u00a77- 1. pozisyonu ayarlar");
        player.sendMessage("\u00a7e/arena pos2 <isim> \u00a77- 2. pozisyonu ayarlar");
        player.sendMessage("\u00a7e/arena deathlevel <isim> <y> \u00a77- \u00d6l\u00fcm Y seviyesini ayarlar");
        player.sendMessage("\u00a7e/arena portal <isim> <1|2> \u00a77- Portal lokasyonunu ayarlar");
        player.sendMessage("\u00a7e/arena bed <isim> <1|2> \u00a77- Yatak lokasyonunu ayarlar");
        player.sendMessage("\u00a7e/arena corner1 <isim> \u00a77- Build b\u00f6lgesi 1. k\u00f6\u015feyi ayarlar");
        player.sendMessage("\u00a7e/arena corner2 <isim> \u00a77- Build b\u00f6lgesi 2. k\u00f6\u015feyi ayarlar");
        player.sendMessage("\u00a76--- FFA \u00d6zel ---");
        player.sendMessage("\u00a7e/arena ffa <isim> setlobby \u00a77- FFA lobi lokasyonunu ayarlar");
        player.sendMessage("\u00a7e/arena ffa <isim> addspawn [b\u00f6lge] \u00a77- FFA spawn noktas\u0131 ekler");
        player.sendMessage("\u00a7e/arena ffa <isim> addbreakable \u00a77- K\u0131r\u0131labilir alan ekler (pos1/pos2)");
        player.sendMessage("\u00a7e/arena ffa <isim> adddeadline \u00a77- Deadline alan\u0131 ekler (pos1/pos2)");
        player.sendMessage("\u00a7e/arena ffa <isim> addpolygon [breakable/deadline] \u00a77- Poligon se\u00e7imini ba\u015flat\u0131r");
    }

    private void handleCreate(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /arena create <isim>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.createTemplateArena(name);
        if (arena != null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aArena '" + name + "' olu\u015fturuldu!");
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' zaten mevcut!");
        }
    }

    private void handleDelete(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /arena delete <isim>");
            return;
        }
        String name = args[1];
        if (manager.removeTemplateArena(name)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aArena '" + name + "' silindi!");
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' bulunamad\u0131!");
        }
    }

    private void handlePos1(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena pos1 <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setLoc1(player.getLocation());
        if (arena.getPos1() != null && arena.getPos2() != null) {
            Location pos1 = arena.getPos1();
            Location pos2 = arena.getPos2();
            Location min = new Location(pos1.getWorld(), Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
            Location max = new Location(pos2.getWorld(), Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
            arena.setMinimum(min);
            arena.setMaximum(max);
        }
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aPozisyon 1 ayarland\u0131: '" + name + "'!");
    }

    private void handlePos2(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena pos2 <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setLoc2(player.getLocation());
        if (arena.getPos1() != null && arena.getPos2() != null) {
            Location pos1 = arena.getPos1();
            Location pos2 = arena.getPos2();
            Location min = new Location(pos1.getWorld(), Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
            Location max = new Location(pos2.getWorld(), Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
            arena.setMinimum(min);
            arena.setMaximum(max);
        }
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aPozisyon 2 ayarland\u0131: '" + name + "'!");
    }

    private void handleCenter(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena center <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setCenter(this.centerLocation(player.getLocation()));
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aMerkez ayarland\u0131: '" + name + "'!");
    }

    private void handleSpawn1(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena spawn1 <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setSpawn1(this.centerLocation(player.getLocation()));
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aSpawn 1 set for arena '" + name + "'!");
    }

    private void handleSpawn2(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena spawn2 <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setSpawn2(this.centerLocation(player.getLocation()));
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aSpawn 2 set for arena '" + name + "'!");
    }

    private void handleKits(Player player, String[] args, ArenaManager manager) {
        if (args.length < 3) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena kits <name> <kit1,kit2,...>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        String kitsStr = args[2];
        if (kitsStr.equalsIgnoreCase("clear")) {
            arena.setKits(new ArrayList<String>());
            manager.saveTemplateArenas();
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKits cleared for arena '" + name + "'!");
            return;
        }
        List<String> kits = Arrays.asList(kitsStr.split(","));
        arena.setKits(kits);
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKits set for arena '" + name + "'!");
    }

    private void handleBuild(Player player, String[] args, ArenaManager manager) {
        if (args.length < 3) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena build <name> <true/false>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        boolean build = Boolean.parseBoolean(args[2]);
        arena.setBuild(build);
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aBuild mode set to \u00a7e" + build + " \u00a7afor arena '" + name + "'!");
    }

    private void handleInfo(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena info <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        player.sendMessage("\u00a78\u00a7m----------\u00a7r \u00a76Arena Info: " + name + " \u00a78\u00a7m----------");
        player.sendMessage("\u00a7eDisplay Name: \u00a77" + arena.getDisplayName());
        player.sendMessage("\u00a7eBuild: \u00a77" + arena.isBuild());
        player.sendMessage("\u00a7eKits: \u00a77" + (arena.getKits().isEmpty() ? "All" : String.join((CharSequence)", ", arena.getKits())));
        if (arena.getPos1() != null) {
            player.sendMessage("\u00a7ePos1: \u00a77" + this.formatLocation(arena.getPos1()));
        }
        if (arena.getPos2() != null) {
            player.sendMessage("\u00a7ePos2: \u00a77" + this.formatLocation(arena.getPos2()));
        }
        if (arena.getSpawn1() != null) {
            player.sendMessage("\u00a7eSpawn1: \u00a77" + this.formatLocation(arena.getSpawn1()));
        }
        if (arena.getSpawn2() != null) {
            player.sendMessage("\u00a7eSpawn2: \u00a77" + this.formatLocation(arena.getSpawn2()));
        }
    }

    private void handleList(Player player, ArenaManager manager) {
        ArrayList<TemplateArena> arenas = new ArrayList<TemplateArena>(manager.getTemplateArenas());
        if (arenas.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cNo arenas found!");
            return;
        }
        player.sendMessage("\u00a78\u00a7m----------\u00a7r \u00a76Arenas \u00a78\u00a7m----------");
        for (TemplateArena arena : arenas) {
            player.sendMessage("\u00a7e- \u00a77" + arena.getName() + " \u00a78(\u00a77" + arena.getDisplayName() + "\u00a78)");
        }
    }

    private void handleTeleport(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena teleport <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        Location loc = arena.getCenter();
        if (loc == null) {
            loc = arena.getPos1();
        }
        if (loc == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena has no location set!");
            return;
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aArena '" + name + "' i\u015f\u0131nland\u0131n!");
    }

    private void handleFFA(Player player, String[] args, ArenaManager manager) {
        String action;
        if (args.length < 3) {
            player.sendMessage("\u00a7cUsage: /arena ffa <arena> <setlobby|addspawn|addbreakable|adddeadline>");
            return;
        }
        String arenaName = args[1];
        TemplateArena template = manager.getTemplateArena(arenaName);
        if (!(template instanceof FFAArena)) {
            player.sendMessage("\u00a7cThis is not an FFA arena!");
            return;
        }
        FFAArena arena = (FFAArena)template;
        switch (action = args[2].toLowerCase()) {
            case "setlobby": {
                arena.setLobbyLocation(this.centerLocation(player.getLocation()));
                player.sendMessage("\u00a7aFFA lobby location set!");
                break;
            }
            case "addspawn": {
                String region = args.length > 3 ? args[3] : "default";
                arena.addSpawn(this.centerLocation(player.getLocation()), region);
                player.sendMessage("\u00a7aFFA spawn point added to region: " + region);
                break;
            }
            case "addbreakable": {
                if (arena.getPos1() == null || arena.getPos2() == null) {
                    player.sendMessage("\u00a7cSet pos1 and pos2 first!");
                    return;
                }
                arena.addBreakableArea(new FFACuboid(arena.getPos1(), arena.getPos2()));
                player.sendMessage("\u00a7aBreakable area added from selection!");
                break;
            }
            case "adddeadline": {
                if (arena.getPos1() == null || arena.getPos2() == null) {
                    player.sendMessage("\u00a7cSet pos1 and pos2 first!");
                    return;
                }
                Location p1 = arena.getPos1().clone();
                Location p2 = arena.getPos2().clone();
                p1.setY((double)p1.getWorld().getMinHeight());
                p2.setY((double)p2.getWorld().getMaxHeight());
                arena.addDeadline(new FFACuboid(p1, p2));
                player.sendMessage("\u00a7aDeadline area added from selection (Full Height)!");
                break;
            }
            case "point": {
                Object val;
                List metaList = player.getMetadata("ffa_poly_points");
                List points = null;
                if (!metaList.isEmpty() && (val = ((MetadataValue)metaList.get(0)).value()) instanceof List) {
                    points = (List)val;
                }
                if (points == null) {
                    points = new ArrayList<double[]>();
                }
                points.add(new double[]{player.getLocation().getX(), player.getLocation().getZ()});
                player.setMetadata("ffa_poly_points", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, points));
                player.sendMessage("\u00a7aPoint added! (\u00a7e" + points.size() + "\u00a7a total)");
                break;
            }
            case "savepoly": {
                Object val;
                if (args.length < 4) {
                    player.sendMessage("\u00a7cUsage: /arena ffa <arena> savepoly <breakable|deadline>");
                    return;
                }
                List saveMetaList = player.getMetadata("ffa_poly_points");
                List polyPoints = null;
                if (!saveMetaList.isEmpty() && (val = ((MetadataValue)saveMetaList.get(0)).value()) instanceof List) {
                    polyPoints = (List)val;
                }
                if (polyPoints == null || polyPoints.size() < 3) {
                    player.sendMessage("\u00a7cAdd at least 3 points first using /arena ffa <arena> point");
                    return;
                }
                String polyType = args[3].toLowerCase();
                FFAPolygon polygon = new FFAPolygon(polyPoints);
                if (polyType.equals("breakable")) {
                    arena.addBreakableArea(polygon);
                } else {
                    arena.addDeadline(polygon);
                }
                player.removeMetadata("ffa_poly_points", (Plugin)this.plugin);
                player.sendMessage("\u00a7aPolygon saved as " + polyType + " area!");
                break;
            }
            default: {
                player.sendMessage("\u00a7cUnknown FFA action: " + action);
                return;
            }
        }
        manager.saveTemplateArenas();
    }

    private void handleDeathLevel(Player player, String[] args, ArenaManager manager) {
        if (args.length < 3) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena deathlevel <name> <y>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        try {
            double level = Double.parseDouble(args[2]);
            arena.setDeathLevel(level);
            manager.saveTemplateArenas();
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aDeath level set to \u00a7e" + level + " \u00a7afor arena '" + name + "'!");
        } catch (NumberFormatException e) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cInvalid number!");
        }
    }

    private void handlePortal(Player player, String[] args, ArenaManager manager) {
        if (args.length < 3) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena portal <name> <1|2>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        int num = Integer.parseInt(args[2]);
        if (num == 1) {
            arena.setPortal1(this.centerLocation(player.getLocation()));
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aPortal location 1 set!");
        } else {
            arena.setPortal2(this.centerLocation(player.getLocation()));
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aPortal location 2 set!");
        }
        manager.saveTemplateArenas();
    }

    private void handleBed(Player player, String[] args, ArenaManager manager) {
        if (args.length < 3) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena bed <name> <1|2>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        int num = Integer.parseInt(args[2]);
        if (num == 1) {
            arena.setBed1(this.centerLocation(player.getLocation()));
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aBed location 1 set!");
        } else {
            arena.setBed2(this.centerLocation(player.getLocation()));
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aBed location 2 set!");
        }
        manager.saveTemplateArenas();
    }

    private void handleCorner1(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena corner1 <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setCorner1(player.getLocation());
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aBuild region corner 1 set for arena '" + name + "'!");
    }

    private void handleCorner2(Player player, String[] args, ArenaManager manager) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena corner2 <name>");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        arena.setCorner2(player.getLocation());
        manager.saveTemplateArenas();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aBuild region corner 2 set for arena '" + name + "'!");
    }

    private Location centerLocation(Location loc) {
        Location centered = loc.clone();
        centered.setX((double)loc.getBlockX() + 0.5);
        centered.setY((double)loc.getBlockY() + 1.0);
        centered.setZ((double)loc.getBlockZ() + 0.5);
        float yaw = loc.getYaw();
        yaw = (float)Math.round(yaw / 90.0f) * 90.0f;
        centered.setYaw(yaw);
        centered.setPitch(0.0f);
        return centered;
    }

    private String formatLocation(Location loc) {
        return loc.getWorld().getName() + ", " + String.format("%.2f", loc.getX()) + ", " + String.format("%.2f", loc.getY()) + ", " + String.format("%.2f", loc.getZ());
    }

    private void handlePotion(Player player, String[] args, ArenaManager manager) {
        int level;
        if (args.length < 4) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /arena potion <name> <effect> <level>");
            player.sendMessage("\u00a77Effects: speed, strength, regen, fire_resistance");
            player.sendMessage("\u00a77Level: 1 or 2");
            player.sendMessage("\u00a77Note: Potion duration is automatically set based on effect type");
            return;
        }
        String name = args[1];
        TemplateArena arena = manager.getTemplateArena(name);
        if (arena == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cArena '" + name + "' not found!");
            return;
        }
        String effect = args[2].toLowerCase();
        try {
            level = Integer.parseInt(args[3]);
            if (level < 1 || level > 2) {
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cLevel must be 1 or 2!");
                return;
            }
        } catch (NumberFormatException e) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cInvalid level!");
            return;
        }
        PotionEffectType effectType = this.getPotionEffectType(effect);
        if (effectType == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cInvalid effect type!");
            player.sendMessage("\u00a77Valid: speed, strength, regen, fire_resistance");
            return;
        }
        int duration = this.getPotionDuration(effectType, level);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aAuto potion set for arena \u00a7e" + name + "\u00a7a!");
        player.sendMessage("\u00a77Effect: \u00a7e" + effect + " " + level);
        player.sendMessage("\u00a77Duration: \u00a7e" + duration / 20 + "s \u00a78(\u00a77Auto\u00a78)");
        AutoPotionCommand autoPotion = this.plugin.getAutoPotionCommand();
        if (autoPotion != null) {
            autoPotion.setArenaPotion(name, effectType, level, duration);
        }
    }

    private int getPotionDuration(PotionEffectType effectType, int level) {
        switch (effectType.getName().toLowerCase()) {
            case "speed": 
            case "strength": 
            case "regeneration": 
            case "fire_resistance": {
                return level == 1 ? 9600 : 1800;
            }
        }
        return 9600;
    }

    private PotionEffectType getPotionEffectType(String name) {
        switch (name.toLowerCase()) {
            case "speed": {
                return PotionEffectType.SPEED;
            }
            case "strength": {
                return PotionEffectType.STRENGTH;
            }
            case "regen": 
            case "regeneration": {
                return PotionEffectType.REGENERATION;
            }
            case "fire_resistance": 
            case "fireresistance": {
                return PotionEffectType.FIRE_RESISTANCE;
            }
        }
        return null;
    }

    private void openArenaSelectionGUI(Player player) {
        ArrayList<TemplateArena> arenas = new ArrayList<TemplateArena>(this.plugin.getArenaManager().getTemplateArenas());
        if (arenas.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cNo arenas found! Create one with /arena create <name>");
            return;
        }
        if (arenas.size() == 1) {
            new ArenaSettingsGUI(this.plugin, arenas.get(0)).open(player);
            return;
        }
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)"\u00a78\u00a7l\u00bb \u00a76\u00a7lSelect Arena");
        for (int i = 0; i < Math.min(arenas.size(), 45); ++i) {
            TemplateArena arena = arenas.get(i);
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("\u00a76\u00a7l" + arena.getDisplayName());
                meta.setLore(Arrays.asList("\u00a77Name: \u00a7f" + arena.getName(), "", "\u00a7eClick to open settings"));
                item.setItemMeta(meta);
            }
            gui.setItem(i, item);
        }
        player.openInventory(gui);
    }

    private void openArenaSettingsGUI(Player player, TemplateArena arena) {
        new ArenaSettingsGUI(this.plugin, arena).open(player);
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return new ArrayList<String>();
        }
        Player player = (Player)sender;
        if (!player.hasPermission("practice.admin")) {
            return new ArrayList<String>();
        }
        ArenaManager manager = this.plugin.getArenaManager();
        if (manager == null) {
            return new ArrayList<String>();
        }
        if (args.length == 1) {
            return Arrays.asList("todo", "create", "delete", "pos1", "pos2", "center", "spawn1", "spawn2", "kits", "build", "info", "list", "tp", "potion", "deathlevel", "portal", "bed", "corner1", "corner2").stream().filter(cmd -> cmd.toLowerCase().startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("create")) {
                return new ArrayList<String>();
            }
            if (subCommand.equals("list")) {
                return new ArrayList<String>();
            }
            List<String> arenaNames = manager.getTemplateArenas().stream().map(TemplateArena::getName).filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase())).collect(Collectors.toList());
            return arenaNames;
        }
        if (args.length == 3) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("build")) {
                return Arrays.asList("true", "false").stream().filter(val -> val.toLowerCase().startsWith(args[2].toLowerCase())).collect(Collectors.toList());
            }
            if (subCommand.equals("kits")) {
                List<String> kitNames = this.plugin.getKitManager().getKits().stream().map(Kit::getName).filter(name -> name.toLowerCase().startsWith(args[2].toLowerCase())).collect(Collectors.toList());
                kitNames.add("clear");
                return kitNames;
            }
        }
        return new ArrayList<String>();
    }
}

