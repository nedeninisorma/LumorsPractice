package me.arzolk.practice.arena;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.Arena;
import me.arzolk.practice.arena.ArenaWorldManager;
import me.arzolk.practice.arena.FFAArena;
import me.arzolk.practice.arena.MatchArena;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.match.Match;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class ArenaManager {
    private final PracticePlugin plugin;
    private final ArenaWorldManager worldManager;
    private final Map<String, TemplateArena> templateArenas;
    private final Map<UUID, MatchArena> activeMatchArenas;
    private final Map<String, Location> nextArenaOffset;
    private final Map<UUID, Set<Location>> selectionMap;
    private static final int ARENA_SPACING = 500;

    public ArenaManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.worldManager = new ArenaWorldManager(plugin);
        this.templateArenas = new ConcurrentHashMap<String, TemplateArena>();
        this.activeMatchArenas = new ConcurrentHashMap<UUID, MatchArena>();
        this.nextArenaOffset = new ConcurrentHashMap<String, Location>();
        this.selectionMap = new ConcurrentHashMap<UUID, Set<Location>>();
        this.loadTemplateArenas();
    }

    public void reload() {
        HashMap<String, TemplateArena> oldArenas = new HashMap<String, TemplateArena>(this.templateArenas);
        this.templateArenas.clear();
        try {
            this.loadTemplateArenas();
            this.plugin.getLogger().info("Arenas reloaded successfully.");
        } catch (Exception e) {
            this.plugin.getLogger().severe("Failed to reload arenas! Restoring session data.");
            this.templateArenas.putAll(oldArenas);
            e.printStackTrace();
        }
    }

    private void loadTemplateArenas() {
        this.loadArenas("arenas.yml", false);
        this.loadArenas("ffa.yml", true);
        this.plugin.getLogger().info("Loaded " + this.templateArenas.size() + " template arenas");
    }

    private void loadArenas(String fileName, boolean isFFA) {
        YamlConfiguration config;
        File file = new File(this.plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            if (fileName.equals("arenas.yml")) {
                this.plugin.saveResource("arenas.yml", false);
            } else {
                return;
            }
        }
        if ((config = YamlConfiguration.loadConfiguration((File)file)).contains("arenas") && config.get("arenas") instanceof List) {
            List<Map<?,?>> arenaList = config.getMapList("arenas");
            for (Map<?,?> arenaMap : arenaList) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = (Map<String, Object>)arenaMap;
                    boolean isFfa = Boolean.TRUE.equals(map.getOrDefault("ffa", false));
                    TemplateArena arena = isFfa ? new FFAArena(map) : new TemplateArena(map);
                    this.templateArenas.put(arena.getName(), arena);
                    if (isFfa && arena instanceof FFAArena) {
                        this.plugin.getFFAManager().addFFAArena(arena.getName(), (FFAArena)arena);
                    }
                } catch (Exception e) {
                    this.plugin.getLogger().warning("Failed to migrate arena from list: " + e.getMessage());
                }
            }
        } else {
            for (String key : config.getKeys(false)) {
                try {
                    Map map = config.getConfigurationSection(key).getValues(true);
                    if (!map.containsKey("name")) {
                        map.put("name", key);
                    }
                    TemplateArena arena = isFFA ? new FFAArena(map) : new TemplateArena(map);
                    this.templateArenas.put(arena.getName(), arena);
                    if (isFFA && arena instanceof FFAArena) {
                        this.plugin.getFFAManager().addFFAArena(arena.getName(), (FFAArena)arena);
                    }
                } catch (Exception e) {
                    this.plugin.getLogger().warning("Failed to load arena " + key + ": " + e.getMessage());
                }
            }
        }
    }

    public void saveTemplateArenas() {
        this.saveArenas("arenas.yml", false);
        this.saveArenas("ffa.yml", true);
    }

    private void saveArenas(String fileName, boolean isFFA) {
        File file = new File(this.plugin.getDataFolder(), fileName);
        YamlConfiguration config = new YamlConfiguration();
        boolean hasData = false;
        for (TemplateArena arena : this.templateArenas.values()) {
            if (arena.isFFA() != isFFA) continue;
            config.createSection(arena.getName(), arena.serialize());
            hasData = true;
        }
        if (hasData) {
            try {
                config.save(file);
            } catch (Exception e) {
                this.plugin.getLogger().severe("Failed to save " + fileName + ": " + e.getMessage());
            }
        }
    }

    public TemplateArena createTemplateArena(String name) {
        if (this.templateArenas.containsKey(name)) {
            return null;
        }
        TemplateArena arena = new TemplateArena(name);
        this.templateArenas.put(name, arena);
        this.saveTemplateArenas();
        return arena;
    }

    public void registerTemplateArena(TemplateArena arena) {
        this.templateArenas.put(arena.getName(), arena);
        this.saveTemplateArenas();
    }

    public TemplateArena getTemplateArena(String name) {
        return this.templateArenas.get(name);
    }

    public void saveArena(TemplateArena arena) {
        this.templateArenas.put(arena.getName(), arena);
        if (arena.isFFA()) {
            this.saveArenas("ffa-arena.yml", true);
        } else {
            this.saveArenas("arenas.yml", false);
        }
    }

    public boolean removeTemplateArena(String name) {
        TemplateArena removed = this.templateArenas.remove(name);
        if (removed != null) {
            this.saveTemplateArenas();
            return true;
        }
        return false;
    }

    public Collection<TemplateArena> getTemplateArenas() {
        return new ArrayList<TemplateArena>(this.templateArenas.values());
    }

    public TemplateArena findAvailableTemplateArena(Kit kit, boolean build) {
        if (this.templateArenas.isEmpty()) {
            this.plugin.getLogger().warning("No template arenas found! Please create at least one arena with /arena create <name>");
            return null;
        }
        ArrayList<TemplateArena> exactMatches = new ArrayList<TemplateArena>();
        ArrayList<TemplateArena> anyMatches = new ArrayList<TemplateArena>();
        for (TemplateArena templateArena : this.templateArenas.values()) {
            if (!templateArena.getKits().isEmpty() && !templateArena.getKits().contains(kit.getName())) continue;
            if (templateArena.isBuild() == build) {
                exactMatches.add(templateArena);
                continue;
            }
            anyMatches.add(templateArena);
        }
        ArrayList<TemplateArena> candidates = !exactMatches.isEmpty() ? exactMatches : anyMatches;
        ArrayList<TemplateArena> arrayList = candidates;
        if (candidates.isEmpty()) {
            this.plugin.getLogger().warning("No template arena found for kit " + kit.getName());
            this.plugin.getLogger().warning("Available arenas: " + String.valueOf(this.templateArenas.keySet()));
            for (TemplateArena arena : this.templateArenas.values()) {
                this.plugin.getLogger().info("  - " + arena.getName() + " (build=" + arena.isBuild() + ", kits=" + String.valueOf(arena.getKits()) + ")");
            }
            return null;
        }
        TemplateArena templateArena = (TemplateArena)candidates.get(new Random().nextInt(candidates.size()));
        this.plugin.getLogger().info("Selected arena " + templateArena.getName() + " for kit " + kit.getName() + " (from " + candidates.size() + " candidates)");
        return templateArena;
    }

    public MatchArena createMatchArena(TemplateArena template, Match match) {
        World arenasWorld = this.worldManager.getArenasWorld();
        if (arenasWorld == null) {
            this.plugin.getLogger().severe("Cannot create match arena: arenas world is not loaded!");
            return null;
        }
        Location baseOffset = this.nextArenaOffset.computeIfAbsent(template.getName(), k -> new Location(arenasWorld, 0.0, 0.0, 0.0));
        Location blockOffset = baseOffset.clone();
        blockOffset.setY(70.0);
        Location min = template.getMinimum();
        if (min == null) {
            Location pos1 = template.getPos1();
            Location pos2 = template.getPos2();
            if (pos1 != null && pos2 != null) {
                min = new Location(pos1.getWorld(), Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
            }
        }
        if (min != null) {
            blockOffset.setY(70.0);
            this.plugin.getLogger().info("Arena cloning: template minY=" + min.getBlockY() + ", blockOffset Y=" + blockOffset.getY() + " (arena base will be at Y=70)");
        } else {
            blockOffset.setY(70.0);
            this.plugin.getLogger().warning("Arena cloning: template min is null, using Y=70");
        }
        Location templateMin = min;
        if (templateMin == null) {
            Location pos1 = template.getPos1();
            Location pos2 = template.getPos2();
            if (pos1 != null && pos2 != null) {
                templateMin = new Location(pos1.getWorld(), Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
            }
        }
        this.cloneArenaBlocks(template, blockOffset);
        MatchArena matchArena = new MatchArena(template, arenasWorld, blockOffset, templateMin);
        matchArena.setUsing(true, match);
        this.activeMatchArenas.put(match.getMatchId(), matchArena);
        Location nextOffset = blockOffset.clone().add(500.0, 0.0, 0.0);
        nextOffset.setY(70.0);
        this.nextArenaOffset.put(template.getName(), nextOffset);
        this.plugin.getLogger().info("Created match arena for " + template.getName() + " at block offset " + String.valueOf(blockOffset));
        return matchArena;
    }

    private void cloneArenaBlocks(TemplateArena template, Location offset) {
        Location min = template.getMinimum();
        Location max = template.getMaximum();
        if (min == null || max == null) {
            Location pos1 = template.getPos1();
            Location pos2 = template.getPos2();
            if (pos1 != null && pos2 != null) {
                min = new Location(pos1.getWorld(), Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
                max = new Location(pos2.getWorld(), Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
            } else {
                this.plugin.getLogger().warning("Cannot clone arena: no bounds defined");
                return;
            }
        }
        World sourceWorld = min.getWorld();
        World targetWorld = offset.getWorld();
        if (sourceWorld == null || targetWorld == null) {
            this.plugin.getLogger().warning("Cannot clone arena: world is null");
            return;
        }
        int minX = min.getBlockX();
        int minY = min.getBlockY();
        int minZ = min.getBlockZ();
        int maxX = max.getBlockX();
        int maxY = max.getBlockY();
        int maxZ = max.getBlockZ();
        int baseTargetY = (int)offset.getY();
        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        int length = maxZ - minZ + 1;
        this.plugin.getLogger().info("Cloning arena blocks: " + width + "x" + height + "x" + length + " from " + sourceWorld.getName() + " (minY=" + minY + ") to " + targetWorld.getName() + " (baseTargetY=" + baseTargetY + ")");
        if (!Bukkit.isPrimaryThread()) {
            this.plugin.getLogger().warning("cloneArenaBlocks called from async thread! Scheduling to main thread...");
            Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.cloneArenaBlocks(template, offset));
            return;
        }
        int cloned = 0;
        long startTime = System.currentTimeMillis();
        int startChunkX = (int)Math.floor(offset.getX() / 16.0);
        int startChunkZ = (int)Math.floor(offset.getZ() / 16.0);
        int endChunkX = (int)Math.floor((offset.getX() + (double)width) / 16.0);
        int endChunkZ = (int)Math.floor((offset.getZ() + (double)length) / 16.0);
        for (int cx = startChunkX; cx <= endChunkX; ++cx) {
            for (int cz = startChunkZ; cz <= endChunkZ; ++cz) {
                targetWorld.getChunkAt(cx, cz);
            }
        }
        this.plugin.getLogger().info("Cloning blocks: template minY=" + minY + ", target base Y=" + baseTargetY + ", offset.getY()=" + offset.getY());
        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
                for (int z = 0; z < length; ++z) {
                    int sourceY = minY + y;
                    int targetY = baseTargetY + y;
                    Location sourceLoc = new Location(sourceWorld, (double)(minX + x), (double)sourceY, (double)(minZ + z));
                    Location targetLoc = new Location(targetWorld, offset.getX() + (double)x, (double)targetY, offset.getZ() + (double)z);
                    Block sourceBlock = sourceLoc.getBlock();
                    Block targetBlock = targetLoc.getBlock();
                    
                    if (targetBlock.getType() != sourceBlock.getType()) {
                        targetBlock.setType(sourceBlock.getType(), false);
                    }
                    targetBlock.setBlockData(sourceBlock.getBlockData(), false);
                    ++cloned;
                }
            }
        }
        long duration = System.currentTimeMillis() - startTime;
        this.plugin.getLogger().info("Successfully cloned " + cloned + " blocks in " + duration + "ms");
    }

    public MatchArena getMatchArena(UUID matchId) {
        return this.activeMatchArenas.get(matchId);
    }

    public void removeMatchArena(UUID matchId) {
        MatchArena matchArena = this.activeMatchArenas.remove(matchId);
        if (matchArena != null) {
            matchArena.quickRollback();
            this.plugin.getLogger().info("Removed match arena for match " + String.valueOf(matchId));
        }
    }

    public TemplateArena findEmptyArenaTemplate(Player player, Kit kit) {
        return this.findAvailableTemplateArena(kit, kit.isBuild());
    }

    public static Arena findEmptyArena(Player player, Kit kit) {
        PracticePlugin plugin = PracticePlugin.getInstance();
        if (plugin == null) {
            return null;
        }
        ArenaManager manager = plugin.getArenaManager();
        if (manager == null) {
            return null;
        }
        return manager.findEmptyArenaTemplate(player, kit);
    }

    public static Arena findEmptyBuildArena(Player player, Kit kit) {
        return ArenaManager.findEmptyArena(player, kit);
    }

    public void shutdown() {
        for (MatchArena matchArena : new ArrayList<MatchArena>(this.activeMatchArenas.values())) {
            matchArena.quickRollback();
        }
        this.activeMatchArenas.clear();
        this.worldManager.unloadWorld();
    }

    public ArenaWorldManager getWorldManager() {
        return this.worldManager;
    }

    public Set<Location> getSelection(UUID uuid) {
        return this.selectionMap.computeIfAbsent(uuid, k -> new HashSet());
    }

    public void clearSelection(UUID uuid) {
        this.selectionMap.remove(uuid);
    }

    public void giveSelectionTool(Player player) {
        ItemStack tool = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = tool.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a76\u00a7lK\u0131r\u0131labilir Alan Se\u00e7ici");
            ArrayList<String> lore = new ArrayList<String>();
            lore.add("\u00a77Sa\u011f t\u0131kla: Blok se\u00e7");
            lore.add("\u00a77/arena ffasave <name>: Kaydet");
            meta.setLore(lore);
            tool.setItemMeta(meta);
        }
        player.getInventory().addItem(new ItemStack[]{tool});
        player.sendMessage("\u00a7aK\u0131r\u0131labilir alan se\u00e7ici verildi. Bloklara sa\u011f t\u0131klayarak se\u00e7ebilirsin.");
    }
}

