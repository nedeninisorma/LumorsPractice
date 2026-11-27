package me.arzolk.practice.util;

import java.util.Random;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationUtil {
    private static final Random random = new Random();

    public static boolean isInregion(Location loc, Location corner1, Location corner2) {
        if (loc == null || corner1 == null || corner2 == null) {
            return false;
        }
        if (!loc.getWorld().getName().equals(corner1.getWorld().getName()) || !loc.getWorld().getName().equals(corner2.getWorld().getName())) {
            return false;
        }
        int minX = Math.min(corner1.getBlockX(), corner2.getBlockX());
        int maxX = Math.max(corner1.getBlockX(), corner2.getBlockX());
        int minY = Math.min(corner1.getBlockY(), corner2.getBlockY());
        int maxY = Math.max(corner1.getBlockY(), corner2.getBlockY());
        int minZ = Math.min(corner1.getBlockZ(), corner2.getBlockZ());
        int maxZ = Math.max(corner1.getBlockZ(), corner2.getBlockZ());
        return loc.getBlockX() >= minX && loc.getBlockX() <= maxX && loc.getBlockY() >= minY && loc.getBlockY() <= maxY && loc.getBlockZ() >= minZ && loc.getBlockZ() <= maxZ;
    }

    public static Location randomLocation(Location center, int radius, boolean includeY) {
        if (center == null) {
            return null;
        }
        World world = center.getWorld();
        double x = center.getX() + (random.nextDouble() - 0.5) * (double)radius * 2.0;
        double y = includeY ? center.getY() + (random.nextDouble() - 0.5) * (double)radius * 2.0 : center.getY();
        double z = center.getZ() + (random.nextDouble() - 0.5) * (double)radius * 2.0;
        return new Location(world, x, y, z);
    }
}

