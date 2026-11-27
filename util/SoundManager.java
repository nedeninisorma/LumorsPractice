package me.arzolk.practice.util;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class SoundManager {
    public static void playSound(Player player, Location location, String soundName, float volume, float pitch) {
        if (player == null || location == null || soundName == null) {
            return;
        }
        try {
            Sound sound = Sound.valueOf((String)soundName);
            player.playSound(location, sound, volume, pitch);
        } catch (IllegalArgumentException e) {
            try {
                player.playSound(location, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, volume, pitch);
            } catch (Exception exception) {
                // empty catch block
            }
        }
    }
}

