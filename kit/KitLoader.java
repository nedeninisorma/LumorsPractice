package me.arzolk.practice.kit;

import java.io.File;
import java.util.List;
import java.util.Map;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class KitLoader {
    private final PracticePlugin plugin;

    public KitLoader(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void loadKitsFromYML(Map<String, Kit> kits) {
        YamlConfiguration kitsConfig = YamlConfiguration.loadConfiguration((File)new File(this.plugin.getDataFolder(), "kits.yml"));
        ConfigurationSection kitsSection = kitsConfig.getConfigurationSection("kits");
        if (kitsSection == null) {
            this.plugin.getLogger().warning("kits.yml dosyas\u0131nda 'kits' b\u00f6l\u00fcm\u00fc bulunamad\u0131!");
            return;
        }
        for (String kitName : kitsSection.getKeys(false)) {
            try {
                Kit kit = this.loadKit(kitName, kitsSection.getConfigurationSection(kitName));
                if (kit == null) continue;
                kits.put(kitName.toLowerCase(), kit);
                this.plugin.getLogger().info("Kit y\u00fcklendi: " + kitName);
            } catch (Exception e) {
                this.plugin.getLogger().severe("Kit y\u00fcklenirken hata: " + kitName);
                e.printStackTrace();
            }
        }
    }

    private Kit loadKit(String name, ConfigurationSection section) {
        ConfigurationSection itemsSection;
        ConfigurationSection armorSection;
        String displayName = name;
        String iconStr = section.getString("icon", "DIAMOND_SWORD");
        Material icon = Material.valueOf((String)iconStr.toUpperCase());
        int slot = section.getInt("slot", 0);
        List description = section.getStringList("description");
        Kit kit = new Kit(name, displayName, icon, slot, description);
        kit.setTrimPattern(section.getString("trim-pattern"));
        kit.setTrimMaterial(section.getString("trim-material"));
        kit.setColor(section.getString("color", "#e0e0e0"));
        if (section.contains("gameMode")) {
            ConfigurationSection gmSection = section.getConfigurationSection("gameMode");
            kit.setGameMode(ArenaGameMode.loadFromConfig(gmSection));
        }
        if ((armorSection = section.getConfigurationSection("armor")) != null) {
            kit.setArmor(3, armorSection.getItemStack("helmet"));
            kit.setArmor(2, armorSection.getItemStack("chestplate"));
            kit.setArmor(1, armorSection.getItemStack("leggings"));
            kit.setArmor(0, armorSection.getItemStack("boots"));
        }
        if ((itemsSection = section.getConfigurationSection("items")) != null) {
            for (Object slotStr : itemsSection.getKeys(false)) {
                try {
                    int itemSlot = Integer.parseInt((String)slotStr);
                    ItemStack item = itemsSection.getItemStack((String)slotStr);
                    if (item == null) continue;
                    kit.setInventoryItem(itemSlot, item);
                } catch (NumberFormatException e) {
                    this.plugin.getLogger().warning("Ge\u00e7ersiz slot numaras\u0131: " + (String)slotStr);
                }
            }
        }
        if (section.contains("offhand")) {
            kit.setOffhandItem(section.getItemStack("offhand"));
        }
        List<Map<?, ?>> effectsList = (List<Map<?, ?>>)section.getMapList("effects");
        for (Map<?, ?> effectMap : effectsList) {
            try {
                String typeStr = (String)effectMap.get("type");
                Object levelObj = effectMap.get("level");
                Object durationObj = effectMap.get("duration");
                int level = levelObj instanceof Integer ? (Integer)levelObj : 1;
                int duration = durationObj instanceof Integer ? (Integer)durationObj : -1;
                int n = duration;
                PotionEffectType type = PotionEffectType.getByName((String)typeStr.toUpperCase());
                if (type == null) continue;
                int finalDuration = duration == -1 ? Integer.MAX_VALUE : duration * 20;
                kit.addEffect(new PotionEffect(type, finalDuration, level - 1, false, false));
            } catch (Exception e) {
                this.plugin.getLogger().warning("Effect y\u00fcklenirken hata: " + e.getMessage());
            }
        }
        kit.setRounds(section.getInt("rounds", 1));
        ConfigurationSection settingsSection = section.getConfigurationSection("settings");
        if (settingsSection != null) {
            for (String key : settingsSection.getKeys(false)) {
                if (key.equalsIgnoreCase("Lives") || key.equalsIgnoreCase("Rounds")) continue;
                boolean value = settingsSection.getBoolean(key, false);
                kit.setSetting(key, value);
            }
        }
        return kit;
    }
}

