package me.arzolk.practice.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PotionEffectUtil {
    public static int getPotionEffectDurability(Player player, PotionEffectType type) {
        if (player == null || type == null) {
            return 0;
        }
        PotionEffect effect = player.getPotionEffect(type);
        if (effect != null) {
            return effect.getAmplifier();
        }
        return 0;
    }
}

