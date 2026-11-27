package me.arzolk.practice.util;

import java.util.LinkedList;
import java.util.Queue;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class TPSUtil {
    private static final Queue<Long> tickTimes = new LinkedList<Long>();
    private static final int TPS_SAMPLE_SIZE = 1200;

    public static void recordTick() {
        long now = System.nanoTime();
        tickTimes.offer(now);
        if (tickTimes.size() > 1200) {
            tickTimes.poll();
        }
    }

    public static double get1MinTPS() {
        if (tickTimes.size() < 2) {
            return 20.0;
        }
        LinkedList<Long> copy = new LinkedList<Long>(tickTimes);
        Long oldestObj = copy.poll();
        Long newestObj = copy.peek();
        if (oldestObj == null || newestObj == null || oldestObj == 0L) {
            return 20.0;
        }
        long oldest = oldestObj;
        long newest = newestObj;
        long elapsed = newest - oldest;
        if (elapsed <= 0L) {
            return 20.0;
        }
        double elapsedSeconds = (double)elapsed / 1.0E9;
        double tps = (double)(tickTimes.size() - 1) / elapsedSeconds;
        if (tps > 20.0) {
            tps = 20.0;
        }
        if (tps < 0.0) {
            tps = 0.0;
        }
        return tps;
    }

    public static double get1MinTPSRounded() {
        return (double)Math.round(TPSUtil.get1MinTPS() * 100.0) / 100.0;
    }

    public static void initialize(Plugin plugin) {
        if (plugin != null) {
            Bukkit.getScheduler().runTaskTimer(plugin, TPSUtil::recordTick, 0L, 1L);
        }
    }
}

