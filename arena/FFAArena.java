package me.arzolk.practice.arena;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.util.FFACuboid;
import me.arzolk.practice.util.FFAPolygon;
import me.arzolk.practice.util.FFARegion;
import me.arzolk.practice.util.SerializableLocation;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public class FFAArena
extends TemplateArena {
    private final List<Location> spawns = new ArrayList<Location>();
    private final Map<Integer, String> spawnRegions = new HashMap<Integer, String>();
    private final List<String> regions = new ArrayList<String>();
    private Location lobbyLocation;
    private final List<FFARegion> breakableAreas = new ArrayList<FFARegion>();
    private ItemStack[] defaultItems;
    private ItemStack[] defaultArmor;
    private ItemStack defaultOffhand;
    private final List<FFARegion> deadlines = new ArrayList<FFARegion>();
    private final Map<Integer, SpawnConfig> spawnConfigs = new HashMap<Integer, SpawnConfig>();

    public static class SpawnConfig implements org.bukkit.configuration.serialization.ConfigurationSerializable {
        private int slot;
        private String name;
        private List<String> lore;

        public SpawnConfig(int slot, String name, List<String> lore) {
            this.slot = slot;
            this.name = name;
            this.lore = lore;
        }

        public SpawnConfig(Map<String, Object> map) {
            this.slot = (Integer)map.getOrDefault("slot", 0);
            this.name = (String)map.getOrDefault("name", "&aSpawn point");
            this.lore = (List<String>)map.getOrDefault("lore", new ArrayList<String>());
        }

        @Override
        public Map<String, Object> serialize() {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("slot", this.slot);
            map.put("name", this.name);
            map.put("lore", this.lore);
            return map;
        }

        public int getSlot() { return slot; }
        public void setSlot(int slot) { this.slot = slot; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<String> getLore() { return lore; }
        public void setLore(List<String> lore) { this.lore = lore; }
    }

    public FFAArena(String name) {
        super(name);
        this.setFFA(true);
    }

    public FFAArena(Location pos1, Location pos2) {
        this("Crystal", pos1, pos2);
    }

    public FFAArena(String name, Location pos1, Location pos2) {
        super(name);
        this.setLoc1(pos1);
        this.setLoc2(pos2);
        if (pos1 != null && pos2 != null) {
            this.setCenter(pos1.clone().add(pos2.clone()).multiply(0.5));
        }
        this.setFFA(true);
    }

    public FFAArena(Map<String, Object> map) {
        super(map);
        Object rawDeadlines;
        Object rawAreas;
        if (map.containsKey("ffa-spawns")) {
            List rawList = (List)map.get("ffa-spawns");
            for (Object obj : rawList) {
                Location loc = this.unwrapLocation(obj);
                if (loc == null) continue;
                this.spawns.add(loc);
            }
        }
        if (map.containsKey("ffa-spawn-regions")) {
            Map rawRegions = (Map)map.get("ffa-spawn-regions");
            rawRegions.forEach((k, v) -> this.spawnRegions.put(Integer.parseInt(String.valueOf(k)), (String)v));
        }
        if (map.containsKey("ffa-named-regions")) {
            this.regions.addAll((List)map.get("ffa-named-regions"));
        }
        if (map.containsKey("ffa-lobby")) {
            this.lobbyLocation = this.unwrapLocation(map.get("ffa-lobby"));
        }
        if (map.containsKey("ffa-breakable-areas") && (rawAreas = map.get("ffa-breakable-areas")) instanceof List) {
            for (Object obj : (List)rawAreas) {
                if (obj instanceof FFARegion) {
                    this.breakableAreas.add((FFARegion)obj);
                    continue;
                }
                if (!(obj instanceof Map)) continue;
                this.breakableAreas.add(this.deserializeRegion((Map)obj));
            }
        }
        if (map.containsKey("ffa-loadout-items")) {
            List<?> rawItems = (List<?>)map.get("ffa-loadout-items");
            this.defaultItems = rawItems.toArray(new ItemStack[0]);
        }
        if (map.containsKey("ffa-loadout-armor")) {
            List<?> rawArmor = (List<?>)map.get("ffa-loadout-armor");
            this.defaultArmor = rawArmor.toArray(new ItemStack[0]);
        }
        if (map.containsKey("ffa-loadout-offhand")) {
            this.defaultOffhand = (ItemStack)map.get("ffa-loadout-offhand");
        }
        if (map.containsKey("ffa-deadlines") && (rawDeadlines = map.get("ffa-deadlines")) instanceof List) {
            for (Object obj : (List)rawDeadlines) {
                if (obj instanceof FFARegion) {
                    this.deadlines.add((FFARegion)obj);
                    continue;
                }
                if (!(obj instanceof Map)) continue;
                this.deadlines.add(this.deserializeRegion((Map)obj));
            }
        }
        if (map.containsKey("ffa-spawn-configs")) {
            Map rawConfigs = (Map)map.get("ffa-spawn-configs");
            rawConfigs.forEach((k, v) -> {
                if (v instanceof Map) {
                    this.spawnConfigs.put(Integer.parseInt(String.valueOf(k)), new SpawnConfig((Map)v));
                } else if (v instanceof SpawnConfig) {
                    this.spawnConfigs.put(Integer.parseInt(String.valueOf(k)), (SpawnConfig)v);
                }
            });
        }
        this.setFFA(true);
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = super.serialize();
        ArrayList<String> serializableSpawns = new ArrayList<String>();
        for (Location loc : this.spawns) {
            if (loc == null) continue;
            serializableSpawns.add(SerializableLocation.serializeToString(loc));
        }
        map.put("ffa-spawns", serializableSpawns);
        HashMap stringRegions = new HashMap();
        this.spawnRegions.forEach((k, v) -> stringRegions.put(k.toString(), v));
        map.put("ffa-spawn-regions", stringRegions);
        if (this.lobbyLocation != null) {
            map.put("ffa-lobby", SerializableLocation.serializeToString(this.lobbyLocation));
        }
        map.put("ffa-breakable-areas", this.breakableAreas);
        map.put("ffa-deadlines", this.deadlines);
        if (this.defaultItems != null) {
            map.put("ffa-loadout-items", Arrays.asList(this.defaultItems));
        }
        if (this.defaultArmor != null) {
            map.put("ffa-loadout-armor", Arrays.asList(this.defaultArmor));
        }
        if (this.defaultOffhand != null) {
            map.put("ffa-loadout-offhand", this.defaultOffhand);
        }
        map.put("ffa-named-regions", this.regions);
        HashMap serializableConfigs = new HashMap();
        this.spawnConfigs.forEach((k, v) -> serializableConfigs.put(k.toString(), v.serialize()));
        map.put("ffa-spawn-configs", serializableConfigs);
        return map;
    }

    public void setLobbyLocation(Location loc) {
        this.lobbyLocation = loc;
    }

    public Location getLobbyLocation() {
        return this.lobbyLocation;
    }

    public void addBreakableArea(FFARegion area) {
        this.breakableAreas.add(area);
    }

    public List<FFARegion> getBreakableAreas() {
        return this.breakableAreas;
    }

    public void setLoadout(ItemStack[] items, ItemStack[] armor, ItemStack offhand) {
        this.defaultItems = items;
        this.defaultArmor = armor;
        this.defaultOffhand = offhand;
    }

    public ItemStack[] getDefaultItems() {
        return this.defaultItems;
    }

    public ItemStack[] getDefaultArmor() {
        return this.defaultArmor;
    }

    public ItemStack getDefaultOffhand() {
        return this.defaultOffhand;
    }

    public void addSpawn(Location loc, String region) {
        int index = this.spawns.size();
        this.spawns.add(loc);
        if (region != null) {
            this.spawnRegions.put(index, region);
        }
    }

    public List<String> getRegions() {
        return this.regions;
    }

    public boolean addRegion(String name) {
        if (this.regions.size() >= 12) {
            return false;
        }
        if (this.regions.contains(name)) {
            return false;
        }
        this.regions.add(name);
        return true;
    }

    public void setSpawn(int index, Location loc, String region) {
        while (this.spawns.size() <= index) {
            this.spawns.add(null);
        }
        this.spawns.set(index, loc);
        if (region != null) {
            this.spawnRegions.put(index, region);
        } else {
            this.spawnRegions.remove(index);
        }
    }

    public Location getSpawn(int index) {
        if (index < 0 || index >= this.spawns.size()) {
            return null;
        }
        return this.spawns.get(index);
    }

    public String getSpawnRegion(int index) {
        return this.spawnRegions.get(index);
    }

    public void removeSpawn(int index) {
        if (index >= 0 && index < this.spawns.size()) {
            this.spawns.set(index, null);
            this.spawnRegions.remove(index);
        }
    }

    public List<Location> getSpawns() {
        return this.spawns;
    }

    public List<Location> getSpawnsByRegion(String region) {
        ArrayList<Location> regionSpawns = new ArrayList<Location>();
        for (int i = 0; i < this.spawns.size(); ++i) {
            Location loc = this.spawns.get(i);
            if (loc == null || !region.equalsIgnoreCase(this.spawnRegions.get(i))) continue;
            regionSpawns.add(loc);
        }
        return regionSpawns;
    }

    public Location getRandomSpawn() {
        if (this.spawns.isEmpty()) {
            return this.getCenter();
        }
        return this.spawns.get((int)(Math.random() * (double)this.spawns.size()));
    }

    public void addDeadline(FFARegion region) {
        this.deadlines.add(region);
    }

    public List<FFARegion> getDeadlines() {
        return this.deadlines;
    }

    public boolean isInDeadline(Location loc) {
        for (FFARegion region : this.deadlines) {
            if (!region.contains(loc)) continue;
            return true;
        }
        return false;
    }

    public boolean isOutsideDeadline(Location loc) {
        return !this.isInDeadline(loc);
    }

    public boolean isInBreakableArea(Location loc) {
        for (FFARegion region : this.breakableAreas) {
            if (!region.contains(loc)) continue;
            return true;
        }
        return false;
    }

    public void removeBreakableArea(int index) {
        if (index >= 0 && index < this.breakableAreas.size()) {
            this.breakableAreas.remove(index);
        }
    }

    public Map<Integer, SpawnConfig> getSpawnConfigs() {
        return this.spawnConfigs;
    }

    public SpawnConfig getSpawnConfig(int index) {
        return this.spawnConfigs.get(index);
    }

    public void setSpawnConfig(int index, SpawnConfig config) {
        this.spawnConfigs.put(index, config);
    }

    private FFARegion deserializeRegion(Map<String, Object> map) {
        String type = (String)map.getOrDefault("type", "POLYGON");
        if ("POLYGON".equals(type)) {
            return FFAPolygon.deserialize(map);
        }
        if ("CUBOID".equals(type)) {
            return FFACuboid.deserialize(map);
        }
        return null;
    }
}

