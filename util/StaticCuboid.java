package me.arzolk.practice.util;

import java.util.HashMap;
import java.util.Map;
import me.arzolk.practice.util.SerializableLocation;
import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

@SerializableAs(value="StaticCuboid")
public class StaticCuboid
implements ConfigurationSerializable {
    private final Location min;
    private final Location max;

    public StaticCuboid(Location l1, Location l2) {
        this.min = new Location(l1.getWorld(), Math.min(l1.getX(), l2.getX()), Math.min(l1.getY(), l2.getY()), Math.min(l1.getZ(), l2.getZ()));
        this.max = new Location(l1.getWorld(), Math.max(l1.getX(), l2.getX()), Math.max(l1.getY(), l2.getY()), Math.max(l1.getZ(), l2.getZ()));
    }

    public StaticCuboid(Map<String, Object> map) {
        this.min = ((SerializableLocation)map.get("min")).toLocation();
        this.max = ((SerializableLocation)map.get("max")).toLocation();
    }

    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("min", new SerializableLocation(this.min));
        map.put("max", new SerializableLocation(this.max));
        return map;
    }

    public boolean contains(Location loc) {
        if (!loc.getWorld().equals((Object)this.min.getWorld())) {
            return false;
        }
        return loc.getX() >= this.min.getX() && loc.getX() <= this.max.getX() && loc.getY() >= this.min.getY() && loc.getY() <= this.max.getY() && loc.getZ() >= this.min.getZ() && loc.getZ() <= this.max.getZ();
    }
}

