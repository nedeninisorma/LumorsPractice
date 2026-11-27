package me.arzolk.practice.util;

import java.util.HashMap;
import java.util.Map;
import me.arzolk.practice.util.FFARegion;
import me.arzolk.practice.util.SerializableLocation;
import org.bukkit.Location;

public class FFACylinder
extends FFARegion {
    private final Location center;
    private final double radius;
    private final double minY;
    private final double maxY;

    public FFACylinder(Location center, double radius, double minY, double maxY) {
        this.center = center;
        this.radius = radius;
        this.minY = Math.min(minY, maxY);
        this.maxY = Math.max(minY, maxY);
    }

    public FFACylinder(Map<String, Object> map) {
        this.center = ((SerializableLocation)map.get("center")).toLocation();
        this.radius = (Double)map.get("radius");
        this.minY = (Double)map.get("minY");
        this.maxY = (Double)map.get("maxY");
    }

    @Override
    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("center", new SerializableLocation(this.center));
        map.put("radius", this.radius);
        map.put("minY", this.minY);
        map.put("maxY", this.maxY);
        map.put("type", "CYLINDER");
        return map;
    }

    @Override
    public boolean contains(Location loc) {
        double dz;
        if (!loc.getWorld().equals((Object)this.center.getWorld())) {
            return false;
        }
        if (loc.getY() < this.minY || loc.getY() > this.maxY) {
            return false;
        }
        double dx = loc.getX() - this.center.getX();
        return dx * dx + (dz = loc.getZ() - this.center.getZ()) * dz <= this.radius * this.radius;
    }
}

