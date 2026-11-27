package me.arzolk.practice.util;

import me.arzolk.practice.gui.SettingsGUI;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class SoundUtil {
    private static boolean shouldPlaySound(Player player) {
        SettingsGUI settingsGUI = SettingsGUI.getInstance();
        if (settingsGUI == null) {
            return true;
        }
        return settingsGUI.getSettings(player).isSoundsEnabled();
    }

    public static void playMatchStart(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.0f);
    }

    public static void playMatchEnd(Player player, boolean won) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        if (won) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);
        } else {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 0.8f);
            player.playSound(player.getLocation(), Sound.ENTITY_WITHER_DEATH, 0.5f, 1.0f);
        }
    }

    public static void playQueueJoin(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_WOODEN_DOOR_OPEN"), 1.0f, 1.0f);
        } catch (Exception e) {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_DOOR_OPEN"), 1.0f, 1.0f);
            } catch (Exception e2) {
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.2f);
            }
        }
    }

    public static void playDoorOpen(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_WOODEN_DOOR_OPEN"), 1.0f, 1.0f);
        } catch (Exception e) {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_DOOR_OPEN"), 1.0f, 1.0f);
            } catch (Exception e2) {
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.2f);
            }
        }
    }

    public static void playFenceGateOpen(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_FENCE_GATE_OPEN"), 1.0f, 0.9f);
            } catch (Exception e1) {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_FENCE_GATE_OPEN"), 1.0f, 1.1f);
            }
        } catch (Exception e) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.2f);
        }
    }

    public static void playQueueLeave(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.8f);
    }

    public static void playCountdown(Player player, int countdown) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        if (countdown > 0 && countdown <= 5) {
            float pitch = 1.0f + (float)(5 - countdown) * 0.2f;
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, pitch);
        }
        if (countdown == 0) {
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.5f);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f);
        }
    }

    public static void playRematch(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.5f);
    }

    public static void playPartyInvite(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.8f);
    }

    public static void playPartyJoin(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 0.7f, 1.2f);
    }

    public static void playClick(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.3f, 1.0f);
    }

    public static void playError(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 0.8f);
    }

    public static void playSuccess(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.5f);
    }

    public static void playCancel(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.8f);
    }

    public static void playPartyDisband(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"ITEM_BOTTLE_EMPTY"), 1.0f, 0.5f);
            } catch (Exception e1) {
                try {
                    player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_GLASS_BREAK"), 1.0f, 0.5f);
                } catch (Exception e2) {
                    player.playSound(player.getLocation(), Sound.ITEM_LEAD_BREAK, 1.0f, 1.0f);
                }
            }
        } catch (Exception e) {
            player.playSound(player.getLocation(), Sound.ITEM_LEAD_BREAK, 1.0f, 1.0f);
        }
    }

    public static void playKitSave(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.5f);
    }

    public static void playKitEditorOpen(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.7f, 1.0f);
    }

    public static void playPartyCreate(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"ITEM_GOAT_HORN_SOUND_0"), 1.0f, 1.0f);
            } catch (Exception e1) {
                try {
                    player.playSound(player.getLocation(), Sound.valueOf((String)"ENTITY_GOAT_HORN_CALL_0"), 1.0f, 1.0f);
                } catch (Exception e2) {
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.5f);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.7f);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
                }
            }
        } catch (Exception e) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 0.5f);
        }
    }

    public static void playMatchJoin(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.0f);
        player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 0.5f, 1.0f);
    }

    public static void playMatchWin(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_BEACON_POWER_SELECT"), 1.0f, 1.0f);
        } catch (Exception e) {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_BEACON_ACTIVATE"), 1.0f, 1.0f);
            } catch (Exception exception) {
                // empty catch block
            }
        }
        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
    }

    public static void playMatchLose(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_SCULK_SHRIEKER_BREAK"), 1.0f, 0.6f);
        } catch (Exception e) {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_SCULK_SHRIEKER_SHRIEK"), 1.0f, 0.6f);
            } catch (Exception e2) {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 0.8f);
            }
        }
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_DEATH, 0.5f, 1.0f);
    }

    public static void playCountdownTick(Player player, int countdown) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        if (countdown > 0 && countdown <= 5) {
            float pitch = 1.0f + (float)(5 - countdown) * 0.2f;
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, pitch);
        }
    }

    public static void playCountdownFinish(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_NOTE_BLOCK_CHIME"), 1.0f, 1.0f);
        } catch (Exception e) {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_NOTE_BLOCK_ICE"), 1.0f, 1.0f);
            } catch (Exception e2) {
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.5f);
            }
        }
    }

    public static void playMatchEnter(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        try {
            player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_NOTE_BLOCK_CHIME"), 1.0f, 1.0f);
        } catch (Exception e) {
            try {
                player.playSound(player.getLocation(), Sound.valueOf((String)"BLOCK_NOTE_BLOCK_ICE"), 1.0f, 1.0f);
            } catch (Exception e2) {
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
            }
        }
    }

    public static void playTournamentStart(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) {
            return;
        }
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 1.2f);
    }

    public static void playLightning(org.bukkit.Location loc) {
        loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
    }

    public static void playNote(org.bukkit.Location loc) {
        loc.getWorld().playSound(loc, Sound.BLOCK_NOTE_BLOCK_HARP, 1.0f, 1.0f);
    }

    public static void playNetherite(org.bukkit.Location loc) {
        loc.getWorld().playSound(loc, Sound.BLOCK_ANVIL_LAND, 1.0f, 0.5f);
    }

    public static void playFire(org.bukkit.Location loc) {
        loc.getWorld().playSound(loc, Sound.BLOCK_FIRE_AMBIENT, 1.0f, 1.0f);
    }

    public static void playExplode(org.bukkit.Location loc) {
        loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    public static void playFail(Player player) {
        if (!SoundUtil.shouldPlaySound(player)) return;
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
    }
}

