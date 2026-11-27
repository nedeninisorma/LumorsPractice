package me.arzolk.practice.match;

import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.FFAArena;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.util.FFARegion;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class FFAManager
implements Listener {
    private final PracticePlugin plugin;
    private final Set<UUID> players;
    private final Map<UUID, Integer> lastSpawnIndex;
    private final Map<String, FFAArena> ffaArenas;
    private final Map<UUID, String> playerActiveKit;
    private final Set<Location> playerPlacedBlocks;
    private final List<PendingBlock> pendingBlocks = new ArrayList<PendingBlock>();
    private final Map<Entity, Long> pendingEntities = new HashMap<Entity, Long>();
    private final Map<UUID, Boolean> inBreakableArea = new HashMap<UUID, Boolean>();

    public FFAManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.players = new HashSet<UUID>();
        this.ffaArenas = new HashMap<String, FFAArena>();
        this.playerActiveKit = new HashMap<UUID, String>();
        this.lastSpawnIndex = new HashMap<UUID, Integer>();
        this.playerPlacedBlocks = new HashSet<Location>();
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)plugin);
        this.startTasks();
    }

    private void startTasks() {
        Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            long now = System.currentTimeMillis();
            Iterator<PendingBlock> it = this.pendingBlocks.iterator();
            while (it.hasNext()) {
                PendingBlock pb = it.next();
                if (now < pb.restoreTime) continue;
                pb.state.update(true, false);
                pb.state.getLocation().getWorld().playSound(pb.state.getLocation(), Sound.BLOCK_CHERRY_WOOD_BREAK, 0.5f, 1.0f);
                it.remove();
            }
            Iterator<Map.Entry<Entity, Long>> entIt = this.pendingEntities.entrySet().iterator();
            while (entIt.hasNext()) {
                Map.Entry<Entity, Long> entry = entIt.next();
                if (now < entry.getValue()) continue;
                Entity entity = entry.getKey();
                if (entity.isValid()) {
                    entity.remove();
                }
                entIt.remove();
            }
        }, 10L, 10L);
        Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            for (UUID uuid : this.players) {
                Player player = Bukkit.getPlayer((UUID)uuid);
                if (player == null || !player.isOnline()) continue;
                
                String kitName = this.playerActiveKit.get(uuid);
                if (kitName == null) continue;
                
                FFAArena arena = this.ffaArenas.get(kitName);
                if (arena == null) continue;

                Location loc = player.getLocation();
                if (arena.isInDeadline(loc)) {
                    player.setFreezeTicks(200);
                    double currentHealth = player.getHealth();
                    player.setHealth(Math.max(0.0, currentHealth - 1.0));
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent("\u00a7cDonuyorsun! Sava\u015f Alan\u0131na Geri D\u00f6n."));
                    player.playSound(loc, Sound.ENTITY_PLAYER_HURT_FREEZE, 0.5f, 1.5f);
                } else if (player.getFreezeTicks() > 0) {
                    player.setFreezeTicks(Math.max(0, player.getFreezeTicks() - 40));
                }
                boolean inArea = false;
                for (FFARegion area : arena.getBreakableAreas()) {
                    if (!area.contains(loc)) continue;
                    inArea = true;
                    break;
                }
                boolean wasInArea = this.inBreakableArea.getOrDefault(uuid, false);
                if (inArea && !wasInArea) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent("\u00a73\u00a7l\u00bb \u00a7bK\u0131r\u0131labilir Alana Giri\u015f Yapt\u0131n."));
                    player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_CHIME, 0.5f, 1.2f);
                } else if (!inArea && wasInArea) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent("\u00a73\u00a7l\u00bb \u00a7bK\u0131r\u0131labilir Alandan \u00c7\u0131k\u0131\u015f Yapt\u0131n."));
                    player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BIT, 0.5f, 0.8f);
                }
                this.inBreakableArea.put(uuid, inArea);
            }
        }, 10L, 10L);
    }

    public void addFFAArena(String kitName, FFAArena arena) {
        this.ffaArenas.put(kitName.toLowerCase(), arena);
    }

    public String getPlayerActiveKit(UUID uuid) {
        return this.playerActiveKit.get(uuid);
    }

    public FFAArena getFFAArena(String kitName) {
        return this.ffaArenas.get(kitName.toLowerCase());
    }

    public FFAArena getFFAArenaByPlayer(Player player) {
        String kitName = this.playerActiveKit.get(player.getUniqueId());
        return kitName != null ? this.ffaArenas.get(kitName.toLowerCase()) : null;
    }

    public Map<String, FFAArena> getFFAArenas() {
        return this.ffaArenas;
    }

    public int getPlayerCount() {
        return this.players.size();
    }

    public Set<UUID> getPlayers() {
        return this.players;
    }

    public void join(Player player, String kitName) {
        this.joinLobby(player, kitName);
    }

    public void joinLobby(Player player, String kitName) {
        FFAArena arena = this.ffaArenas.get(kitName.toLowerCase());
        if (arena == null || arena.getLobbyLocation() == null) {
            player.sendMessage("\u00a7c" + kitName + " i\u00e7in FFA lobi konumu ayarlanmam\u0131\u015f!");
            return;
        }
        this.players.add(player.getUniqueId());
        this.playerActiveKit.put(player.getUniqueId(), kitName.toLowerCase());
        player.removeMetadata("in_ffa", (Plugin)this.plugin);
        player.setMetadata("in_ffa_lobby", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)true));
        player.getInventory().clear();
        this.giveLobbyItems(player);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0.0, 1.5, 0.0), 25, 0.5, 0.5, 0.5, 0.05);
        Integer lastSpawn = this.lastSpawnIndex.get(player.getUniqueId());
        if (lastSpawn != null) {
            this.giveRespawnItem(player, lastSpawn);
        }
        this.plugin.getScoreboardManager().setScoreboardType(player, "ffa");
        this.plugin.getScoreboardManager().updateScoreboard(player);
        player.teleport(arena.getLobbyLocation());
    }

    public void giveLobbyItems(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getInventory().setItemInOffHand(null);
        ItemStack joinItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta joinMeta = joinItem.getItemMeta();
        if (joinMeta != null) {
            joinMeta.setDisplayName("\u00a7a\u00a7lSava\u015fa Kat\u0131l");
            ArrayList<String> lore = new ArrayList<String>();
            lore.add("\u00a77Arenaya rastgele bir noktadan giri\u015f yap.");
            joinMeta.setLore(lore);
            joinItem.setItemMeta(joinMeta);
        }
        player.getInventory().setItem(0, joinItem);
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        ItemMeta meta = book.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a76\u00a7lKit D\u00fczenle");
            ArrayList<String> lore = new ArrayList<String>();
            lore.add("\u00a77Sa\u011f t\u0131klayarak kitini d\u00fczenle.");
            meta.setLore(lore);
            book.setItemMeta(meta);
        }
        player.getInventory().setItem(4, book);
        ItemStack leaveItem = new ItemStack(Material.MAGMA_CREAM);
        ItemMeta leaveMeta = leaveItem.getItemMeta();
        if (leaveMeta != null) {
            leaveMeta.setDisplayName("\u00a7c\u00a7lAyr\u0131l");
            ArrayList<String> lore = new ArrayList<String>();
            lore.add("\u00a77Lobiye d\u00f6n.");
            leaveMeta.setLore(lore);
            leaveItem.setItemMeta(leaveMeta);
        }
        player.getInventory().setItem(8, leaveItem);
    }

    public void spawnPlayer(Player player, int spawnIndex) {
        Location spawn;
        String kitName = this.playerActiveKit.get(player.getUniqueId());
        FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
        
        if (arena == null) {
            player.sendMessage("\u00a7cFFA arenas\u0131 bulunamad\u0131!");
            return;
        }
        ArrayList<Location> activeSpawns = new ArrayList<Location>();
        for (Location loc : arena.getSpawns()) {
            if (loc == null) continue;
            activeSpawns.add(loc);
        }
        if (activeSpawns.isEmpty()) {
            player.sendMessage("\u00a7cHi\u00e7 spawn noktas\u0131 ayarlanmam\u0131\u015f!");
            return;
        }
        if (spawnIndex < 0 || spawnIndex >= arena.getSpawns().size() || arena.getSpawn(spawnIndex) == null) {
            spawn = (Location)activeSpawns.get(PracticePlugin.random.nextInt(activeSpawns.size()));
            for (int i = 0; i < arena.getSpawns().size(); ++i) {
                if (arena.getSpawn(i) == null || !arena.getSpawn(i).equals((Object)spawn)) continue;
                spawnIndex = i;
                break;
            }
        } else {
            spawn = arena.getSpawn(spawnIndex);
        }
        this.applySpawn(player, spawn, spawnIndex);
    }

    public void spawnPlayerInRegion(Player player, String region) {
        String kitName = this.playerActiveKit.get(player.getUniqueId());
        FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
        
        if (arena == null) {
            player.sendMessage("\u00a7cFFA arenas\u0131 bulunamad\u0131!");
            return;
        }
        List<Location> regionSpawns = arena.getSpawnsByRegion(region);
        if (regionSpawns.isEmpty()) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + region + " b\u00f6lgesinde hi\u00e7 spawn noktas\u0131 bulunamad\u0131!");
            return;
        }
        Location spawn = regionSpawns.get(PracticePlugin.random.nextInt(regionSpawns.size()));
        int spawnIndex = -1;
        for (int i = 0; i < arena.getSpawns().size(); ++i) {
            if (arena.getSpawn(i) == null || !arena.getSpawn(i).equals((Object)spawn)) continue;
            spawnIndex = i;
            break;
        }
        this.applySpawn(player, spawn, spawnIndex);
        player.sendMessage("\u00a7a\u00a7l" + region.toUpperCase() + " \u00a7fb\u00f6lgesine \u0131\u015f\u0131nland\u0131n!");
    }

    private void applySpawn(Player player, Location spawn, int spawnIndex) {
        PlayerDataManager.PlayerKitData customKitData;
        String kitName = this.playerActiveKit.get(player.getUniqueId());
        FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
        
        if (arena == null) {
            player.sendMessage("\u00a7cFFA arenas\u0131 bulunamad\u0131!");
            return;
        }
        
        player.removeMetadata("in_ffa_lobby", (Plugin)this.plugin);
        player.setMetadata("in_ffa", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)true));
        this.lastSpawnIndex.put(player.getUniqueId(), spawnIndex);
        player.getInventory().clear();
        player.setGameMode(GameMode.SURVIVAL);
        if (spawn.getBlock().getType() == Material.AIR) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 40, 0));
        }
        
        if (arena.getKits() != null && !arena.getKits().isEmpty()) {
            // Only override if the player's active kit is not in the arena's kit list
            if (kitName == null || !arena.getKits().contains(kitName)) {
                kitName = arena.getKits().get(0);
            }
        }
        
        if (kitName == null) {
            kitName = "crystal";
        }
        
        me.arzolk.practice.kit.Kit templateKit = this.plugin.getKitManager().getKit(kitName);
        if (templateKit == null && !kitName.equalsIgnoreCase("crystal")) {
            templateKit = this.plugin.getKitManager().getKit("crystal");
        }

        if ((customKitData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), kitName)) != null) {
            if (templateKit != null) {
                templateKit.apply(player, customKitData.getArmor(), customKitData.getInventory(), customKitData.getOffhand());
                this.plugin.getPlayerListener().applyTrimsToEquippedArmor(player, customKitData.getTrimPattern(), customKitData.getTrimMaterial());
            } else {
                player.getInventory().setContents(customKitData.getInventory());
                player.getInventory().setArmorContents(customKitData.getArmor());
                player.getInventory().setItemInOffHand(customKitData.getOffhand());
            }
        } else if (arena.getDefaultItems() != null) {
            player.getInventory().setContents(arena.getDefaultItems());
            player.getInventory().setArmorContents(arena.getDefaultArmor());
            player.getInventory().setItemInOffHand(arena.getDefaultOffhand());
        } else {
            if (templateKit != null) {
                templateKit.apply(player);
                for (int i = 0; i < player.getInventory().getSize(); ++i) {
                    ItemStack item = player.getInventory().getItem(i);
                    if (item == null) continue;
                    this.stripLore(item);
                }
                for (ItemStack item : player.getInventory().getArmorContents()) {
                    if (item == null) continue;
                    this.stripLore(item);
                }
                if (player.getInventory().getItemInOffHand() != null) {
                    this.stripLore(player.getInventory().getItemInOffHand());
                }
            }
        }

        for (int i = 0; i < player.getInventory().getSize(); ++i) {
            Material type;
            ItemStack item = player.getInventory().getItem(i);
            if (item == null) continue;
            type = item.getType();
            if (type == Material.END_CRYSTAL || type == Material.OBSIDIAN || type == Material.RESPAWN_ANCHOR || 
                type == Material.GLOWSTONE || type == Material.ENDER_PEARL || type == Material.EXPERIENCE_BOTTLE ||
                type.name().contains("POTION") || type.name().contains("APPLE") || type.name().contains("BEEF") || 
                type.name().contains("CARROT") || type == Material.TOTEM_OF_UNDYING || type == Material.FIREWORK_ROCKET) {
                item.setAmount(64);
            }
        }
        player.teleport(spawn);
        player.updateInventory();
        this.plugin.getScoreboardManager().setScoreboardType(player, "ffa");
        this.plugin.getScoreboardManager().updateScoreboard(player);
        if (spawnIndex != -1) {
            player.sendMessage("\u00a7aSpawn #" + (spawnIndex + 1) + " noktas\u0131na \u0131\u015f\u0131nland\u0131n!");
        }
        player.sendMessage("\u00a7eBa\u015far\u0131lar!");
    }

    private void stripLore(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.hasLore()) {
            List<String> lore = meta.getLore();
            lore.removeIf(line -> line.contains("§6ⓘ") || line.contains("§6🛠") || line.contains("§c❌"));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
    }

    public void leave(Player player) {
        String kitName = this.playerActiveKit.get(player.getUniqueId());
        FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
        
        this.players.remove(player.getUniqueId());
        this.lastSpawnIndex.remove(player.getUniqueId());
        this.playerActiveKit.remove(player.getUniqueId());
        player.removeMetadata("in_ffa", (Plugin)this.plugin);
        player.removeMetadata("in_ffa_lobby", (Plugin)this.plugin);
        player.removeMetadata("crystal_ffa_editor", (Plugin)this.plugin);
        this.plugin.getPlayerListener().givePracticeItems(player);
        this.plugin.getScoreboardManager().setScoreboardType(player, "lobby");
        this.plugin.getScoreboardManager().updateScoreboard(player);
        Location lobby = this.plugin.getPracticeConfig().getLobbyLocation();
        if (lobby != null) {
            player.teleport(lobby);
        } else if (arena != null && arena.getLobbyLocation() != null) {
            player.teleport(arena.getLobbyLocation());
        }
        player.sendMessage("\u00a7cFFA'dan ayr\u0131ld\u0131n.");
    }

    public boolean isInFFA(Player player) {
        return player.hasMetadata("in_ffa");
    }

    public boolean isInFFALobby(Player player) {
        return player.hasMetadata("in_ffa_lobby");
    }

    public int getPlayerLastSpawn(Player player) {
        return this.lastSpawnIndex.getOrDefault(player.getUniqueId(), -1);
    }

    @EventHandler(priority=EventPriority.LOW)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (this.isInFFA(player)) {
            event.getDrops().clear();
            event.setKeepInventory(true);
            this.plugin.getPlayerDataManager().addDeath(player.getUniqueId());
            Player killer = player.getKiller();
            if (killer != null && !killer.equals((Object)player)) {
                this.plugin.getPlayerDataManager().addKill(killer.getUniqueId());
                this.plugin.getScoreboardManager().updateScoreboard(killer);
            }
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                player.spigot().respawn();
                String kitName = this.playerActiveKit.get(player.getUniqueId());
                FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
                
                if (arena != null && arena.getLobbyLocation() != null) {
                    player.removeMetadata("in_ffa", (Plugin)this.plugin);
                    player.setMetadata("in_ffa_lobby", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)true));
                    player.setMetadata("crystal_ffa_editor", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)true));
                    player.getInventory().clear();
                    player.teleport(arena.getLobbyLocation());
                    this.giveLobbyItems(player);
                    Integer lastSpawn = this.lastSpawnIndex.get(player.getUniqueId());
                    if (lastSpawn != null) {
                        this.giveRespawnItem(player, lastSpawn);
                    }
                    player.sendMessage("\u00a7c\u00d6ld\u00fcn! Son spawn noktana d\u00f6nmek i\u00e7in \u00a7eE\u015fyay\u0131 kullan.");
                    this.plugin.getScoreboardManager().updateScoreboard(player);
                }
            }, 1L);
        }
    }

    private void giveRespawnItem(Player player, int spawnIndex) {
        ItemStack respawnItem = new ItemStack(Material.ENDER_EYE);
        ItemMeta meta = respawnItem.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§a§lSon Spawn'a Dön");
            ArrayList<String> lore = new ArrayList<String>();
            lore.add("§7Sağ tıkla: Spawn #" + (spawnIndex + 1));
            meta.setLore(lore);
            respawnItem.setItemMeta(meta);
        }
        player.getInventory().setItem(0, respawnItem);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        this.players.remove(player.getUniqueId());
        this.lastSpawnIndex.remove(player.getUniqueId());
        this.playerActiveKit.remove(player.getUniqueId());
        player.removeMetadata("in_ffa", (Plugin)this.plugin);
        player.removeMetadata("in_ffa_lobby", (Plugin)this.plugin);
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity().getShooter();
        if (!this.isInFFA(player)) {
            return;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item != null && item.getType() != Material.AIR && item.getType().getMaxStackSize() > 1) {
            item.setAmount(item.getType().getMaxStackSize());
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (this.isInFFA(player)) {
            if (player.getGameMode() == GameMode.CREATIVE) {
                return;
            }
            Location loc = event.getBlock().getLocation();
            String kitName = this.playerActiveKit.get(player.getUniqueId());
            FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
            
            if (arena != null && !arena.isInsideBuildRegion(loc)) {
                event.setCancelled(true);
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu alanda blok koyamazs\u0131n!");
                return;
            }
            this.playerPlacedBlocks.add(loc);
            this.pendingBlocks.add(new PendingBlock(event.getBlockReplacedState(), 15000L));
            ItemStack item = event.getItemInHand();
            if (item != null && item.getType().getMaxStackSize() > 1) {
                item.setAmount(item.getType().getMaxStackSize());
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Material type;
        ItemStack item;
        Player player = event.getPlayer();
        if (!(!this.isInFFA(player) || event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR || (item = event.getItem()) == null || (type = item.getType()) != Material.END_CRYSTAL && type != Material.RESPAWN_ANCHOR && type != Material.GLOWSTONE && type != Material.ENDER_PEARL && type != Material.EXPERIENCE_BOTTLE && type != Material.TOTEM_OF_UNDYING && type != Material.FIREWORK_ROCKET)) {
            if (type == Material.END_CRYSTAL) {
                Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                    for (Entity entity : player.getNearbyEntities(5.0, 5.0, 5.0)) {
                        if (!(entity instanceof EnderCrystal) || this.pendingEntities.containsKey(entity)) continue;
                        this.pendingEntities.put(entity, System.currentTimeMillis() + 15000L);
                    }
                }, 1L);
            }
            if (item.getMaxStackSize() > 1) {
                item.setAmount(item.getMaxStackSize());
            }
        }
    }

    @EventHandler
    public void onItemDamage(PlayerItemDamageEvent event) {
        if (this.isInFFA(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (this.isInFFA(player)) {
            if (player.getGameMode() == GameMode.CREATIVE) {
                return;
            }
            Location loc = event.getBlock().getLocation();
            event.setDropItems(false);
            if (this.playerPlacedBlocks.contains(loc)) {
                this.playerPlacedBlocks.remove(loc);
                return;
            }
            boolean allowed = false;
            String kitName = this.playerActiveKit.get(player.getUniqueId());
            FFAArena arena = kitName != null ? this.ffaArenas.get(kitName) : null;
            
            if (arena != null) {
                for (FFARegion area : arena.getBreakableAreas()) {
                    if (!area.contains(loc)) continue;
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                event.setCancelled(true);
                return;
            }
            if (!arena.isInsideBuildRegion(loc)) {
                event.setCancelled(true);
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu alanda blok k\u0131ramazs\u0131n!");
                return;
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onBlockIgnite(BlockIgniteEvent event) {
        Location loc = event.getBlock().getLocation();
        for (FFAArena arena : this.ffaArenas.values()) {
            if (arena.getLobbyLocation() != null && loc.getWorld().equals((Object)arena.getLobbyLocation().getWorld())) {
                event.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        Location loc = event.getBlock().getLocation();
        for (FFAArena arena : this.ffaArenas.values()) {
            if (arena.getLobbyLocation() != null && loc.getWorld().equals((Object)arena.getLobbyLocation().getWorld())) {
                this.filterExplosionBlocks(event.blockList(), arena);
            }
        }
        event.setYield(0.0f);
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        Location loc = event.getLocation();
        for (FFAArena arena : this.ffaArenas.values()) {
            if (arena.getLobbyLocation() != null && loc.getWorld().equals((Object)arena.getLobbyLocation().getWorld())) {
                this.filterExplosionBlocks(event.blockList(), arena);
            }
        }
        event.setYield(0.0f);
    }

    private void filterExplosionBlocks(List<Block> blockList, FFAArena arena) {
        if (arena == null) {
            return;
        }
        Iterator<Block> it = blockList.iterator();
        while (it.hasNext()) {
            Block b = it.next();
            Location loc = b.getLocation();
            boolean inBreakableArea = false;
            for (FFARegion area : arena.getBreakableAreas()) {
                if (!area.contains(loc)) continue;
                inBreakableArea = true;
                break;
            }
            if (inBreakableArea) {
                this.pendingBlocks.add(new PendingBlock(b.getState(), 60000L));
                if (!this.playerPlacedBlocks.contains(loc)) continue;
                this.playerPlacedBlocks.remove(loc);
                continue;
            }
            it.remove();
        }
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Material type;
        ItemStack item;
        Player player = event.getPlayer();
        if (this.isInFFA(player) && (item = event.getItem()) != null && ((type = item.getType()) == Material.ENCHANTED_GOLDEN_APPLE || type == Material.GOLDEN_APPLE || type == Material.COOKED_BEEF || type == Material.GOLDEN_CARROT) && item.getMaxStackSize() > 1) {
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                item.setAmount(64);
                player.updateInventory();
            }, 1L);
        }
    }

    private static class PendingBlock {
        final BlockState state;
        final long restoreTime;

        PendingBlock(BlockState state, long delayMs) {
            this.state = state;
            this.restoreTime = System.currentTimeMillis() + delayMs;
        }
    }
}

