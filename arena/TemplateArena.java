package me.arzolk.practice.arena;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.arzolk.practice.arena.Arena;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.match.Match;
import me.arzolk.practice.util.FakeConfigurationSection;
import me.arzolk.practice.util.SerializableLocation;
import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@SerializableAs(value="TemplateArena")
public class TemplateArena
implements Arena,
ConfigurationSerializable {
    private final String name;
    private String displayName;
    private Location pos1;
    private Location pos2;
    private Location center;
    private Location corner1;
    private Location corner2;
    private Location spawn1;
    private Location spawn2;
    private Location minimum;
    private Location maximum;
    private List<String> kits;
    private boolean build;
    private boolean ffa;
    private boolean eventArena;
    private ItemStack icon;
    private int customMaxChangesPerTick = 20;
    private Map<String, Object> settings = new HashMap<String, Object>();
    private int rounds = 1;
    private ArenaGameMode gameMode;
    private double deathLevel = 0.0;
    private Location bed1;
    private Location bed2;
    private Location portal1;
    private Location portal2;

    public TemplateArena(String name) {
        this.name = name;
        this.displayName = name;
        this.kits = new ArrayList<String>();
        this.build = false;
        this.ffa = false;
        this.eventArena = false;
    }

    public TemplateArena(Map<String, Object> map) {
        this.name = (String)map.get("name");
        this.displayName = (String)map.getOrDefault("displayName", this.name);
        this.kits = (List<String>)map.getOrDefault("kits", new ArrayList<String>());
        this.build = (Boolean)map.getOrDefault("build", false);
        this.ffa = (Boolean)map.getOrDefault("ffa", false);
        this.eventArena = (Boolean)map.getOrDefault("eventArena", false);
        this.customMaxChangesPerTick = (Integer)map.getOrDefault("customMaxChangesPerTick", 20);
        this.pos1 = this.unwrapLocation(map.get("pos1"));
        this.pos2 = this.unwrapLocation(map.get("pos2"));
        this.center = this.unwrapLocation(map.get("center"));
        this.corner1 = this.unwrapLocation(map.get("corner1"));
        this.corner2 = this.unwrapLocation(map.get("corner2"));
        this.spawn1 = this.unwrapLocation(map.get("spawn1"));
        this.spawn2 = this.unwrapLocation(map.get("spawn2"));
        this.minimum = this.unwrapLocation(map.get("minimum"));
        this.maximum = this.unwrapLocation(map.get("maximum"));
        this.bed1 = this.unwrapLocation(map.get("bed1"));
        this.bed2 = this.unwrapLocation(map.get("bed2"));
        this.portal1 = this.unwrapLocation(map.get("portal1"));
        this.portal2 = this.unwrapLocation(map.get("portal2"));
        this.settings = (Map<String, Object>)map.getOrDefault("settings", new HashMap<String, Object>());
        this.rounds = ((Number)map.getOrDefault("rounds", 1)).intValue();
        this.deathLevel = ((Number)map.getOrDefault("deathLevel", 0.0)).doubleValue();
        if (map.containsKey("gameMode")) {
            this.gameMode = ArenaGameMode.loadFromConfig(new FakeConfigurationSection((Map)map.get("gameMode")));
        }
    }

    protected Location unwrapLocation(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            return SerializableLocation.deserializeFromString((String)obj);
        }
        if (obj instanceof Location) {
            return (Location)obj;
        }
        if (obj instanceof SerializableLocation) {
            return ((SerializableLocation)obj).toLocation();
        }
        if (obj instanceof Map) {
            return new SerializableLocation((Map)obj).toLocation();
        }
        return null;
    }

    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("name", this.name);
        map.put("displayName", this.displayName);
        map.put("kits", this.kits);
        map.put("build", this.build);
        map.put("ffa", this.ffa);
        map.put("eventArena", this.eventArena);
        map.put("customMaxChangesPerTick", this.customMaxChangesPerTick);
        if (this.pos1 != null) {
            map.put("pos1", SerializableLocation.serializeToString(this.pos1));
        }
        if (this.pos2 != null) {
            map.put("pos2", SerializableLocation.serializeToString(this.pos2));
        }
        if (this.center != null) {
            map.put("center", SerializableLocation.serializeToString(this.center));
        }
        if (this.corner1 != null) {
            map.put("corner1", SerializableLocation.serializeToString(this.corner1));
        }
        if (this.corner2 != null) {
            map.put("corner2", SerializableLocation.serializeToString(this.corner2));
        }
        if (this.spawn1 != null) {
            map.put("spawn1", SerializableLocation.serializeToString(this.spawn1));
        }
        if (this.spawn2 != null) {
            map.put("spawn2", SerializableLocation.serializeToString(this.spawn2));
        }
        if (this.minimum != null) {
            map.put("minimum", SerializableLocation.serializeToString(this.minimum));
        }
        if (this.maximum != null) {
            map.put("maximum", SerializableLocation.serializeToString(this.maximum));
        }
        if (this.bed1 != null) {
            map.put("bed1", SerializableLocation.serializeToString(this.bed1));
        }
        if (this.bed2 != null) {
            map.put("bed2", SerializableLocation.serializeToString(this.bed2));
        }
        if (this.portal1 != null) {
            map.put("portal1", SerializableLocation.serializeToString(this.portal1));
        }
        if (this.portal2 != null) {
            map.put("portal2", SerializableLocation.serializeToString(this.portal2));
        }
        map.put("settings", this.settings);
        map.put("rounds", this.rounds);
        map.put("deathLevel", this.deathLevel);
        if (this.gameMode != null) {
            map.put("gameMode", this.gameMode.serialize());
        }
        return map;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDisplayName() {
        return this.displayName;
    }

    @Override
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public Location getPos1() {
        return this.pos1;
    }

    @Override
    public void setLoc1(Location loc1) {
        this.pos1 = loc1;
    }

    @Override
    public Location getPos2() {
        return this.pos2;
    }

    @Override
    public void setLoc2(Location loc2) {
        this.pos2 = loc2;
    }

    @Override
    public Location getCenter() {
        return this.center;
    }

    @Override
    public void setCenter(Location center) {
        this.center = center;
    }

    @Override
    public Location getCorner1() {
        return this.corner1;
    }

    @Override
    public void setCorner1(Location corner1) {
        this.corner1 = corner1;
    }

    @Override
    public Location getCorner2() {
        return this.corner2;
    }

    @Override
    public void setCorner2(Location corner2) {
        this.corner2 = corner2;
    }

    @Override
    public Location getSpawn1() {
        return this.spawn1;
    }

    @Override
    public void setSpawn1(Location spawn1) {
        this.spawn1 = spawn1;
    }

    @Override
    public Location getSpawn2() {
        return this.spawn2;
    }

    @Override
    public void setSpawn2(Location spawn2) {
        this.spawn2 = spawn2;
    }

    @Override
    public Location getMinimum() {
        return this.minimum;
    }

    @Override
    public void setMinimum(Location minimum) {
        this.minimum = minimum;
    }

    @Override
    public Location getMaximum() {
        return this.maximum;
    }

    @Override
    public void setMaximum(Location maximum) {
        this.maximum = maximum;
    }

    @Override
    public List<String> getKits() {
        return this.kits;
    }

    public void addKit(String kitName) {
        if (!this.kits.contains(kitName)) {
            this.kits.add(kitName);
        }
    }

    @Override
    public void setKits(List<String> kits) {
        this.kits = new ArrayList<String>(kits);
    }

    @Override
    public boolean isBuild() {
        return this.build;
    }

    @Override
    public void setBuild(boolean build) {
        this.build = build;
    }

    @Override
    public boolean isFFA() {
        return this.ffa;
    }

    @Override
    public void setFFA(boolean ffa) {
        this.ffa = ffa;
    }

    @Override
    public boolean isEventArena() {
        return this.eventArena;
    }

    @Override
    public ItemStack getIcon() {
        return this.icon != null ? this.icon.clone() : null;
    }

    @Override
    public void setIcon(ItemStack icon) {
        this.icon = icon != null ? icon.clone() : null;
    }

    @Override
    public int getCustomMaxChangesPerTick() {
        return this.customMaxChangesPerTick;
    }

    @Override
    public void setCustomMaxChangesPerTick(int customMaxChangesPerTick) {
        this.customMaxChangesPerTick = customMaxChangesPerTick;
    }

    @Override
    public void saveForPractice() {
    }

    @Override
    public boolean removeFromPractice() {
        return true;
    }

    @Override
    public boolean canRollback() {
        return false;
    }

    @Override
    public void rollbackArena(Match match) {
    }

    @Override
    public void quickRollback() {
    }

    @Override
    public void setUsing(boolean using, Match match) {
    }

    @Override
    public void setUsing(boolean using) {
    }

    @Override
    public boolean isUsing() {
        return false;
    }

    @Override
    public boolean needsRollback() {
        return false;
    }

    @Override
    public boolean hasWall() {
        return this.corner1 != null && this.corner2 != null;
    }

    @Override
    public Match getCurrentMatch() {
        return null;
    }

    @Override
    public void setCurrentMatch(Match match) {
    }

    @Override
    public void sendPossibleWrongWorldInfo(Player player) {
    }

    @Override
    public void removeItems() {
    }

    @Override
    public Location getLoc1() {
        return this.getPos1();
    }

    @Override
    public Location getLoc2() {
        return this.getPos2();
    }

    public Map<String, Object> getSettings() {
        return this.settings;
    }

    public boolean getSetting(String key) {
        Object val = this.settings.get(key);
        return val instanceof Boolean ? (Boolean)val : false;
    }

    public void setSetting(String key, boolean value) {
        this.settings.put(key, value);
    }

    public int getRounds() {
        return this.rounds;
    }

    public void setRounds(int rounds) {
        this.rounds = rounds;
    }

    @Override
    public ArenaGameMode getGameMode() {
        return this.gameMode;
    }

    public void setGameMode(ArenaGameMode gameMode) {
        this.gameMode = gameMode;
    }

    @Override
    public double getDeathLevel() {
        return this.deathLevel;
    }

    public void setDeathLevel(double deathLevel) {
        this.deathLevel = deathLevel;
    }

    @Override
    public Location getBed1() {
        return this.bed1;
    }

    public void setBed1(Location bed1) {
        this.bed1 = bed1;
    }

    @Override
    public Location getBed2() {
        return this.bed2;
    }

    public void setBed2(Location bed2) {
        this.bed2 = bed2;
    }

    @Override
    public Location getPortal1() {
        return this.portal1;
    }

    public void setPortal1(Location portal1) {
        this.portal1 = portal1;
    }

    @Override
    public Location getPortal2() {
        return this.portal2;
    }

    public void setPortal2(Location portal2) {
        this.portal2 = portal2;
    }
}

