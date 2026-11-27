package me.arzolk.practice.util;

import java.util.HashMap;
import java.util.Map;
import me.arzolk.practice.util.FFARegion;
import me.arzolk.practice.util.SerializableLocation;
import org.bukkit.Location;

public class FFASphere
extends FFARegion {
    private final Location center;
    private final double radius;

    public FFASphere(Location center, double radius) {
        this.center = center;
        this.radius = radius;
    }

    public FFASphere(Map<String, Object> map) {
        this.center = ((SerializableLocation)map.get("center")).toLocation();
        this.radius = (Double)map.get("radius");
    }

    @Override
    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("center", new SerializableLocation(this.center));
        map.put("radius", this.radius);
        map.put("type", "SPHERE");
        return map;
    }

    @Override
    public boolean contains(Location loc) {
        if (!loc.getWorld().equals((Object)this.center.getWorld())) {
            return false;
        }
        return loc.distance(this.center) <= this.radius;
    }
}

