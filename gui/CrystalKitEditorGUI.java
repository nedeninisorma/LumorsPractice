package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager.PlayerKitData;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import me.arzolk.practice.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionType;

public class CrystalKitEditorGUI {
   private final PracticePlugin plugin;
   public static final String GUI_TITLE = "§8§l» §c§lCrystal Düzenleyici: §e";

   public CrystalKitEditorGUI(PracticePlugin plugin) {
      this.plugin = plugin;
   }

   public enum Tab {
      MELEE, UTILITIES, CONSUMABLES, MISC;
   }

   public void open(Player player, Kit kit, me.arzolk.practice.gui.CrystalKitEditorGUI.Tab tab) {
      boolean miscActive = player.hasMetadata("crystal_misc_toggle") && ((MetadataValue)player.getMetadata("crystal_misc_toggle").get(0)).asBoolean();
      String colorCode = StringUtil.translateHexColors(kit.getColor());
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, colorCode + "§l» " + colorCode + "§lCrystal Düzenleyici: " + (miscActive ? "§eMISC" : "§e" + tab.name()));
      player.setMetadata("editing_kit", new FixedMetadataValue(this.plugin, "crystal"));
      player.setMetadata("crystal_tab", new FixedMetadataValue(this.plugin, tab.name()));
      PlayerKitData customKitData;
      if (!player.hasMetadata("editing_kit_initialized")) {
         int layoutId = this.plugin.getPlayerDataManager().getActiveCrystalLayout(player.getUniqueId());
         if (layoutId <= 0) {
            layoutId = 1;
         }

         String layoutKitName = "crystal_" + layoutId;
         customKitData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), layoutKitName);
         player.getInventory().clear();
         if (customKitData != null) {
            player.getInventory().setContents(customKitData.getInventory());
            player.getInventory().setArmorContents(customKitData.getArmor());
            player.getInventory().setItemInOffHand(customKitData.getOffhand());
         } else {
            Kit defaultLayout = this.plugin.getKitManager().getKit(layoutKitName);
            Kit baseKit = defaultLayout != null ? defaultLayout : kit;
            player.getInventory().setContents(baseKit.getInventory());
            player.getInventory().setArmorContents(baseKit.getArmor());
            player.getInventory().setItemInOffHand(baseKit.getOffhandItem());
         }

         player.setMetadata("editing_kit_initialized", new FixedMetadataValue(this.plugin, true));

         ItemStack offhand;
         for(int i = 0; i < player.getInventory().getSize(); ++i) {
            offhand = player.getInventory().getItem(i);
            if (offhand != null && offhand.getType() != Material.AIR) {
               player.getInventory().setItem(i, this.applyKitItemLore(offhand, false));
            }
         }

         ItemStack[] armor = player.getInventory().getArmorContents();

         for(int i = 0; i < armor.length; ++i) {
            if (armor[i] != null && armor[i].getType() != Material.AIR) {
               armor[i] = this.applyKitItemLore(armor[i], true);
            }
         }

         player.getInventory().setArmorContents(armor);
         offhand = player.getInventory().getItemInOffHand();
         if (offhand != null && offhand.getType() != Material.AIR) {
            player.getInventory().setItemInOffHand(this.applyKitItemLore(offhand, true));
         }
      }

      if (miscActive) {
         gui.setItem(8, this.createItem(Material.PINK_STAINED_GLASS_PANE, "§c§lAşağı", Arrays.asList("§7Tıkla ve ana kategorilere dön.")));
      } else {
         gui.setItem(8, this.createItem(Material.LIME_STAINED_GLASS_PANE, "§a§lYukarı", Arrays.asList("§7Tıkla ve diğer eşyaları gör.")));
      }

      if (miscActive) {
         gui.setItem(17, this.createItem(Material.PURPLE_SHULKER_BOX, "§d§lDiğer", Arrays.asList("§7Tıkla ve diğer eşyaları gör.")));
         gui.setItem(26, this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", (List)null));
         gui.setItem(35, this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", (List)null));
         this.fillMisc(gui);
      } else {
         gui.setItem(17, this.createItem(Material.DIAMOND_SWORD, "§b§lSaldırı", Arrays.asList("§7Tıkla ve silahları gör.")));
         gui.setItem(26, this.createItem(Material.ENDER_PEARL, "§d§lEşyalar", Arrays.asList("§7Tıkla ve eşyaları gör.")));
         gui.setItem(35, this.createItem(Material.HONEY_BOTTLE, "§6§lYiyecekler", Arrays.asList("§7Tıkla ve yiyecekleri gör.")));
         switch(tab.ordinal()) {
         case 0:
            this.fillMelee(gui);
            break;
         case 1:
            this.fillUtilities(gui);
            break;
         case 2:
            this.fillConsumables(gui);
            break;
         case 3:
            this.fillMisc(gui);
         }
      }

      gui.setItem(44, this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", (List)null));
      String trimName = "§d.✦ ·̡̮̇ Desen Düzenleyici";
      ArrayList<String> trimLore = new ArrayList();
      if (!player.hasPermission("practice.trim")) {
         trimLore.add("§7§l» §7\ud83d\udd12§cBir §6VIP §cRütbesiyle bu özelliğin kilidini açın");
      } else {
         trimLore.add("§7Tıkla ve zırh trimlerini ayarla.");
      }

      gui.setItem(45, this.createItem(Material.HEAVY_CORE, trimName, trimLore));
      customKitData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), kit.getName());
      String p = customKitData != null ? customKitData.getTrimPattern() : kit.getTrimPattern();
      String m = customKitData != null ? customKitData.getTrimMaterial() : kit.getTrimMaterial();
      ItemStack[] armor_pieces = customKitData != null ? customKitData.getArmor() : null;
      if (armor_pieces == null || armor_pieces.length < 4) {
         ItemStack[] newArmor = new ItemStack[4];
         if (armor_pieces != null && armor_pieces.length > 0) {
            System.arraycopy(armor_pieces, 0, newArmor, 0, Math.min(armor_pieces.length, 4));
         } else {
            newArmor[0] = this.createBestItem(Material.NETHERITE_BOOTS, (String)null);
            newArmor[1] = this.createBestItem(Material.NETHERITE_LEGGINGS, (String)null);
            newArmor[2] = this.createBestItem(Material.NETHERITE_CHESTPLATE, (String)null);
            newArmor[3] = this.createBestItem(Material.NETHERITE_HELMET, (String)null);
         }

         armor_pieces = newArmor;
      }

      for(int i = 0; i < 4; ++i) {
         int slot = 50 - i;
         ItemStack item = armor_pieces[i];
         if (item != null && item.getType() != Material.AIR && item.getType() != Material.ARMOR_STAND) {
            ItemStack clone = item.clone();
            this.applyTrim(clone, p, m);
            gui.setItem(slot, this.applyKitItemLore(clone, true));
         } else {
            gui.setItem(slot, this.createItem(Material.ARMOR_STAND, "§eZIRH askısı", Arrays.asList("§7Zırh parçası koymak için tıklat.", "§6\ud83d\udee0 Düzenle: §7Sol-Click")));
         }
      }

      ItemStack offhand = customKitData != null ? customKitData.getOffhand() : kit.getOffhandItem();
      ItemStack border;
      if (offhand != null && offhand.getType() != Material.AIR && offhand.getType() != Material.ITEM_FRAME) {
         border = offhand.clone();
         this.applyTrim(border, p, m);
         gui.setItem(51, this.applyKitItemLore(border, true));
      } else {
         gui.setItem(51, this.createItem(Material.ITEM_FRAME, "§eSol El Boş", Arrays.asList("§7Zırh, Totem veya Kalkan", "§7koymak için tıklat.", "§6\ud83d\udee0 Düzenle: §7Sol-Click")));
      }

      gui.setItem(53, this.createItem(Material.BARRIER, "§c§lŞablon Seçimine Dön", Arrays.asList("§7Şablon seçme menüsüne geri döner.")));
      border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", (List)null);

      for(int i = 0; i < 54; ++i) {
         if ((i < 47 || i > 51) && i != 45 && i != 53 && i != 8 && i != 17 && i != 26 && i != 35 && i != 44 && (gui.getItem(i) == null || gui.getItem(i).getType() == Material.AIR)) {
            gui.setItem(i, border);
         }
      }

      player.openInventory(gui);
      SoundUtil.playClick(player);
   }

   private void applyTrim(ItemStack item, String trimPattern, String trimMaterial) {
      if (item != null && trimPattern != null && trimMaterial != null) {
         ItemMeta meta = item.getItemMeta();
         if (meta instanceof ArmorMeta) {
            ArmorMeta armorMeta = (ArmorMeta)meta;

            try {
               TrimPattern pattern = (TrimPattern)Registry.TRIM_PATTERN.get(NamespacedKey.minecraft(trimPattern.toLowerCase()));
               TrimMaterial material = (TrimMaterial)Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft(trimMaterial.toLowerCase()));
               if (pattern != null && material != null) {
                  armorMeta.setTrim(new ArmorTrim(material, pattern));
                  item.setItemMeta(armorMeta);
               }
            } catch (Exception var8) {
            }
         }

      }
   }

   private void fillMelee(Inventory gui) {
      gui.setItem(10, this.createBestItem(Material.NETHERITE_HELMET, (String)null));
      gui.setItem(11, this.createBestItem(Material.NETHERITE_CHESTPLATE, (String)null));
      gui.setItem(12, this.createBestItem(Material.NETHERITE_LEGGINGS, (String)null));
      gui.setItem(13, this.createBestItem(Material.NETHERITE_BOOTS, (String)null));
      gui.setItem(14, this.createBestItem(Material.TOTEM_OF_UNDYING, (String)null));
      gui.setItem(15, this.createBestItem(Material.SHIELD, (String)null));
      gui.setItem(19, this.createBestItem(Material.NETHERITE_SWORD, (String)null));
      gui.setItem(20, this.createBestItem(Material.NETHERITE_AXE, (String)null));
      gui.setItem(21, this.createBestItem(Material.TRIDENT, (String)null));
      gui.setItem(22, this.createBestItem(Material.MACE, (String)null));
      gui.setItem(23, this.createBestItem(Material.BOW, (String)null));
      gui.setItem(24, this.createBestItem(Material.CROSSBOW, (String)null));
      gui.setItem(28, this.createBestItem(Material.NETHERITE_PICKAXE, (String)null));
      gui.setItem(29, this.createBestItem(Material.NETHERITE_SHOVEL, (String)null));
      gui.setItem(30, this.createBestItem(Material.ELYTRA, (String)null));
      gui.setItem(31, this.createBestItem(Material.FIREWORK_ROCKET, (String)null));
      gui.setItem(32, this.createBestItem(Material.ARROW, (String)null));
      gui.setItem(33, this.createBestItem(Material.TIPPED_ARROW, (String)null));
   }

   private void fillUtilities(Inventory gui) {
      gui.setItem(10, this.createBestItem(Material.END_CRYSTAL, (String)null));
      gui.setItem(11, this.createBestItem(Material.OBSIDIAN, (String)null));
      gui.setItem(12, this.createBestItem(Material.ENDER_PEARL, (String)null));
      gui.setItem(13, this.createBestItem(Material.WATER_BUCKET, (String)null));
      gui.setItem(14, this.createBestItem(Material.OAK_BOAT, (String)null));
      gui.setItem(15, this.createBestItem(Material.FISHING_ROD, (String)null));
      gui.setItem(19, this.createBestItem(Material.RESPAWN_ANCHOR, (String)null));
      gui.setItem(20, this.createBestItem(Material.GLOWSTONE, (String)null));
      gui.setItem(21, this.createBestItem(Material.EXPERIENCE_BOTTLE, (String)null));
      gui.setItem(22, this.createBestItem(Material.COBWEB, (String)null));
      gui.setItem(23, this.createBestItem(Material.SNOWBALL, (String)null));
      gui.setItem(24, this.createBestItem(Material.FLINT_AND_STEEL, (String)null));
      gui.setItem(28, this.createBestItem(Material.TNT_MINECART, (String)null));
      gui.setItem(29, this.createBestItem(Material.TNT, (String)null));
      gui.setItem(30, this.createBestItem(Material.RAIL, (String)null));
      gui.setItem(31, this.createBestItem(Material.COBBLESTONE, (String)null));
      gui.setItem(32, this.createBestItem(Material.SLIME_BLOCK, (String)null));
      gui.setItem(33, this.createBestItem(Material.ANVIL, (String)null));
   }

   private void fillConsumables(Inventory gui) {
      gui.setItem(10, this.createBestItem(Material.ENCHANTED_GOLDEN_APPLE, (String)null));
      gui.setItem(11, this.createBestItem(Material.GOLDEN_APPLE, (String)null));
      gui.setItem(12, this.createBestItem(Material.GOLDEN_CARROT, (String)null));
      gui.setItem(13, this.createBestItem(Material.COOKED_BEEF, (String)null));
      gui.setItem(14, this.createBestItem(Material.CHORUS_FRUIT, (String)null));
      gui.setItem(15, this.createBestItem(Material.CAKE, (String)null));
      gui.setItem(19, this.createBestItem(Material.PUFFERFISH, (String)null));
      gui.setItem(20, this.createBestItem(Material.SWEET_BERRIES, (String)null));
      gui.setItem(21, this.createBestItem(Material.COOKED_PORKCHOP, (String)null));
      gui.setItem(22, this.createBestItem(Material.MUSHROOM_STEW, (String)null));
      gui.setItem(23, this.createBestItem(Material.HONEY_BOTTLE, (String)null));
      gui.setItem(24, this.createBestItem(Material.MILK_BUCKET, (String)null));
      gui.setItem(28, this.createBestItem(Material.POTION, (String)null));
      gui.setItem(29, this.createBestItem(Material.POTION, (String)null));
      gui.setItem(30, this.createBestItem(Material.POTION, (String)null));
      gui.setItem(33, this.createBestItem(Material.SUSPICIOUS_STEW, (String)null));
   }

   private void fillMisc(Inventory gui) {
      gui.setItem(10, this.createBestItem(Material.OAK_LOG, (String)null));
      gui.setItem(11, this.createBestItem(Material.HONEY_BLOCK, (String)null));
      gui.setItem(12, this.createBestItem(Material.BLUE_ICE, (String)null));
      gui.setItem(13, this.createBestItem(Material.SPONGE, (String)null));
      gui.setItem(14, this.createBestItem(Material.SAND, (String)null));
      gui.setItem(15, this.createBestItem(Material.GRAVEL, (String)null));
      gui.setItem(19, this.createBestItem(Material.CRAFTING_TABLE, (String)null));
      gui.setItem(20, this.createBestItem(Material.ANVIL, (String)null));
      gui.setItem(21, this.createBestItem(Material.ENDER_CHEST, (String)null));
      gui.setItem(22, this.createBestItem(Material.REDSTONE_BLOCK, (String)null));
      gui.setItem(23, this.createBestItem(Material.PURPLE_SHULKER_BOX, (String)null));
      gui.setItem(24, this.createBestItem(Material.POINTED_DRIPSTONE, (String)null));
      gui.setItem(28, this.createBestItem(Material.SCAFFOLDING, (String)null));
      gui.setItem(29, this.createBestItem(Material.END_ROD, (String)null));
      gui.setItem(30, this.createBestItem(Material.ARMOR_STAND, (String)null));
      gui.setItem(31, this.createBestItem(Material.SHEARS, (String)null));
   }

   private ItemStack createItem(Material material, String name, List<String> lore) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         if (name != null) {
            meta.setDisplayName(name);
         }

         if (lore != null) {
            meta.setLore(lore);
         }

         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack createBestItem(Material material, String name) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         if (name != null) {
            meta.setDisplayName(name);
         }

         meta.setLore(Arrays.asList("§6ⓘ Düzenlemek için envantere taşıyın."));
         item.setItemMeta(meta);
      }

      if (material.name().contains("HELMET")) {
         item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
         item.addUnsafeEnchantment(Enchantment.RESPIRATION, 3);
         item.addUnsafeEnchantment(Enchantment.AQUA_AFFINITY, 1);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      } else if (material.name().contains("CHESTPLATE")) {
         item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      } else if (material.name().contains("LEGGINGS")) {
         item.addUnsafeEnchantment(Enchantment.BLAST_PROTECTION, 4);
         item.addUnsafeEnchantment(Enchantment.SWIFT_SNEAK, 3);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      } else if (material.name().contains("BOOTS")) {
         item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
         item.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 4);
         item.addUnsafeEnchantment(Enchantment.SOUL_SPEED, 3);
         item.addUnsafeEnchantment(Enchantment.DEPTH_STRIDER, 3);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      } else if (material == Material.NETHERITE_SWORD) {
         item.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
         item.addUnsafeEnchantment(Enchantment.SWEEPING_EDGE, 3);
         item.addUnsafeEnchantment(Enchantment.KNOCKBACK, 1);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      } else if (material == Material.NETHERITE_AXE) {
         item.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
         item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      } else if (material == Material.BOW) {
         item.addUnsafeEnchantment(Enchantment.POWER, 5);
         item.addUnsafeEnchantment(Enchantment.FLAME, 1);
         item.addUnsafeEnchantment(Enchantment.PUNCH, 2);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.INFINITY, 1);
      } else if (material == Material.CROSSBOW) {
         item.addUnsafeEnchantment(Enchantment.MULTISHOT, 1);
         item.addUnsafeEnchantment(Enchantment.QUICK_CHARGE, 3);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      } else if (material == Material.MACE) {
         item.addUnsafeEnchantment(Enchantment.DENSITY, 5);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      } else if (material == Material.TRIDENT) {
         item.addUnsafeEnchantment(Enchantment.RIPTIDE, 3);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.IMPALING, 5);
      } else if (material == Material.SHIELD) {
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
         item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      } else if (material != Material.NETHERITE_PICKAXE && material != Material.NETHERITE_SHOVEL) {
         if (material == Material.FIREWORK_ROCKET) {
            if (item.getItemMeta() instanceof FireworkMeta) {
               FireworkMeta fireworkMeta = (FireworkMeta)item.getItemMeta();
               fireworkMeta.setPower(3);
               item.setItemMeta(fireworkMeta);
            }
         } else if (material == Material.TIPPED_ARROW && item.getItemMeta() instanceof PotionMeta) {
            PotionMeta potionMeta = (PotionMeta)item.getItemMeta();
            potionMeta.setBasePotionType(PotionType.SLOW_FALLING);
            item.setItemMeta(potionMeta);
         }
      } else {
         item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
         item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      }

      return item;
   }

   private ItemStack applyKitItemLore(ItemStack item, boolean isArmorSlot) {
      if (item != null && item.getType() != Material.AIR) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            meta.setLore(Arrays.asList(isArmorSlot ? "§6\ud83d\udee0 Düzenle: §7Sol-Click" : "§6\ud83d\udee0 Düzenle: §7Shift-Click", "§9♻ Kopyala: §7Sağ-Click", "§c❌ Fırlat: §7Q"));
            item.setItemMeta(meta);
         }

         return item;
      } else {
         return item;
      }
   }
}
