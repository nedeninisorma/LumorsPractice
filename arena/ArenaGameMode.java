package me.arzolk.practice.arena;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;

public class ArenaGameMode {
    private GameModeType type = GameModeType.NORMAL;
    private boolean placeBlocks = false;
    private boolean breakBlocks = false;
    private boolean pvp = true;
    private boolean mobs = false;
    private boolean hunger = false;
    private boolean naturalRegen = true;
    private boolean fallDamage = true;
    private int rounds = 1;
    private Map<String, Object> customSettings = new HashMap<String, Object>();

    public GameModeType getType() {
        return this.type;
    }

    public void setType(GameModeType type) {
        this.type = type;
    }

    public boolean canPlaceBlocks() {
        return this.placeBlocks;
    }

    public void setPlaceBlocks(boolean placeBlocks) {
        this.placeBlocks = placeBlocks;
    }

    public boolean canBreakBlocks() {
        return this.breakBlocks;
    }

    public void setBreakBlocks(boolean breakBlocks) {
        this.breakBlocks = breakBlocks;
    }

    public boolean isPvp() {
        return this.pvp;
    }

    public void setPvp(boolean pvp) {
        this.pvp = pvp;
    }

    public boolean isMobs() {
        return this.mobs;
    }

    public void setMobs(boolean mobs) {
        this.mobs = mobs;
    }

    public boolean isHunger() {
        return this.hunger;
    }

    public void setHunger(boolean hunger) {
        this.hunger = hunger;
    }

    public boolean isNaturalRegen() {
        return this.naturalRegen;
    }

    public void setNaturalRegen(boolean naturalRegen) {
        this.naturalRegen = naturalRegen;
    }

    public boolean isFallDamage() {
        return this.fallDamage;
    }

    public void setFallDamage(boolean fallDamage) {
        this.fallDamage = fallDamage;
    }

    public int getRounds() {
        return this.rounds;
    }

    public void setRounds(int rounds) {
        this.rounds = Math.max(1, rounds);
    }

    public void setCustomSetting(String key, Object value) {
        this.customSettings.put(key, value);
    }

    public Object getCustomSetting(String key) {
        return this.customSettings.get(key);
    }

    public void saveToConfig(ConfigurationSection section) {
        section.set("type", (Object)this.type.name());
        section.set("placeBlocks", (Object)this.placeBlocks);
        section.set("breakBlocks", (Object)this.breakBlocks);
        section.set("pvp", (Object)this.pvp);
        section.set("mobs", (Object)this.mobs);
        section.set("hunger", (Object)this.hunger);
        section.set("naturalRegen", (Object)this.naturalRegen);
        section.set("fallDamage", (Object)this.fallDamage);
        section.set("rounds", (Object)this.rounds);
        if (!this.customSettings.isEmpty()) {
            ConfigurationSection customSection = section.createSection("customSettings");
            for (Map.Entry<String, Object> entry : this.customSettings.entrySet()) {
                customSection.set(entry.getKey(), entry.getValue());
            }
        }
    }

    public static ArenaGameMode loadFromConfig(ConfigurationSection section) {
        ArenaGameMode mode = new ArenaGameMode();
        if (section == null) {
            return mode;
        }
        String typeStr = section.getString("type", "NORMAL");
        try {
            mode.type = GameModeType.valueOf(typeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            mode.type = GameModeType.NORMAL;
        }
        mode.placeBlocks = section.getBoolean("placeBlocks", false);
        mode.breakBlocks = section.getBoolean("breakBlocks", false);
        mode.pvp = section.getBoolean("pvp", true);
        mode.mobs = section.getBoolean("mobs", false);
        mode.hunger = section.getBoolean("hunger", false);
        mode.naturalRegen = section.getBoolean("naturalRegen", true);
        mode.fallDamage = section.getBoolean("fallDamage", true);
        mode.rounds = section.getInt("rounds", 1);
        if (section.contains("customSettings")) {
            ConfigurationSection customSection = section.getConfigurationSection("customSettings");
            for (String key : customSection.getKeys(false)) {
                mode.customSettings.put(key, customSection.get(key));
            }
        }
        return mode;
    }

    public Map<String, Object> serialize() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("type", this.type.name());
        map.put("placeBlocks", this.placeBlocks);
        map.put("breakBlocks", this.breakBlocks);
        map.put("rounds", this.rounds);
        if (!this.customSettings.isEmpty()) {
            map.put("customSettings", new HashMap<String, Object>(this.customSettings));
        }
        return map;
    }

    public boolean isBedFight() {
        return this.type == GameModeType.BEDFIGHT || this.type == GameModeType.FIREBALLFIGHT;
    }

    public boolean isTheBridge() {
        return this.type == GameModeType.THEBRIDGE;
    }

    public boolean isSumo() {
        return this.type == GameModeType.SUMO;
    }

    public boolean isPearlFight() {
        return this.type == GameModeType.PEARLFIGHT;
    }

    public boolean isBoxing() {
        return this.type == GameModeType.BOXING;
    }

    public boolean isFireballFight() {
        return this.type == GameModeType.FIREBALLFIGHT;
    }

    public String toString() {
        return "ArenaGameMode{type=" + String.valueOf((Object)this.type) + ", placeBlocks=" + this.placeBlocks + ", breakBlocks=" + this.breakBlocks + ", rounds=" + this.rounds + "}";
    }

    public static enum GameModeType {
        NORMAL,
        BEDFIGHT,
        THEBRIDGE,
        SUMO,
        PEARLFIGHT,
        BOXING,
        FIREBALLFIGHT,
        CUSTOM;

    }
}

