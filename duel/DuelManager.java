package me.arzolk.practice.duel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.duel.DuelRequest;
import me.arzolk.practice.gui.DuelRequestGUI;
import me.arzolk.practice.gui.SettingsGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class DuelManager {
    private final PracticePlugin plugin;
    private final Map<UUID, List<DuelRequest>> incomingRequests;
    private final DuelRequestGUI gui;

    public DuelManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.incomingRequests = new HashMap<UUID, List<DuelRequest>>();
        this.gui = new DuelRequestGUI(plugin);
        this.startCleanupTask();
    }

    public boolean sendRequest(Player requester, Player target, Kit kit, boolean ranked) {
        UUID requesterUUID = requester.getUniqueId();
        UUID targetUUID = target.getUniqueId();
        SettingsGUI settingsGUI = SettingsGUI.getInstance();
        if (settingsGUI != null && !settingsGUI.getSettings(target).isMatchRequestsEnabled()) {
            requester.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c" + target.getName() + " \u00a77ma\u00e7 isteklerini kabul etmiyor!");
            return false;
        }
        if (this.plugin.getQueueManager().isInQueue(requester) || this.plugin.getQueueManager().isInQueue(target) || this.plugin.getMatchManager().getMatch(requester) != null || this.plugin.getMatchManager().getMatch(target) != null) {
            requester.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cDuel g\u00f6nderilemez! Bir veya her iki oyuncu da m\u00fcsait de\u011fil.");
            return false;
        }
        DuelRequest request = new DuelRequest(requesterUUID, targetUUID, kit, ranked);
        this.incomingRequests.computeIfAbsent(targetUUID, k -> new ArrayList()).add(request);
        requester.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + target.getName() + " \u00a77oyuncusuna duel iste\u011fi g\u00f6nderildi!");
        target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a76" + requester.getName() + " \u00a77sana duel iste\u011fi g\u00f6nderdi!");
        target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a77Kit: " + kit.getDisplayName() + " \u00a77| Mod: " + (ranked ? "\u00a7cRanked" : "\u00a7aUnranked"));
        target.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7e/duel accept \u00a77veya \u00a7e/duel deny");
        SoundUtil.playPartyInvite(target);
        return true;
    }

    public boolean acceptRequest(Player player, UUID requesterUUID) {
        List<DuelRequest> requests = this.incomingRequests.get(player.getUniqueId());
        if (requests == null || requests.isEmpty()) {
            return false;
        }
        DuelRequest request = requests.stream().filter(r -> r.getRequester().equals(requesterUUID)).findFirst().orElse(null);
        if (request == null || request.isExpired()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu duel iste\u011fi art\u0131k ge\u00e7erli de\u011fil!");
            return false;
        }
        Player requester = this.plugin.getServer().getPlayer(request.getRequester());
        if (requester == null || !requester.isOnline()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cDuel g\u00f6nderen oyuncu \u00e7evrimd\u0131\u015f\u0131!");
            return false;
        }
        requests.remove(request);
        if (requests.isEmpty()) {
            this.incomingRequests.remove(player.getUniqueId());
        }
        this.plugin.getMatchManager().rematch(requester, player, request.getKit(), request.isRanked());
        requester.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + player.getName() + " \u00a77duel iste\u011fini kabul etti!");
        return true;
    }

    public boolean denyRequest(Player player, UUID requesterUUID) {
        Player requester;
        List<DuelRequest> requests = this.incomingRequests.get(player.getUniqueId());
        if (requests == null || requests.isEmpty()) {
            return false;
        }
        DuelRequest request = requests.stream().filter(r -> r.getRequester().equals(requesterUUID)).findFirst().orElse(null);
        if (request == null) {
            return false;
        }
        requests.remove(request);
        if (requests.isEmpty()) {
            this.incomingRequests.remove(player.getUniqueId());
        }
        if ((requester = this.plugin.getServer().getPlayer(request.getRequester())) != null && requester.isOnline()) {
            requester.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7c" + player.getName() + " \u00a77duel iste\u011fini reddetti!");
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cDuel iste\u011fi reddedildi!");
        return true;
    }

    public void openRequestGUI(Player player) {
        List<DuelRequest> requests = this.incomingRequests.get(player.getUniqueId());
        if (requests == null || requests.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBekleyen duel iste\u011fin yok!");
            return;
        }
        this.gui.open(player, requests);
    }

    public List<DuelRequest> getRequests(Player player) {
        return this.incomingRequests.getOrDefault(player.getUniqueId(), new ArrayList());
    }

    private void startCleanupTask() {
        this.plugin.getServer().getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            for (List<DuelRequest> requests : new ArrayList<List<DuelRequest>>(this.incomingRequests.values())) {
                requests.removeIf(DuelRequest::isExpired);
            }
            this.incomingRequests.entrySet().removeIf(entry -> ((List)entry.getValue()).isEmpty());
        }, 20L, 100L);
    }
}

