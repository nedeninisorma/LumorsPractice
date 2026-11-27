package me.arzolk.practice.util;

import java.util.HashMap;
import java.util.Map;
import me.arzolk.practice.util.FFARegion;
import me.arzolk.practice.util.SerializableLocation;
import org.bukkit.Location;

public class FFACuboid
extends FFARegion {
    private final Location min;
    private final Location max;

    public FFACuboid(Location l1, Location l2) {
        double minX = Math.min(l1.getX(), l2.getX());
        double minY = Math.min(l1.getY(), l2.getY());
        double minZ = Math.min(l1.getZ(), l2.getZ());
        double maxX = Math.max(l1.getX(), l2.getX());
        double maxY = Math.max(l1.getY(), l2.getY());
        double maxZ = Math.max(l1.getZ(), l2.getZ());
        this.min = new Location(l1.getWorld(), minX, minY, minZ);
        this.max = new Location(l1.getWorld(), maxX, maxY, maxZ);
    }

    @Override
    public boolean contains(Location loc) {
        if (loc.getWorld() == null || this.min.getWorld() == null || !loc.getWorld().getName().equals(this.min.getWorld().getName())) {
            return false;
        }
        return loc.getX() >= this.min.getX() && loc.getX() <= this.max.getX() && loc.getY() >= this.min.getY() && loc.getY() <= this.max.getY() && loc.getZ() >= this.min.getZ() && loc.getZ() <= this.max.getZ();
    }

    @Override
    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("min", new SerializableLocation(this.min).serialize());
        map.put("max", new SerializableLocation(this.max).serialize());
        map.put("type", "CUBOID");
        return map;
    }

    public static FFACuboid deserialize(Map<String, Object> map) {
        Location min = new SerializableLocation((Map)map.get("min")).toLocation();
        Location max = new SerializableLocation((Map)map.get("max")).toLocation();
        return new FFACuboid(min, max);
    }
}

