package me.arzolk.practice.queue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.party.Party;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class DuoQueueManager {
    private final PracticePlugin plugin;
    private final Map<String, Map<Boolean, List<QueueParticipant>>> duoQueues;

    public DuoQueueManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.duoQueues = new ConcurrentHashMap<String, Map<Boolean, List<QueueParticipant>>>();
        this.startMatchmakingTask();
    }

    public void addToQueue(Party party, Kit kit, boolean ranked) {
        if (party.getSize() != 2) {
            party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cDuo queue için partide tam 2 oyuncu olmalı!");
            return;
        }
        this.removeFromQueue(party);
        this.duoQueues.computeIfAbsent(kit.getName(), k -> new ConcurrentHashMap<Boolean, List<QueueParticipant>>()).computeIfAbsent(ranked, r -> Collections.synchronizedList(new ArrayList<QueueParticipant>())).add(new QueueParticipant(party));
        party.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§a" + kit.getDisplayName() + " §7kitine " + (ranked ? "§cPuanlı" : "§aPuansız") + " §7duo queue'ya eklendiniz! (Parti)");
    }

    public void addToQueue(Player player, Kit kit, boolean ranked) {
        this.removeFromQueue(player);
        this.duoQueues.computeIfAbsent(kit.getName(), k -> new ConcurrentHashMap<Boolean, List<QueueParticipant>>()).computeIfAbsent(ranked, r -> Collections.synchronizedList(new ArrayList<QueueParticipant>())).add(new QueueParticipant(player));
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§a" + kit.getDisplayName() + " §7kitine " + (ranked ? "§cPuanlı" : "§aPuansız") + " §7duo queue'ya eklendiniz! (Solo)");
    }

    public void removeFromQueue(Party party) {
        for (Map<Boolean, List<QueueParticipant>> rankedMap : this.duoQueues.values()) {
            for (List<QueueParticipant> participants : rankedMap.values()) {
                participants.removeIf(p -> p.isParty() && p.getParty().equals(party));
            }
        }
    }

    public void removeFromQueue(Player player) {
        for (Map<Boolean, List<QueueParticipant>> rankedMap : this.duoQueues.values()) {
            for (List<QueueParticipant> participants : rankedMap.values()) {
                participants.removeIf(p -> !p.isParty() && p.getPlayer().getUniqueId().equals(player.getUniqueId()));
            }
        }
    }

    public boolean isInQueue(Party party) {
        for (Map<Boolean, List<QueueParticipant>> rankedMap : this.duoQueues.values()) {
            for (List<QueueParticipant> participants : rankedMap.values()) {
                if (!participants.stream().anyMatch(p -> p.isParty() && p.getParty().equals(party))) continue;
                return true;
            }
        }
        return false;
    }

    public boolean isInQueue(Player player) {
        for (Map<Boolean, List<QueueParticipant>> rankedMap : this.duoQueues.values()) {
            for (List<QueueParticipant> participants : rankedMap.values()) {
                if (!participants.stream().anyMatch(p -> !p.isParty() && p.getPlayer().getUniqueId().equals(player.getUniqueId()))) continue;
                return true;
            }
        }
        return false;
    }

    public int getQueueSize(String kitName) {
        Map<Boolean, List<QueueParticipant>> kitQueues = this.duoQueues.get(kitName);
        if (kitQueues == null) {
            return 0;
        }
        int total = 0;
        for (List<QueueParticipant> queue : kitQueues.values()) {
            for (QueueParticipant p : queue) {
                total += p.isParty() ? 2 : 1;
            }
        }
        return total;
    }

    public int getTotalQueueSize() {
        int total = 0;
        for (String kit : this.duoQueues.keySet()) {
            total += this.getQueueSize(kit);
        }
        return total;
    }

    private void startMatchmakingTask() {
        this.plugin.getServer().getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            for (Map.Entry<String, Map<Boolean, List<QueueParticipant>>> kitEntry : this.duoQueues.entrySet()) {
                String kitName = kitEntry.getKey();
                Kit kit = this.plugin.getKitManager().getKit(kitName);
                if (kit == null) continue;
                for (Map.Entry<Boolean, List<QueueParticipant>> rankedEntry : kitEntry.getValue().entrySet()) {
                    List<QueueParticipant> queue;
                    List<QueueParticipant> list;
                    boolean ranked = rankedEntry.getKey();
                    List<QueueParticipant> list2 = list = (queue = rankedEntry.getValue());
                    synchronized (list2) {
                        int totalSlots = 0;
                        for (QueueParticipant p : queue) {
                            totalSlots += p.isParty() ? 2 : 1;
                        }
                        if (totalSlots < 4) {
                            continue;
                        }
                        List<QueueParticipant> selected = this.findMatch(queue);
                        if (selected != null) {
                            queue.removeAll(selected);
                            this.startMatch(selected, kit, ranked);
                        }
                    }
                }
            }
        }, 20L, 20L);
    }

    private List<QueueParticipant> findMatch(List<QueueParticipant> queue) {
        ArrayList<QueueParticipant> parties = new ArrayList<QueueParticipant>();
        ArrayList<QueueParticipant> solos = new ArrayList<QueueParticipant>();
        for (QueueParticipant p : queue) {
            if (p.isParty()) {
                parties.add(p);
                continue;
            }
            solos.add(p);
        }
        if (parties.size() >= 2) {
            return Arrays.asList((QueueParticipant)parties.get(0), (QueueParticipant)parties.get(1));
        }
        if (parties.size() >= 1 && solos.size() >= 2) {
            return Arrays.asList((QueueParticipant)parties.get(0), (QueueParticipant)solos.get(0), (QueueParticipant)solos.get(1));
        }
        if (solos.size() >= 4) {
            return Arrays.asList((QueueParticipant)solos.get(0), (QueueParticipant)solos.get(1), (QueueParticipant)solos.get(2), (QueueParticipant)solos.get(3));
        }
        return null;
    }

    private void startMatch(List<QueueParticipant> selected, Kit kit, boolean ranked) {
        ArrayList<Player> team1 = new ArrayList<Player>();
        ArrayList<Player> team2 = new ArrayList<Player>();
        if (selected.size() == 2) {
            team1.addAll(selected.get(0).getParty().getOnlineMembers());
            team2.addAll(selected.get(1).getParty().getOnlineMembers());
        } else if (selected.size() == 3) {
            team1.addAll(selected.get(0).getParty().getOnlineMembers());
            team2.add(selected.get(1).getPlayer());
            team2.add(selected.get(2).getPlayer());
        } else if (selected.size() == 4) {
            team1.add(selected.get(0).getPlayer());
            team1.add(selected.get(1).getPlayer());
            team2.add(selected.get(2).getPlayer());
            team2.add(selected.get(3).getPlayer());
        }
        if (team1.size() == 2 && team2.size() == 2) {
            this.plugin.getMatchManager().startDuoMatch((Player)team1.get(0), (Player)team1.get(1), (Player)team2.get(0), (Player)team2.get(1), kit, ranked);
        }
    }

    public void shutdown() {
        this.duoQueues.clear();
    }

    private static class QueueParticipant {
        private final Party party;
        private final Player player;
        private final boolean isParty;

        public QueueParticipant(Party party) {
            this.party = party;
            this.player = null;
            this.isParty = true;
        }

        public QueueParticipant(Player player) {
            this.party = null;
            this.player = player;
            this.isParty = false;
        }

        public boolean isParty() {
            return this.isParty;
        }

        public Party getParty() {
            return this.party;
        }

        public Player getPlayer() {
            return this.player;
        }
    }
}

