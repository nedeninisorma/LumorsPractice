package me.arzolk.practice.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.arzolk.practice.util.FFARegion;
import org.bukkit.Location;

public class FFAPolygon
extends FFARegion {
    private final List<double[]> points;

    public FFAPolygon(List<double[]> points) {
        this.points = points;
    }

    @Override
    public boolean contains(Location loc) {
        if (this.points.size() < 3) {
            return false;
        }
        double x = loc.getX();
        double z = loc.getZ();
        boolean inside = false;
        int i = 0;
        int j = this.points.size() - 1;
        while (i < this.points.size()) {
            double xi = this.points.get(i)[0];
            double zi = this.points.get(i)[1];
            double xj = this.points.get(j)[0];
            double zj = this.points.get(j)[1];
            boolean intersect = zi > z != zj > z && x < (xj - xi) * (z - zi) / (zj - zi) + xi;
            boolean bl = intersect;
            if (intersect) {
                inside = !inside;
            }
            j = i++;
        }
        return inside;
    }

    @Override
    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        ArrayList<String> serializedPoints = new ArrayList<String>();
        for (double[] p : this.points) {
            serializedPoints.add(p[0] + "," + p[1]);
        }
        map.put("points", serializedPoints);
        map.put("type", "POLYGON");
        return map;
    }

    public static FFAPolygon deserialize(Map<String, Object> map) {
        @SuppressWarnings("unchecked")
        List<String> serializedPoints = (List<String>)map.get("points");
        ArrayList<double[]> points = new ArrayList<double[]>();
        for (String s : serializedPoints) {
            String[] parts = s.split(",");
            points.add(new double[]{Double.parseDouble(parts[0]), Double.parseDouble(parts[1])});
        }
        return new FFAPolygon(points);
    }
}

