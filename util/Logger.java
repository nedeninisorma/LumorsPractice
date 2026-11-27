package me.arzolk.practice.util;

import me.arzolk.practice.PracticePlugin;

public class Logger {
    public static void info(String message) {
        PracticePlugin.getInstance().getLogger().info(message);
    }

    public static void error(String message) {
        PracticePlugin.getInstance().getLogger().severe(message);
    }

    public static void logException(String message, Exception e) {
        PracticePlugin.getInstance().getLogger().severe(message);
        e.printStackTrace();
    }
}

