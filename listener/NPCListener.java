package me.arzolk.practice.listener;

import java.lang.reflect.Method;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class NPCListener
implements Listener {
    private final PracticePlugin plugin;

    public NPCListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityClick(PlayerInteractEntityEvent event) {
        if (this.plugin.getNPCManager() == null) {
            return;
        }
        if (Bukkit.getPluginManager().getPlugin("Citizens") == null) {
            return;
        }
        Entity entity = event.getRightClicked();
        Player player = event.getPlayer();
        try {
            Class<?> citizensAPI = Class.forName("net.citizensnpcs.api.CitizensAPI");
            Method getNPCRegistry = citizensAPI.getMethod("getNPCRegistry", new Class[0]);
            Object registry = getNPCRegistry.invoke(null, new Object[0]);
            Class<?> npcRegistry = Class.forName("net.citizensnpcs.api.npc.NPCRegistry");
            Method getNPC = npcRegistry.getMethod("getNPC", Entity.class);
            Object npc = getNPC.invoke(registry, entity);
            if (npc != null) {
                Class<?> npcClass = Class.forName("net.citizensnpcs.api.npc.NPC");
                Method getId = npcClass.getMethod("getId", new Class[0]);
                int npcId = (Integer)getId.invoke(npc, new Object[0]);
                this.plugin.getNPCManager().handleNPCClick(player, npcId);
            }
        } catch (Exception exception) {
            // empty catch block
        }
    }
}

