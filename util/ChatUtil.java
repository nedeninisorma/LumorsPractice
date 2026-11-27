package me.arzolk.practice.util;

import org.bukkit.ChatColor;

public class ChatUtil {
    public static String translate(String text) {
        return ChatColor.translateAlternateColorCodes((char)'&', (String)text);
    }
}

