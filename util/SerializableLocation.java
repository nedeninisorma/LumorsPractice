package me.arzolk.practice.util;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

@SerializableAs(value="SerializableLocation")
public class SerializableLocation
implements ConfigurationSerializable {
    private String world;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;

    public SerializableLocation(Location location) {
        if (location != null && location.getWorld() != null) {
            this.world = location.getWorld().getName();
            this.x = location.getX();
            this.y = location.getY();
            this.z = location.getZ();
            this.yaw = location.getYaw();
            this.pitch = location.getPitch();
        }
    }

    public SerializableLocation(Map<String, Object> map) {
        this.world = (String)map.get("world");
        this.x = ((Number)map.get("x")).doubleValue();
        this.y = ((Number)map.get("y")).doubleValue();
        this.z = ((Number)map.get("z")).doubleValue();
        this.yaw = ((Number)map.getOrDefault("yaw", Float.valueOf(0.0f))).floatValue();
        this.pitch = ((Number)map.getOrDefault("pitch", Float.valueOf(0.0f))).floatValue();
    }

    public Location toLocation() {
        if (this.world == null) {
            return null;
        }
        World w = Bukkit.getWorld((String)this.world);
        if (w == null) {
            return null;
        }
        return new Location(w, this.x, this.y, this.z, this.yaw, this.pitch);
    }

    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("world", this.world);
        map.put("x", this.x);
        map.put("y", this.y);
        map.put("z", this.z);
        map.put("yaw", Float.valueOf(this.yaw));
        map.put("pitch", Float.valueOf(this.pitch));
        return map;
    }

    public static SerializableLocation deserialize(Map<String, Object> map) {
        return new SerializableLocation(map);
    }

    public static SerializableLocation valueOf(Map<String, Object> map) {
        return SerializableLocation.deserialize(map);
    }

    public static String serializeToString(Location loc) {
        if (loc == null || loc.getWorld() == null) {
            return null;
        }
        return loc.getWorld().getName() + "," + loc.getX() + "," + loc.getY() + "," + loc.getZ() + "," + loc.getYaw() + "," + loc.getPitch();
    }

    public static Location deserializeFromString(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        String[] parts = str.split(",");
        if (parts.length < 4) {
            return null;
        }
        World world = Bukkit.getWorld((String)parts[0]);
        if (world == null) {
            return null;
        }
        double x = Double.parseDouble(parts[1]);
        double y = Double.parseDouble(parts[2]);
        double z = Double.parseDouble(parts[3]);
        float yaw = parts.length > 4 ? Float.parseFloat(parts[4]) : 0.0f;
        float pitch = parts.length > 5 ? Float.parseFloat(parts[5]) : 0.0f;
        return new Location(world, x, y, z, yaw, pitch);
    }

    public String toReadableString() {
        if (this.world == null) {
            return "null";
        }
        return this.world + ": " + String.format("%.2f", this.x) + ", " + String.format("%.2f", this.y) + ", " + String.format("%.2f", this.z);
    }
}

