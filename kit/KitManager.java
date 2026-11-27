package me.arzolk.practice.kit;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.kit.KitLoader;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class KitManager {
    private final PracticePlugin plugin;
    private final Map<String, Kit> kits;

    public KitManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.kits = new HashMap<String, Kit>();
    }

    public void loadKits() {
        this.kits.clear();
        try {
            KitLoader loader = new KitLoader(this.plugin);
            loader.loadKitsFromYML(this.kits);
            if (!this.kits.isEmpty()) {
                this.plugin.getLogger().info("YML'den y\u00fcklendi: " + this.kits.size() + " kit");
                return;
            }
        } catch (Exception e) {
            this.plugin.getLogger().warning("YML'den kit y\u00fcklenirken hata, varsay\u0131lan kitler y\u00fckleniyor: " + e.getMessage());
        }
        this.plugin.getLogger().info("Varsay\u0131lan kitler y\u00fckleniyor...");
        this.createMaceKit();
        this.createSwordKit();
        this.createCrystalKit();
        this.createCrystalFFAKit();
        this.createCrystalLayout1();
        this.createCrystalLayout2();
        this.createCrystalLayout3();
        this.createCrystalLayout4();
        this.createDiamondSMPKit();
        this.createUHCKit();
        this.createAxeKit();
        this.createNethPotKit();
        this.createSMPKit();
        this.createFireballMaceKit();
        this.createCartKit();
        this.createFireballFightKit();
        this.createBridgeKit();
        this.createBedFightKit();
        this.createCreeperKit();
        this.createShieldlessUHCKit();
        this.createPearlFightKit();
        this.createSumoKit();
        this.createSkyWarsKit();
        this.createDiamondPotionKit();
        this.plugin.getLogger().info("Y\u00fcklendi: " + this.kits.size() + " kit");
    }

    private void createMaceKit() {
        Kit kit = new Kit("mace", "\u00a76\u00a7lMace", Material.MACE, 0, Arrays.asList("\u00a77Modern mace kiti", "\u00a77G\u00fc\u00e7l\u00fc sald\u0131r\u0131lar i\u00e7in"));
        kit.setArmor(3, this.createItem(Material.NETHERITE_HELMET, "\u00a76Mace Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(2, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a76Mace Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(1, this.createItem(Material.NETHERITE_LEGGINGS, "\u00a76Mace Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(0, this.createItem(Material.NETHERITE_BOOTS, "\u00a76Mace Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.MACE, "\u00a76\u00a7lMace", Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.END_CRYSTAL, "\u00a7dCrystal", 64));
        kit.setHotbarItem(2, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(3, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 64));
        kit.setHotbarItem(4, this.createItem(Material.OBSIDIAN, "\u00a78Obsidian", 64));
        kit.setHotbarItem(5, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.setHotbarItem(6, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(7, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(8, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("mace", kit);
    }

    private void createSwordKit() {
        Kit kit = new Kit("sword", "\u00a7b\u00a7lSword", Material.DIAMOND_SWORD, 1, Arrays.asList("\u00a77Klasik sword kiti", "\u00a77H\u0131zl\u0131 ve etkili"));
        kit.setArmor(3, this.createItem(Material.DIAMOND_HELMET, "\u00a7bSword Helmet", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3));
        kit.setArmor(2, this.createItem(Material.DIAMOND_CHESTPLATE, "\u00a7bSword Chestplate", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3));
        kit.setArmor(1, this.createItem(Material.DIAMOND_LEGGINGS, "\u00a7bSword Leggings", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3));
        kit.setArmor(0, this.createItem(Material.DIAMOND_BOOTS, "\u00a7bSword Boots", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lSword", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(2, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 32));
        kit.setHotbarItem(3, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(4, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(5, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(6, this.createItem(Material.LAVA_BUCKET, "\u00a7cLava Bucket", 1));
        kit.setHotbarItem(7, this.createItem(Material.OBSIDIAN, "\u00a78Obsidian", 32));
        kit.setHotbarItem(8, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        this.kits.put("sword", kit);
    }

    private void createCrystalKit() {
        Kit kit = new Kit("crystal", "\u00a7d\u00a7lCrystal", Material.END_CRYSTAL, 2, Arrays.asList("\u00a77Crystal PvP kiti", "\u00a77Y\u00fcksek hasar i\u00e7in"));
        kit.setArmor(3, this.createItem(Material.NETHERITE_HELMET, "\u00a7dCrystal Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(2, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a7dCrystal Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(1, this.createItem(Material.NETHERITE_LEGGINGS, "\u00a7dCrystal Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(0, this.createItem(Material.NETHERITE_BOOTS, "\u00a7dCrystal Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.NETHERITE_SWORD, "\u00a7d\u00a7lCrystal Sword", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.END_CRYSTAL, "\u00a7dCrystal", 64));
        kit.setHotbarItem(2, this.createItem(Material.OBSIDIAN, "\u00a78Obsidian", 64));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(4, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 64));
        kit.setHotbarItem(5, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.setHotbarItem(6, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(7, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(8, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("crystal", kit);
    }

    private void createCrystalFFAKit() {
        Kit kit = new Kit("crystal_ffa", "\u00a7d\u00a7lCrystal FFA", Material.END_CRYSTAL, 19, Arrays.asList("\u00a77Crystal FFA kiti", "\u00a77FFA m\u00fccadelesi i\u00e7in"));
        kit.setArmor(3, this.createItem(Material.NETHERITE_HELMET, "\u00a7dCrystal Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(2, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a7dCrystal Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(1, this.createItem(Material.NETHERITE_LEGGINGS, "\u00a7dCrystal Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(0, this.createItem(Material.NETHERITE_BOOTS, "\u00a7dCrystal Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.NETHERITE_SWORD, "\u00a7d\u00a7lCrystal Sword", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.END_CRYSTAL, "\u00a7dCrystal", 64));
        kit.setHotbarItem(2, this.createItem(Material.OBSIDIAN, "\u00a78Obsidian", 64));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(4, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 64));
        kit.setHotbarItem(5, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.setHotbarItem(6, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(7, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(8, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("crystal_ffa", kit);
    }

    private void createCrystalLayout1() {
        Kit kit = this.getKit("crystal");
        if (kit == null) return;
        Kit layout = new Kit("crystal_1", "Layout 1", Material.BOOK, -1, new ArrayList<>());
        layout.setArmorContents(kit.getArmor());
        layout.setInventoryContents(kit.getInventory());
        layout.setOffhandItem(kit.getOffhandItem());
        this.kits.put("crystal_1", layout);
    }

    private void createCrystalLayout2() {
        Kit kit = this.getKit("crystal");
        if (kit == null) return;
        Kit layout = new Kit("crystal_2", "Layout 2", Material.BOOK, -1, new ArrayList<>());
        layout.setArmorContents(kit.getArmor());
        layout.setInventoryContents(kit.getInventory());
        // Switch slot 1 and 2 (Crystal and Obsidian)
        ItemStack slot1 = layout.getInventory()[1];
        ItemStack slot2 = layout.getInventory()[2];
        layout.setInventoryItem(1, slot2);
        layout.setInventoryItem(2, slot1);
        layout.setOffhandItem(kit.getOffhandItem());
        this.kits.put("crystal_2", layout);
    }

    private void createCrystalLayout3() {
        Kit kit = this.getKit("crystal");
        if (kit == null) return;
        Kit layout = new Kit("crystal_3", "Layout 3", Material.BOOK, -1, new ArrayList<>());
        layout.setArmorContents(kit.getArmor());
        layout.setInventoryContents(kit.getInventory());
        // Switch Sword(0) with Totem(5)
        ItemStack slot0 = layout.getInventory()[0];
        ItemStack slot5 = layout.getInventory()[5];
        layout.setInventoryItem(0, slot5);
        layout.setInventoryItem(5, slot0);
        layout.setOffhandItem(kit.getOffhandItem());
        this.kits.put("crystal_3", layout);
    }

    private void createCrystalLayout4() {
        Kit kit = this.getKit("crystal");
        if (kit == null) return;
        Kit layout = new Kit("crystal_4", "Layout 4", Material.BOOK, -1, new ArrayList<>());
        layout.setArmorContents(kit.getArmor());
        layout.setInventoryContents(kit.getInventory());
        // Move crystals to 0
        ItemStack slot0 = layout.getInventory()[0];
        ItemStack slot1 = layout.getInventory()[1];
        layout.setInventoryItem(0, slot1);
        layout.setInventoryItem(1, slot0);
        layout.setOffhandItem(kit.getOffhandItem());
        this.kits.put("crystal_4", layout);
    }

    private void createDiamondSMPKit() {
        Kit kit = new Kit("diamondsmp", "\u00a7b\u00a7lDiamond SMP", Material.DIAMOND, 3, Arrays.asList("\u00a77SMP tarz\u0131 diamond kit", "\u00a77Survival i\u00e7in"));
        kit.setArmor(3, this.createItem(Material.DIAMOND_HELMET, "\u00a7bDiamond SMP Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(2, this.createItem(Material.DIAMOND_CHESTPLATE, "\u00a7bDiamond SMP Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(1, this.createItem(Material.DIAMOND_LEGGINGS, "\u00a7bDiamond SMP Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(0, this.createItem(Material.DIAMOND_BOOTS, "\u00a7bDiamond SMP Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lDiamond Sword", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.BOW, "\u00a76Bow", Enchantment.POWER, 5, Enchantment.INFINITY, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(2, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(4, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 32));
        kit.setHotbarItem(5, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(6, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(7, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(8, this.createItem(Material.COOKED_BEEF, "\u00a76Cooked Beef", 64));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("diamondsmp", kit);
    }

    private void createUHCKit() {
        Kit kit = new Kit("uhc", "\u00a7c\u00a7lUHC", Material.GOLDEN_APPLE, 4, Arrays.asList("\u00a77UHC tarz\u0131 kit", "\u00a77Zorlu m\u00fccadele"));
        kit.setArmor(3, this.createItem(Material.IRON_HELMET, "\u00a7cUHC Helmet", Enchantment.PROTECTION, 2, Enchantment.UNBREAKING, 2));
        kit.setArmor(2, this.createItem(Material.IRON_CHESTPLATE, "\u00a7cUHC Chestplate", Enchantment.PROTECTION, 2, Enchantment.UNBREAKING, 2));
        kit.setArmor(1, this.createItem(Material.IRON_LEGGINGS, "\u00a7cUHC Leggings", Enchantment.PROTECTION, 2, Enchantment.UNBREAKING, 2));
        kit.setArmor(0, this.createItem(Material.IRON_BOOTS, "\u00a7cUHC Boots", Enchantment.PROTECTION, 2, Enchantment.UNBREAKING, 2, Enchantment.FEATHER_FALLING, 2));
        kit.setHotbarItem(0, this.createItem(Material.IRON_SWORD, "\u00a7c\u00a7lUHC Sword", Enchantment.SHARPNESS, 3, Enchantment.UNBREAKING, 2));
        kit.setHotbarItem(1, this.createItem(Material.BOW, "\u00a76Bow", Enchantment.POWER, 3, Enchantment.UNBREAKING, 2));
        kit.setHotbarItem(2, this.createItem(Material.ARROW, "\u00a77Arrow", 64));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 32));
        kit.setHotbarItem(4, this.createItem(Material.COOKED_BEEF, "\u00a76Cooked Beef", 64));
        kit.setHotbarItem(5, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(6, this.createItem(Material.LAVA_BUCKET, "\u00a7cLava Bucket", 1));
        kit.setHotbarItem(7, this.createItem(Material.FLINT_AND_STEEL, "\u00a77Flint and Steel", 1));
        kit.setHotbarItem(8, this.createItem(Material.COBBLESTONE, "\u00a77Cobblestone", 64));
        this.kits.put("uhc", kit);
    }

    private void createAxeKit() {
        Kit kit = new Kit("axe", "\u00a7e\u00a7lAxe", Material.NETHERITE_AXE, 5, Arrays.asList("\u00a77Axe PvP kiti", "\u00a77G\u00fc\u00e7l\u00fc k\u0131r\u0131c\u0131"));
        kit.setArmor(3, this.createItem(Material.NETHERITE_HELMET, "\u00a7eAxe Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(2, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a7eAxe Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(1, this.createItem(Material.NETHERITE_LEGGINGS, "\u00a7eAxe Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(0, this.createItem(Material.NETHERITE_BOOTS, "\u00a7eAxe Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.NETHERITE_AXE, "\u00a7e\u00a7lAxe", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(2, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 64));
        kit.setHotbarItem(3, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(4, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(5, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.setHotbarItem(6, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(7, this.createItem(Material.OBSIDIAN, "\u00a78Obsidian", 32));
        kit.setHotbarItem(8, this.createItem(Material.END_CRYSTAL, "\u00a7dCrystal", 32));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("axe", kit);
    }

    private void createNethPotKit() {
        Kit kit = new Kit("netheritepotion", "\u00a74\u00a7lNetherite Potion", Material.NETHERITE_INGOT, 6, Arrays.asList("\u00a77Netherite potion kiti", "\u00a77G\u00fc\u00e7l\u00fc iksirler"));
        kit.setArmor(3, this.createItem(Material.NETHERITE_HELMET, "\u00a74Netherite Potion Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(2, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a74Netherite Potion Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(1, this.createItem(Material.NETHERITE_LEGGINGS, "\u00a74Netherite Potion Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3));
        kit.setArmor(0, this.createItem(Material.NETHERITE_BOOTS, "\u00a74Netherite Potion Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.NETHERITE_SWORD, "\u00a74\u00a7lNetherite Potion Sword", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.SPLASH_POTION, "\u00a7cSplash Potion", 64));
        kit.setHotbarItem(2, this.createItem(Material.SPLASH_POTION, "\u00a75Splash Potion", 64));
        kit.setHotbarItem(3, this.createItem(Material.SPLASH_POTION, "\u00a7aSplash Potion", 64));
        kit.setHotbarItem(4, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(5, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 32));
        kit.setHotbarItem(6, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(7, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(8, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("netheritepotion", kit);
    }

    private void createSMPKit() {
        Kit kit = new Kit("smp", "\u00a7a\u00a7lSMP", Material.GRASS_BLOCK, 7, Arrays.asList("\u00a77SMP tarz\u0131 kit", "\u00a77Survival i\u00e7in"));
        kit.setArmor(3, this.createItem(Material.DIAMOND_HELMET, "\u00a7aSMP Helmet", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(2, this.createItem(Material.DIAMOND_CHESTPLATE, "\u00a7aSMP Chestplate", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(1, this.createItem(Material.DIAMOND_LEGGINGS, "\u00a7aSMP Leggings", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(0, this.createItem(Material.DIAMOND_BOOTS, "\u00a7aSMP Boots", Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.FEATHER_FALLING, 3));
        kit.setHotbarItem(0, this.createItem(Material.DIAMOND_SWORD, "\u00a7a\u00a7lSMP Sword", Enchantment.SHARPNESS, 4, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.BOW, "\u00a76Bow", Enchantment.POWER, 4, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(2, this.createItem(Material.ARROW, "\u00a77Arrow", 64));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(4, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 16));
        kit.setHotbarItem(5, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 8));
        kit.setHotbarItem(6, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 32));
        kit.setHotbarItem(7, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(8, this.createItem(Material.COOKED_BEEF, "\u00a76Cooked Beef", 64));
        this.kits.put("smp", kit);
    }

    private void createFireballMaceKit() {
        Kit kit = new Kit("fireballmace", "\u00a7c\u00a7lFireball Mace", Material.FIRE_CHARGE, 8, Arrays.asList("\u00a77Fireball mace kiti", "\u00a77Patlay\u0131c\u0131 g\u00fc\u00e7"));
        kit.setArmor(3, this.createItem(Material.NETHERITE_HELMET, "\u00a7cFireball Mace Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(2, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a7cFireball Mace Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(1, this.createItem(Material.NETHERITE_LEGGINGS, "\u00a7cFireball Mace Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4));
        kit.setArmor(0, this.createItem(Material.NETHERITE_BOOTS, "\u00a7cFireball Mace Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.BLAST_PROTECTION, 4, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.MACE, "\u00a7c\u00a7lFireball Mace", Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.FIRE_CHARGE, "\u00a7cFireball", 64));
        kit.setHotbarItem(2, this.createItem(Material.END_CRYSTAL, "\u00a7dCrystal", 64));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(4, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 64));
        kit.setHotbarItem(5, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.setHotbarItem(6, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(7, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(8, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("fireballmace", kit);
    }

    private void createCartKit() {
        Kit kit = new Kit("cart", "\u00a75\u00a7lCart", Material.MINECART, 9, Arrays.asList("\u00a77Cart kiti", "\u00a77H\u0131zl\u0131 ve \u00e7evik"));
        kit.setArmor(3, this.createItem(Material.DIAMOND_HELMET, "\u00a75Cart Helmet", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(2, this.createItem(Material.DIAMOND_CHESTPLATE, "\u00a75Cart Chestplate", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(1, this.createItem(Material.DIAMOND_LEGGINGS, "\u00a75Cart Leggings", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        kit.setArmor(0, this.createItem(Material.DIAMOND_BOOTS, "\u00a75Cart Boots", Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.FEATHER_FALLING, 4));
        kit.setHotbarItem(0, this.createItem(Material.DIAMOND_SWORD, "\u00a75\u00a7lCart Sword", Enchantment.SHARPNESS, 5, Enchantment.MENDING, 1, Enchantment.UNBREAKING, 3));
        kit.setHotbarItem(1, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(2, this.createItem(Material.ENCHANTED_GOLDEN_APPLE, "\u00a76Enchanted Golden Apple", 32));
        kit.setHotbarItem(3, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 16));
        kit.setHotbarItem(4, this.createItem(Material.EXPERIENCE_BOTTLE, "\u00a7aXP Bottle", 64));
        kit.setHotbarItem(5, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(6, this.createItem(Material.LAVA_BUCKET, "\u00a7cLava Bucket", 1));
        kit.setHotbarItem(7, this.createItem(Material.OBSIDIAN, "\u00a78Obsidian", 32));
        kit.setHotbarItem(8, this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7eTotem", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2, false, false));
        kit.addEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 1, false, false));
        this.kits.put("cart", kit);
    }

    private void createFireballFightKit() {
        Kit kit = new Kit("fireballfight", "\u00a7c\u00a7lFireball Fight", Material.FIRE_CHARGE, 10, Arrays.asList("\u00a77Fireball sava\u015f\u0131", "\u00a77Ate\u015f toplar\u0131 ile sava\u015f"));
        kit.setArmor(3, this.createItem(Material.IRON_HELMET, "\u00a7cFireball Helmet", Enchantment.PROTECTION, 2));
        kit.setArmor(2, this.createItem(Material.IRON_CHESTPLATE, "\u00a7cFireball Chestplate", Enchantment.PROTECTION, 2));
        kit.setArmor(1, this.createItem(Material.IRON_LEGGINGS, "\u00a7cFireball Leggings", Enchantment.PROTECTION, 2));
        kit.setArmor(0, this.createItem(Material.IRON_BOOTS, "\u00a7cFireball Boots", Enchantment.PROTECTION, 2));
        kit.setHotbarItem(0, this.createItem(Material.IRON_SWORD, "\u00a7c\u00a7lFireball Sword", Enchantment.SHARPNESS, 2));
        kit.setHotbarItem(1, this.createItem(Material.FIRE_CHARGE, "\u00a7cFireball", 64));
        kit.setHotbarItem(2, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 32));
        kit.setHotbarItem(3, this.createItem(Material.BOW, "\u00a77Bow", Enchantment.INFINITY, 1));
        kit.setHotbarItem(4, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        kit.setHotbarItem(5, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("fireballfight", kit);
    }

    private void createBridgeKit() {
        Kit kit = new Kit("bridge", "\u00a7b\u00a7lBridge", Material.OAK_PLANKS, 11, Arrays.asList("\u00a77Bridge kiti", "\u00a77K\u00f6pr\u00fc in\u015fa et ve sava\u015f"));
        kit.setArmor(3, this.createItem(Material.IRON_HELMET, "\u00a7bBridge Helmet", Enchantment.PROTECTION, 1));
        kit.setArmor(2, this.createItem(Material.IRON_CHESTPLATE, "\u00a7bBridge Chestplate", Enchantment.PROTECTION, 1));
        kit.setArmor(1, this.createItem(Material.IRON_LEGGINGS, "\u00a7bBridge Leggings", Enchantment.PROTECTION, 1));
        kit.setArmor(0, this.createItem(Material.IRON_BOOTS, "\u00a7bBridge Boots", Enchantment.PROTECTION, 1));
        kit.setHotbarItem(0, this.createItem(Material.IRON_SWORD, "\u00a7b\u00a7lBridge Sword", Enchantment.SHARPNESS, 1));
        kit.setHotbarItem(1, this.createItem(Material.OAK_PLANKS, "\u00a77Planks", 64));
        kit.setHotbarItem(2, this.createItem(Material.STICK, "\u00a77Stick", 1));
        kit.setHotbarItem(3, this.createItem(Material.BOW, "\u00a77Bow", Enchantment.INFINITY, 1));
        kit.setHotbarItem(4, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        kit.setHotbarItem(5, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 16));
        this.kits.put("bridge", kit);
    }

    private void createBedFightKit() {
        Kit kit = new Kit("bedfight", "\u00a7d\u00a7lBedFight", Material.RED_BED, 12, Arrays.asList("\u00a77BedFight kiti", "\u00a77Yata\u011f\u0131 koru ve kazan"));
        kit.setArmor(3, this.createItem(Material.LEATHER_HELMET, "\u00a7dBedFight Helmet", Enchantment.PROTECTION, 1));
        kit.setArmor(2, this.createItem(Material.LEATHER_CHESTPLATE, "\u00a7dBedFight Chestplate", Enchantment.PROTECTION, 1));
        kit.setArmor(1, this.createItem(Material.LEATHER_LEGGINGS, "\u00a7dBedFight Leggings", Enchantment.PROTECTION, 1));
        kit.setArmor(0, this.createItem(Material.LEATHER_BOOTS, "\u00a7dBedFight Boots", Enchantment.PROTECTION, 1));
        kit.setHotbarItem(0, this.createItem(Material.WOODEN_SWORD, "\u00a7d\u00a7lBedFight Sword", Enchantment.SHARPNESS, 1));
        kit.setHotbarItem(1, this.createItem(Material.WOODEN_PICKAXE, "\u00a77Pickaxe", 1));
        kit.setHotbarItem(2, this.createItem(Material.WHITE_WOOL, "\u00a77Wool", 64));
        kit.setHotbarItem(3, this.createItem(Material.TNT, "\u00a7cTNT", 8));
        kit.setHotbarItem(4, this.createItem(Material.FLINT_AND_STEEL, "\u00a77Flint & Steel", 1));
        this.kits.put("bedfight", kit);
    }

    private void createCreeperKit() {
        Kit kit = new Kit("creeper", "\u00a7a\u00a7lCreeper", Material.CREEPER_HEAD, 13, Arrays.asList("\u00a77Creeper kiti", "\u00a77Patlay\u0131c\u0131 sava\u015f"));
        kit.setArmor(3, this.createItem(Material.LEATHER_HELMET, "\u00a7aCreeper Helmet", Enchantment.PROTECTION, 2));
        kit.setArmor(2, this.createItem(Material.LEATHER_CHESTPLATE, "\u00a7aCreeper Chestplate", Enchantment.PROTECTION, 2));
        kit.setArmor(1, this.createItem(Material.LEATHER_LEGGINGS, "\u00a7aCreeper Leggings", Enchantment.PROTECTION, 2));
        kit.setArmor(0, this.createItem(Material.LEATHER_BOOTS, "\u00a7aCreeper Boots", Enchantment.PROTECTION, 2));
        kit.setHotbarItem(0, this.createItem(Material.IRON_SWORD, "\u00a7a\u00a7lCreeper Sword", Enchantment.SHARPNESS, 2));
        kit.setHotbarItem(1, this.createItem(Material.TNT, "\u00a7cTNT", 64));
        kit.setHotbarItem(2, this.createItem(Material.FLINT_AND_STEEL, "\u00a77Flint & Steel", 1));
        kit.setHotbarItem(3, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 16));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        this.kits.put("creeper", kit);
    }

    private void createShieldlessUHCKit() {
        Kit kit = new Kit("shieldlessuhc", "\u00a76\u00a7lShieldless UHC", Material.GOLDEN_APPLE, 14, Arrays.asList("\u00a77Shieldless UHC", "\u00a77Kalkan olmadan UHC"));
        kit.setArmor(3, this.createItem(Material.DIAMOND_HELMET, "\u00a76UHC Helmet", Enchantment.PROTECTION, 2));
        kit.setArmor(2, this.createItem(Material.DIAMOND_CHESTPLATE, "\u00a76UHC Chestplate", Enchantment.PROTECTION, 2));
        kit.setArmor(1, this.createItem(Material.DIAMOND_LEGGINGS, "\u00a76UHC Leggings", Enchantment.PROTECTION, 2));
        kit.setArmor(0, this.createItem(Material.DIAMOND_BOOTS, "\u00a76UHC Boots", Enchantment.PROTECTION, 2));
        kit.setHotbarItem(0, this.createItem(Material.DIAMOND_SWORD, "\u00a76\u00a7lUHC Sword", Enchantment.SHARPNESS, 3));
        kit.setHotbarItem(1, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 64));
        kit.setHotbarItem(2, this.createItem(Material.BOW, "\u00a77Bow", Enchantment.POWER, 3, Enchantment.INFINITY, 1));
        kit.setHotbarItem(3, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        kit.setHotbarItem(4, this.createItem(Material.WATER_BUCKET, "\u00a79Water Bucket", 1));
        kit.setHotbarItem(5, this.createItem(Material.LAVA_BUCKET, "\u00a7cLava Bucket", 1));
        this.kits.put("shieldlessuhc", kit);
    }

    private void createPearlFightKit() {
        Kit kit = new Kit("pearlfight", "\u00a75\u00a7lPearl Fight", Material.ENDER_PEARL, 15, Arrays.asList("\u00a77Pearl Fight", "\u00a77Ender pearl sava\u015f\u0131"));
        kit.setArmor(3, this.createItem(Material.IRON_HELMET, "\u00a75Pearl Helmet", Enchantment.PROTECTION, 2));
        kit.setArmor(2, this.createItem(Material.IRON_CHESTPLATE, "\u00a75Pearl Chestplate", Enchantment.PROTECTION, 2));
        kit.setArmor(1, this.createItem(Material.IRON_LEGGINGS, "\u00a75Pearl Leggings", Enchantment.PROTECTION, 2));
        kit.setArmor(0, this.createItem(Material.IRON_BOOTS, "\u00a75Pearl Boots", Enchantment.PROTECTION, 2));
        kit.setHotbarItem(0, this.createItem(Material.IRON_SWORD, "\u00a75\u00a7lPearl Sword", Enchantment.SHARPNESS, 2));
        kit.setHotbarItem(1, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 64));
        kit.setHotbarItem(2, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 32));
        kit.setHotbarItem(3, this.createItem(Material.BOW, "\u00a77Bow", Enchantment.INFINITY, 1));
        kit.setHotbarItem(4, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        kit.addEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        this.kits.put("pearlfight", kit);
    }

    private void createSumoKit() {
        Kit kit = new Kit("sumo", "\u00a7e\u00a7lSumo", Material.LEATHER_CHESTPLATE, 16, Arrays.asList("\u00a77Sumo", "\u00a77Yak\u0131n d\u00f6v\u00fc\u015f"));
        kit.setArmor(3, this.createItem(Material.LEATHER_HELMET, "\u00a7eSumo Helmet", Enchantment.PROTECTION, 1));
        kit.setArmor(2, this.createItem(Material.LEATHER_CHESTPLATE, "\u00a7eSumo Chestplate", Enchantment.PROTECTION, 1));
        kit.setArmor(1, this.createItem(Material.LEATHER_LEGGINGS, "\u00a7eSumo Leggings", Enchantment.PROTECTION, 1));
        kit.setArmor(0, this.createItem(Material.LEATHER_BOOTS, "\u00a7eSumo Boots", Enchantment.PROTECTION, 1));
        kit.setHotbarItem(0, this.createItem(Material.WOODEN_SWORD, "\u00a7e\u00a7lSumo Sword", Enchantment.KNOCKBACK, 2));
        kit.setHotbarItem(1, this.createItem(Material.STICK, "\u00a77Stick", Enchantment.KNOCKBACK, 10));
        kit.addEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 0, false, false));
        this.kits.put("sumo", kit);
    }

    private void createSkyWarsKit() {
        Kit kit = new Kit("skywars", "\u00a79\u00a7lSkyWars", Material.ELYTRA, 17, Arrays.asList("\u00a77SkyWars", "\u00a77G\u00f6ky\u00fcz\u00fcnde sava\u015f"));
        kit.setArmor(3, this.createItem(Material.IRON_HELMET, "\u00a79SkyWars Helmet", Enchantment.PROTECTION, 2));
        kit.setArmor(2, this.createItem(Material.ELYTRA, "\u00a79Elytra", Enchantment.UNBREAKING, 3));
        kit.setArmor(1, this.createItem(Material.IRON_LEGGINGS, "\u00a79SkyWars Leggings", Enchantment.PROTECTION, 2));
        kit.setArmor(0, this.createItem(Material.IRON_BOOTS, "\u00a79SkyWars Boots", Enchantment.PROTECTION, 2));
        kit.setHotbarItem(0, this.createItem(Material.IRON_SWORD, "\u00a79\u00a7lSkyWars Sword", Enchantment.SHARPNESS, 2));
        kit.setHotbarItem(1, this.createItem(Material.BOW, "\u00a77Bow", Enchantment.POWER, 2, Enchantment.INFINITY, 1));
        kit.setHotbarItem(2, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        kit.setHotbarItem(3, this.createItem(Material.ENDER_PEARL, "\u00a75Ender Pearl", 8));
        kit.setHotbarItem(4, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 16));
        kit.setHotbarItem(5, this.createItem(Material.FIREWORK_ROCKET, "\u00a77Firework", 64));
        this.kits.put("skywars", kit);
    }

    private void createDiamondPotionKit() {
        Kit kit = new Kit("diamondpotion", "\u00a7b\u00a7lDiamond Potion", Material.POTION, 18, Arrays.asList("\u00a77Diamond Potion", "\u00a77Elmas z\u0131rh ve iksirler"));
        kit.setArmor(3, this.createItem(Material.DIAMOND_HELMET, "\u00a7bDiamond Helmet", Enchantment.PROTECTION, 3));
        kit.setArmor(2, this.createItem(Material.DIAMOND_CHESTPLATE, "\u00a7bDiamond Chestplate", Enchantment.PROTECTION, 3));
        kit.setArmor(1, this.createItem(Material.DIAMOND_LEGGINGS, "\u00a7bDiamond Leggings", Enchantment.PROTECTION, 3));
        kit.setArmor(0, this.createItem(Material.DIAMOND_BOOTS, "\u00a7bDiamond Boots", Enchantment.PROTECTION, 3));
        kit.setHotbarItem(0, this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lDiamond Sword", Enchantment.SHARPNESS, 3));
        kit.setHotbarItem(1, this.createItem(Material.SPLASH_POTION, "\u00a7dSpeed Potion", 3));
        kit.setHotbarItem(2, this.createItem(Material.SPLASH_POTION, "\u00a7dStrength Potion", 3));
        kit.setHotbarItem(3, this.createItem(Material.SPLASH_POTION, "\u00a7dHealing Potion", 3));
        kit.setHotbarItem(4, this.createItem(Material.GOLDEN_APPLE, "\u00a76Golden Apple", 32));
        kit.setHotbarItem(5, this.createItem(Material.BOW, "\u00a77Bow", Enchantment.INFINITY, 1));
        kit.setHotbarItem(6, this.createItem(Material.ARROW, "\u00a77Arrow", 1));
        this.kits.put("diamondpotion", kit);
    }

    private ItemStack createItem(Material material, String name, int amount) {
        ItemStack item = new ItemStack(material, amount);
        return item;
    }

    private ItemStack createItem(Material material, String name, Object ... enchantments) {
        return this.createItem(material, name, 1, enchantments);
    }

    private ItemStack createItem(Material material, String name, int amount, Object ... enchantments) {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            for (int i = 0; i < enchantments.length; i += 2) {
                if (i + 1 >= enchantments.length || !(enchantments[i] instanceof Enchantment) || !(enchantments[i + 1] instanceof Integer)) continue;
                meta.addEnchant((Enchantment)enchantments[i], ((Integer)enchantments[i + 1]).intValue(), true);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public Kit getKit(String name) {
        return this.kits.get(name.toLowerCase());
    }

    public Collection<Kit> getKits() {
        return this.kits.values();
    }

    public boolean kitExists(String name) {
        return this.kits.containsKey(name.toLowerCase());
    }

    public void registerKit(Kit kit) {
        this.kits.put(kit.getName().toLowerCase(), kit);
    }

    public void unregisterKit(String name) {
        this.kits.remove(name.toLowerCase());
    }

    public void savePlayerKit(UUID uuid, String kitName, Kit kit) {
        this.plugin.getPlayerDataManager().savePlayerKit(uuid, kitName, kit);
    }

    public void applyKitItemLore(ItemStack item) {
    }

    public void saveKitToYML(Kit kit) {
        try {
            Map<String, Boolean> settings;
            List<PotionEffect> effects;
            ItemStack offhand;
            ItemStack[] inventory;
            File kitsFile = new File(this.plugin.getDataFolder(), "kits.yml");
            YamlConfiguration kitsConfig = YamlConfiguration.loadConfiguration((File)kitsFile);
            String path = "kits." + kit.getName();
            kitsConfig.set(path + ".display-name", (Object)kit.getDisplayName());
            kitsConfig.set(path + ".icon", (Object)kit.getIcon().getType().name());
            kitsConfig.set(path + ".slot", (Object)kit.getSlot());
            kitsConfig.set(path + ".description", kit.getDescription());
            kitsConfig.set(path + ".rounds", (Object)kit.getRounds());
            kitsConfig.set(path + ".trim-pattern", (Object)kit.getTrimPattern());
            kitsConfig.set(path + ".trim-material", (Object)kit.getTrimMaterial());
            kitsConfig.set(path + ".color", (Object)kit.getColor());
            kitsConfig.set(path + ".items", null);
            ItemStack[] armor = kit.getArmor();
            if (armor != null) {
                if (armor[3] != null) {
                    this.saveItemStack(kitsConfig, path + ".armor.helmet", armor[3]);
                }
                if (armor[2] != null) {
                    this.saveItemStack(kitsConfig, path + ".armor.chestplate", armor[2]);
                }
                if (armor[1] != null) {
                    this.saveItemStack(kitsConfig, path + ".armor.leggings", armor[1]);
                }
                if (armor[0] != null) {
                    this.saveItemStack(kitsConfig, path + ".armor.boots", armor[0]);
                }
            }
            if ((inventory = kit.getInventory()) != null) {
                for (int i = 0; i < inventory.length; ++i) {
                    if (inventory[i] == null || inventory[i].getType() == Material.AIR) continue;
                    this.saveItemStack(kitsConfig, path + ".items." + i, inventory[i]);
                }
            }
            if ((offhand = kit.getOffhandItem()) != null && offhand.getType() != Material.AIR) {
                this.saveItemStack(kitsConfig, path + ".offhand", offhand);
            }
            if ((effects = kit.getEffects()) != null && !effects.isEmpty()) {
                ArrayList effectsList = new ArrayList();
                for (PotionEffect potionEffect : effects) {
                    HashMap<String, Object> effectMap = new HashMap<String, Object>();
                    effectMap.put("type", potionEffect.getType().getKey().getKey());
                    effectMap.put("level", potionEffect.getAmplifier() + 1);
                    effectMap.put("duration", potionEffect.getDuration() == Integer.MAX_VALUE ? -1 : potionEffect.getDuration() / 20);
                    effectsList.add(effectMap);
                }
                kitsConfig.set(path + ".effects", effectsList);
            }
            if (kit.getGameMode() != null) {
                ConfigurationSection gmSection = kitsConfig.createSection(path + ".gameMode");
                kit.getGameMode().saveToConfig(gmSection);
            }
            if ((settings = kit.getSettings()) != null && !settings.isEmpty()) {
                ConfigurationSection settingsSection = kitsConfig.createSection(path + ".settings");
                for (Map.Entry entry : settings.entrySet()) {
                    settingsSection.set((String)entry.getKey(), entry.getValue());
                }
            }
            kitsConfig.save(kitsFile);
            this.plugin.getLogger().info("Kit saved to kits.yml: " + kit.getName());
        } catch (Exception e) {
            this.plugin.getLogger().severe("Error saving kit to YML: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveItemStack(YamlConfiguration config, String path, ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return;
        }
        config.set(path, (Object)item);
    }
}

