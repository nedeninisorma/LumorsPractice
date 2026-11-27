package me.arzolk.practice.kit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import me.arzolk.practice.arena.ArenaGameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.potion.PotionEffect;

public class Kit {
    private final String name;
    private final String displayName;
    private final Material icon;
    private final int slot;
    private final List<String> description;
    private final ItemStack[] armor;
    private final ItemStack[] inventory;
    private ItemStack offhandItem;
    private final List<PotionEffect> effects;
    private final Map<Integer, ItemStack> hotbar;
    private final Map<String, Boolean> settings;
    private int rounds = 1;
    private String trimPattern;
    private String trimMaterial;
    private String color = "#e0e0e0";
    private ArenaGameMode gameMode;

    public Kit(String name, String displayName, Material icon, int slot, List<String> description) {
        this.name = name;
        this.displayName = displayName;
        this.icon = icon;
        this.slot = slot;
        this.description = description;
        this.armor = new ItemStack[4];
        this.inventory = new ItemStack[36];
        this.effects = new ArrayList<PotionEffect>();
        this.hotbar = new HashMap<Integer, ItemStack>();
        this.settings = new HashMap<String, Boolean>();
        this.gameMode = new ArenaGameMode();
        this.initializeDefaultSettings();
    }

    private void initializeDefaultSettings() {
        this.settings.put("Bed", false);
        this.settings.put("Sumo", false);
        this.settings.put("NoHunger", true);
        this.settings.put("NoFallDamage", true);
        this.settings.put("Ranked", true);
        this.settings.put("Boxing", false);
        this.settings.put("BowShotIndicator", true);
        this.settings.put("StickFight", false);
        this.settings.put("Fireball", false);
        this.settings.put("VoidDeath", true);
        this.settings.put("Build", true);
        this.settings.put("NoRegen", false);
        this.settings.put("InstantRespawn", false);
        this.settings.put("NoItemDrop", false);
        this.settings.put("NoItemPickup", false);
        this.settings.put("AllowBlockBreak", false);
        this.settings.put("AllowBlockPlace", false);
        this.gameMode.setHunger(false);
        this.gameMode.setFallDamage(false);
        this.gameMode.setPlaceBlocks(true);
        this.gameMode.setBreakBlocks(false);
        this.gameMode.setPvp(true);
        this.gameMode.setNaturalRegen(true);
    }

    public void setSetting(String key, boolean value) {
        this.settings.put(key, value);
    }

    public boolean getSetting(String key) {
        return this.settings.getOrDefault(key, false);
    }

    public Map<String, Boolean> getSettings() {
        return new HashMap<String, Boolean>(this.settings);
    }

    public void setSettings(Map<String, Boolean> settings) {
        this.settings.clear();
        this.settings.putAll(settings);
    }

    public int getRounds() {
        return this.rounds;
    }

    public void setRounds(int rounds) {
        this.rounds = Math.max(1, rounds);
    }

    public void setArmor(int slot, ItemStack item) {
        if (slot >= 0 && slot < 4) {
            this.armor[slot] = item;
        }
    }

    public void setHotbarItem(int slot, ItemStack item) {
        if (slot >= 0 && slot < 9) {
            this.hotbar.put(slot, item);
            this.inventory[slot] = item;
        }
    }

    public void setInventoryItem(int slot, ItemStack item) {
        if (slot >= 0 && slot < 36) {
            this.inventory[slot] = item;
        }
    }

    public String getColor() {
        return this.color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void addEffect(PotionEffect effect) {
        this.effects.add(effect);
    }

    public ItemStack getIcon() {
        ItemStack item = new ItemStack(this.icon);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            Object kitName = this.name;
            if (((String)kitName).length() > 0) {
                kitName = ((String)kitName).substring(0, 1).toUpperCase() + ((String)kitName).substring(1).toLowerCase();
            }
            meta.setDisplayName("\u00a7e" + (String)kitName);
            meta.setLore(this.description);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void apply(Player player) {
        this.apply(player, true);
    }

    public void apply(Player player, boolean applyTrims) {
        this.apply(player, applyTrims, this.trimPattern, this.trimMaterial);
    }

    public void apply(Player player, boolean applyTrims, String customTrimPattern, String customTrimMaterial) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        ItemStack[] armorToApply = new ItemStack[4];
        for (int i = 0; i < this.armor.length; i++) {
            if (this.armor[i] != null) {
                armorToApply[i] = this.armor[i].clone();
                me.arzolk.practice.util.StringUtil.stripEditorLore(armorToApply[i]);
            }
        }
        player.getInventory().setArmorContents(armorToApply);

        if (applyTrims && customTrimPattern != null && customTrimMaterial != null) {
            ItemStack[] appliedArmor = player.getInventory().getArmorContents();
            for (int i = 0; i < appliedArmor.length; i++) {
                ItemStack item = appliedArmor[i];
                if (item == null || item.getType() == Material.AIR || item.getType() == Material.ARMOR_STAND || item.getType() == Material.ITEM_FRAME || !(item.getItemMeta() instanceof ArmorMeta)) continue;
                ArmorMeta meta = (ArmorMeta)item.getItemMeta();
                try {
                    TrimPattern pattern = (TrimPattern)Registry.TRIM_PATTERN.get(NamespacedKey.minecraft((String)customTrimPattern.toLowerCase(Locale.ENGLISH)));
                    TrimMaterial material = (TrimMaterial)Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft((String)customTrimMaterial.toLowerCase(Locale.ENGLISH)));
                    if (pattern == null || material == null) continue;
                    meta.setTrim(new ArmorTrim(material, pattern));
                    item.setItemMeta((ItemMeta)meta);
                } catch (Exception exception) {
                    // empty catch block
                }
            }
        }
        for (int i = 0; i < this.inventory.length; ++i) {
            ItemStack item = this.inventory[i];
            if (item == null || item.getType() == Material.AIR || item.getType() == Material.ARMOR_STAND || item.getType() == Material.ITEM_FRAME) continue;
            ItemStack clone = item.clone();
            me.arzolk.practice.util.StringUtil.stripEditorLore(clone);
            player.getInventory().setItem(i, clone);
        }
        if (this.offhandItem != null && this.offhandItem.getType() != Material.AIR && this.offhandItem.getType() != Material.ARMOR_STAND && this.offhandItem.getType() != Material.ITEM_FRAME) {
            ItemStack clone = this.offhandItem.clone();
            me.arzolk.practice.util.StringUtil.stripEditorLore(clone);
            player.getInventory().setItemInOffHand(clone);
        }
        this.effects.forEach(effect -> player.addPotionEffect(effect));
        player.updateInventory();
    }

    public void apply(Player player, ItemStack[] armor, ItemStack[] inventory, ItemStack offhand) {
        player.getInventory().setArmorContents(armor);
        player.getInventory().setContents(inventory);
        player.getInventory().setItemInOffHand(offhand);
        this.effects.forEach(arg_0 -> player.addPotionEffect(arg_0));
        player.updateInventory();
    }

    public boolean isEmpty() {
        for (ItemStack item : this.armor) {
            if (item == null || item.getType() == Material.AIR) continue;
            return false;
        }
        for (ItemStack item : this.inventory) {
            if (item == null || item.getType() == Material.AIR) continue;
            return false;
        }
        return this.offhandItem == null || this.offhandItem.getType() == Material.AIR;
    }

    public String getName() {
        return this.name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public int getSlot() {
        return this.slot;
    }

    public List<String> getDescription() {
        return this.description;
    }

    public ItemStack[] getArmor() {
        return (ItemStack[])this.armor.clone();
    }

    public ItemStack[] getInventory() {
        return (ItemStack[])this.inventory.clone();
    }

    public List<PotionEffect> getEffects() {
        return new ArrayList<PotionEffect>(this.effects);
    }

    public void setArmorContents(ItemStack[] armor) {
        if (armor != null && armor.length == 4) {
            System.arraycopy(armor, 0, this.armor, 0, 4);
        }
    }

    public void setInventoryContents(ItemStack[] inventory) {
        if (inventory != null) {
            int i;
            int length = Math.min(inventory.length, 36);
            for (i = 0; i < length; ++i) {
                this.inventory[i] = inventory[i] != null ? inventory[i].clone() : null;
            }
            for (i = length; i < 36; ++i) {
                this.inventory[i] = null;
            }
        }
    }

    public void clearEffects() {
        this.effects.clear();
    }

    public ItemStack getOffhandItem() {
        return this.offhandItem != null ? this.offhandItem.clone() : null;
    }

    public void setOffhandItem(ItemStack offhandItem) {
        this.offhandItem = offhandItem != null ? offhandItem.clone() : null;
    }

    public HashSet<Material> getBlocks() {
        HashSet<Material> blocks = new HashSet<Material>();
        if (this.getSetting("Build")) {
            blocks.add(Material.DIRT);
            blocks.add(Material.SAND);
            blocks.add(Material.GRAVEL);
            blocks.add(Material.COBBLESTONE);
            blocks.add(Material.STONE);
            blocks.add(Material.OAK_PLANKS);
            blocks.add(Material.GLASS);
            blocks.add(Material.WHITE_WOOL);
            blocks.add(Material.OAK_LOG);
            blocks.add(Material.DARK_OAK_LOG);
            blocks.add(Material.OAK_LEAVES);
            blocks.add(Material.DARK_OAK_LEAVES);
            blocks.add(Material.STONE_BRICKS);
            blocks.add(Material.BRICKS);
            blocks.add(Material.NETHERRACK);
            blocks.add(Material.OBSIDIAN);
            blocks.add(Material.COBBLESTONE_STAIRS);
            blocks.add(Material.STONE_STAIRS);
            blocks.add(Material.OAK_STAIRS);
        }
        return blocks;
    }

    public boolean isBuild() {
        return this.getSetting("Build");
    }

    public void setBuild(boolean value) {
        this.setSetting("Build", value);
    }

    public boolean isHorse() {
        return !this.getSetting("NoHorse") && this.inventory != null && this.armor != null;
    }

    public String getTrimPattern() {
        return this.trimPattern;
    }

    public void setTrimPattern(String trimPattern) {
        this.trimPattern = trimPattern;
    }

    public String getTrimMaterial() {
        return this.trimMaterial;
    }

    public void setTrimMaterial(String trimMaterial) {
        this.trimMaterial = trimMaterial;
    }

    public ArenaGameMode getGameMode() {
        return this.gameMode;
    }

    public void setGameMode(ArenaGameMode gameMode) {
        this.gameMode = gameMode;
    }
}

