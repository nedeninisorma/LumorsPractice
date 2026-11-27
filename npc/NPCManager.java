package me.arzolk.practice.npc;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class NPCManager {
    private final PracticePlugin plugin;
    private final Map<UUID, Integer> playerNPCs;
    private final Map<UUID, String> playerLastKits;
    private final Map<UUID, Boolean> playerLastRanked;
    private final Map<UUID, Object> playerHolograms;

    public NPCManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.playerNPCs = new HashMap<UUID, Integer>();
        this.playerLastKits = new HashMap<UUID, String>();
        this.playerLastRanked = new HashMap<UUID, Boolean>();
        this.playerHolograms = new HashMap<UUID, Object>();
        if (Bukkit.getPluginManager().getPlugin("Citizens") == null) {
            plugin.getLogger().warning("Citizens plugin bulunamad\u0131! NPC sistemi devre d\u0131\u015f\u0131.");
            return;
        }
        if (Bukkit.getPluginManager().getPlugin("DecentHolograms") == null) {
            plugin.getLogger().warning("DecentHolograms plugin bulunamad\u0131! NPC hologramlar\u0131 devre d\u0131\u015f\u0131.");
        }
        this.startUpdateTask();
    }

    public void createNPCForPlayer(Player player) {
        if (!this.plugin.getConfig().getBoolean("npc.enabled", true)) {
            return;
        }
        if (Bukkit.getPluginManager().getPlugin("Citizens") == null) {
            return;
        }
        String lastKitName = this.plugin.getPlayerDataManager().getLastKitName(player.getUniqueId());
        boolean lastRanked = this.plugin.getPlayerDataManager().getLastMatchRanked(player.getUniqueId());
        if (lastKitName == null || lastKitName.isEmpty()) {
            return;
        }
        this.removeNPCForPlayer(player);
        Location npcLoc = this.getNPCLocation();
        if (npcLoc == null) {
            this.plugin.getLogger().warning("NPC konumu ayarlanmam\u0131\u015f veya d\u00fcnya yok!");
            return;
        }
        try {
            Class<?> citizensAPI = Class.forName("net.citizensnpcs.api.CitizensAPI");
            Method getNPCRegistry = citizensAPI.getMethod("getNPCRegistry", new Class[0]);
            Object registry = getNPCRegistry.invoke(null, new Object[0]);
            Class<?> npcRegistry = Class.forName("net.citizensnpcs.api.npc.NPCRegistry");
            Method createNPC = npcRegistry.getMethod("createNPC", EntityType.class, String.class);
            Object npc = createNPC.invoke(registry, EntityType.PLAYER, "");
            Class<?> npcClass = Class.forName("net.citizensnpcs.api.npc.NPC");
            Method spawn = npcClass.getMethod("spawn", Location.class);
            spawn.invoke(npc, npcLoc);
            try {
                Method dataMethod = npcClass.getMethod("data", new Class[0]);
                Object npcData = dataMethod.invoke(npc, new Object[0]);
                Method setMethod = npcData.getClass().getMethod("set", String.class, Object.class);
                setMethod.invoke(npcData, "nameplate-visible", false);
            } catch (Exception e) {
                try {
                    Method setMetadata = npcClass.getMethod("setMetadata", String.class, Object.class);
                    setMetadata.invoke(npc, "nameplate-visible", false);
                } catch (Exception ex) {
                    this.plugin.getLogger().warning("NPC isim etiketi gizlenemedi (DataKey/Metadata hatas\u0131): " + ex.getMessage());
                }
            }
            try {
                Method getTrait = npcClass.getMethod("getTrait", Class.class);
                Class<?> skinTraitClass = Class.forName("net.citizensnpcs.trait.SkinTrait");
                Object skinTrait = getTrait.invoke(npc, skinTraitClass);
                if (skinTrait != null) {
                    String skinName = this.plugin.getConfig().getString("npc.skin", "TheoBaldTheBird");
                    Method setSkinName = skinTraitClass.getMethod("setSkinName", String.class);
                    setSkinName.invoke(skinTrait, skinName);
                }
            } catch (Exception e) {
                this.plugin.getLogger().warning("NPC skin ayarlanamad\u0131 (SkinTrait hatas\u0131).");
            }
            Method getId = npcClass.getMethod("getId", new Class[0]);
            int npcId = (Integer)getId.invoke(npc, new Object[0]);
            this.playerNPCs.put(player.getUniqueId(), npcId);
            this.playerLastKits.put(player.getUniqueId(), lastKitName);
            this.playerLastRanked.put(player.getUniqueId(), lastRanked);
            Method getEntity = npcClass.getMethod("getEntity", new Class[0]);
            Object entity = getEntity.invoke(npc, new Object[0]);
            if (entity instanceof Entity) {
                Entity bukkitEntity = (Entity)entity;
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getUniqueId().equals(player.getUniqueId())) continue;
                    p.hideEntity((Plugin)this.plugin, bukkitEntity);
                }
            }
            this.createHologram(player, npcLoc, lastKitName, lastRanked);
            this.plugin.getLogger().info("NPC olu\u015fturuldu: " + player.getName() + " i\u00e7in kit: " + lastKitName + " (ID: " + npcId + ")");
        } catch (Exception e) {
            this.plugin.getLogger().severe("NPC olu\u015fturma hatas\u0131: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void removeNPCForPlayer(Player player) {
        Integer npcId = this.playerNPCs.remove(player.getUniqueId());
        if (npcId != null && Bukkit.getPluginManager().getPlugin("Citizens") != null) {
            try {
                Class<?> citizensAPI = Class.forName("net.citizensnpcs.api.CitizensAPI");
                Method getNPCRegistry = citizensAPI.getMethod("getNPCRegistry", new Class[0]);
                Object registry = getNPCRegistry.invoke(null, new Object[0]);
                Class<?> npcRegistry = Class.forName("net.citizensnpcs.api.npc.NPCRegistry");
                Method getById = npcRegistry.getMethod("getById", Integer.TYPE);
                Object npc = getById.invoke(registry, npcId);
                if (npc != null) {
                    Class<?> npcClass = Class.forName("net.citizensnpcs.api.npc.NPC");
                    Method destroy = npcClass.getMethod("destroy", new Class[0]);
                    destroy.invoke(npc, new Object[0]);
                }
            } catch (Exception e) {
                this.plugin.getLogger().warning("NPC silme hatas\u0131: " + e.getMessage());
            }
        }
        this.removeHologram(player);
    }

    private void createHologram(Player player, Location loc, String kitName, boolean ranked) {
        block6: {
            if (Bukkit.getPluginManager().getPlugin("DecentHolograms") == null) {
                return;
            }
            try {
                Kit kit = this.plugin.getKitManager().getKit(kitName);
                String kitDisplayName = kit != null ? kit.getDisplayName() : kitName;
                kitDisplayName = StringUtil.capitalize(kitDisplayName);
                ArrayList<Object> lines = new ArrayList<Object>();
                String colorCode = StringUtil.translateHexColors(kit != null ? kit.getColor() : "#e0e0e0");
                lines.add(colorCode + "§l" + kitDisplayName);
                lines.add("");
                int playingCount = this.plugin.getMatchManager().getPlayersInKitMatches(kitName);
                int queueCount = this.plugin.getQueueManager().getKitQueueCount(kitName);
                lines.add(colorCode + "● §7Sava\u015fta: " + colorCode + playingCount);
                lines.add(colorCode + "● §7S\u0131rada: " + colorCode + queueCount);
                lines.add("");
                lines.add(colorCode + "S\u0131raya girmek i\u00e7in t\u0131kla!");
                Class<?> dhAPI = Class.forName("eu.decentsoftware.holograms.api.DHAPI");
                Method getHologram = dhAPI.getMethod("getHologram", String.class);
                String holoName = "practice_npc_" + String.valueOf(player.getUniqueId());
                Object existingHolo = getHologram.invoke(null, holoName);
                if (existingHolo != null) {
                    Method setHologramLines = dhAPI.getMethod("setHologramLines", existingHolo.getClass(), List.class);
                    setHologramLines.invoke(null, existingHolo, lines);
                    this.playerHolograms.put(player.getUniqueId(), existingHolo);
                } else {
                    Method createHologram = dhAPI.getMethod("createHologram", String.class, Location.class, List.class);
                    Object hologram = createHologram.invoke(null, holoName, loc.clone().add(0.0, 2.2, 0.0), lines);
                    if (hologram != null) {
                        Method setDefaultVisible = hologram.getClass().getMethod("setDefaultVisible", Boolean.TYPE);
                        setDefaultVisible.invoke(hologram, false);
                        Method show = hologram.getClass().getMethod("show", Player.class, Integer.TYPE);
                        show.invoke(hologram, player, 0);
                        this.playerHolograms.put(player.getUniqueId(), hologram);
                    }
                }
            } catch (Exception e) {
                this.plugin.getLogger().warning("Hologram g\u00fcncelleme/olu\u015fturma hatas\u0131: " + e.getMessage());
                if (e.getCause() == null) break block6;
                this.plugin.getLogger().warning("Hata nedeni: " + e.getCause().getMessage());
            }
        }
    }

    private void removeHologram(Player player) {
        if (Bukkit.getPluginManager().getPlugin("DecentHolograms") == null) {
            return;
        }
        this.playerHolograms.remove(player.getUniqueId());
        String holoName = "practice_npc_" + String.valueOf(player.getUniqueId());
        try {
            Class<?> dhAPI = Class.forName("eu.decentsoftware.holograms.api.DHAPI");
            Method getHologram = dhAPI.getMethod("getHologram", String.class);
            Object holo = getHologram.invoke(null, holoName);
            if (holo != null) {
                Method removeHologram = dhAPI.getMethod("removeHologram", String.class);
                removeHologram.invoke(null, holoName);
            }
        } catch (Exception e) {
            this.plugin.getLogger().warning("Hologram silme hatas\u0131: " + e.getMessage());
        }
    }

    private Location getNPCLocation() {
        if (!this.plugin.getConfig().contains("npc.location.world")) {
            return null;
        }
        String worldName = this.plugin.getConfig().getString("npc.location.world");
        World world = this.plugin.getServer().getWorld(worldName);
        if (world == null) {
            this.plugin.getLogger().warning("NPC World '" + worldName + "' not found! Check config.yml.");
            return null;
        }
        double x = this.plugin.getConfig().getDouble("npc.location.x", 0.5);
        double y = this.plugin.getConfig().getDouble("npc.location.y", 70.0);
        double z = this.plugin.getConfig().getDouble("npc.location.z", 0.5);
        float yaw = (float)this.plugin.getConfig().getDouble("npc.location.yaw", 0.0);
        float pitch = (float)this.plugin.getConfig().getDouble("npc.location.pitch", 0.0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void handleNPCClick(Player player, int npcId) {
        Integer playerNPCId = this.playerNPCs.get(player.getUniqueId());
        if (playerNPCId == null || !playerNPCId.equals(npcId)) {
            return;
        }
        String lastKitName = this.playerLastKits.get(player.getUniqueId());
        Boolean lastRanked = this.playerLastRanked.get(player.getUniqueId());
        if (lastKitName == null || lastRanked == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSon oynad\u0131\u011f\u0131n mod bulunamad\u0131!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(lastKitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a7e" + lastKitName);
            return;
        }
        this.plugin.getQueueManager().addToQueue(player, kit, lastRanked);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + kit.getDisplayName() + " \u00a77kitine " + (lastRanked != false ? "\u00a7cRanked" : "\u00a7aUnranked") + " \u00a77kuyru\u011fa eklendin!");
    }

    public void handleJoin(Player player) {
        if (Bukkit.getPluginManager().getPlugin("Citizens") != null) {
            try {
                Class<?> citizensAPI = Class.forName("net.citizensnpcs.api.CitizensAPI");
                Method getNPCRegistry = citizensAPI.getMethod("getNPCRegistry", new Class[0]);
                Object registry = getNPCRegistry.invoke(null, new Object[0]);
                Class<?> npcRegistry = Class.forName("net.citizensnpcs.api.npc.NPCRegistry");
                Method getById = npcRegistry.getMethod("getById", Integer.TYPE);
                Class<?> npcClass = Class.forName("net.citizensnpcs.api.npc.NPC");
                Method getEntity = npcClass.getMethod("getEntity", new Class[0]);
                for (Map.Entry<UUID, Integer> entry : this.playerNPCs.entrySet()) {
                    Object entity;
                    Object npc;
                    if (entry.getKey().equals(player.getUniqueId()) || (npc = getById.invoke(registry, entry.getValue())) == null || !((entity = getEntity.invoke(npc, new Object[0])) instanceof Entity)) continue;
                    player.hideEntity((Plugin)this.plugin, (Entity)entity);
                }
            } catch (Exception exception) {
                // empty catch block
            }
        }
    }

    private void startUpdateTask() {
        new BukkitRunnable(){

            public void run() {
                if (Bukkit.getPluginManager().getPlugin("DecentHolograms") == null) {
                    return;
                }
                for (Map.Entry<UUID, Integer> entry : NPCManager.this.playerNPCs.entrySet()) {
                    Location loc;
                    Player player = Bukkit.getPlayer((UUID)entry.getKey());
                    if (player == null || !player.isOnline()) continue;
                    String kitName = NPCManager.this.playerLastKits.get(entry.getKey());
                    Boolean ranked = NPCManager.this.playerLastRanked.get(entry.getKey());
                    if (kitName == null || ranked == null || (loc = NPCManager.this.getNPCLocation()) == null) continue;
                    NPCManager.this.createHologram(player, loc, kitName, ranked);
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 100L);
    }

    public void shutdown() {
        for (UUID playerUUID : new ArrayList<UUID>(this.playerNPCs.keySet())) {
            Player player = Bukkit.getPlayer((UUID)playerUUID);
            if (player != null) {
                this.removeNPCForPlayer(player);
                continue;
            }
            Integer npcId = this.playerNPCs.get(playerUUID);
            if (npcId == null || Bukkit.getPluginManager().getPlugin("Citizens") == null) continue;
            try {
                Class<?> citizensAPI = Class.forName("net.citizensnpcs.api.CitizensAPI");
                Method getNPCRegistry = citizensAPI.getMethod("getNPCRegistry", new Class[0]);
                Object registry = getNPCRegistry.invoke(null, new Object[0]);
                Class<?> npcRegistry = Class.forName("net.citizensnpcs.api.npc.NPCRegistry");
                Method getById = npcRegistry.getMethod("getById", Integer.TYPE);
                Object npc = getById.invoke(registry, npcId);
                if (npc == null) continue;
                Class<?> npcClass = Class.forName("net.citizensnpcs.api.npc.NPC");
                Method destroy = npcClass.getMethod("destroy", new Class[0]);
                destroy.invoke(npc, new Object[0]);
            } catch (Exception exception) {}
        }
        this.playerNPCs.clear();
        this.playerLastKits.clear();
        this.playerLastRanked.clear();
        this.playerHolograms.clear();
    }
}

