package me.arzolk.practice.party;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Party {
    private UUID leader;
    private final Set<UUID> members;
    private int maxSize;
    private final long createdAt;
    private boolean open = false;
    private boolean allInvite = false;

    public Party(UUID leader, int maxSize) {
        this.leader = leader;
        this.members = new HashSet<UUID>();
        this.members.add(leader);
        this.maxSize = maxSize;
        this.createdAt = System.currentTimeMillis();
    }

    public UUID getLeader() {
        return this.leader;
    }

    public void setLeader(UUID leader) {
        this.leader = leader;
    }

    public Set<UUID> getMembers() {
        return new HashSet<UUID>(this.members);
    }

    public List<Player> getOnlineMembers() {
        ArrayList<Player> online = new ArrayList<Player>();
        for (UUID uuid : this.members) {
            Player player = Bukkit.getPlayer((UUID)uuid);
            if (player == null || !player.isOnline()) continue;
            online.add(player);
        }
        return online;
    }

    public boolean addMember(UUID uuid) {
        if (this.members.size() >= this.maxSize) {
            return false;
        }
        return this.members.add(uuid);
    }

    public boolean removeMember(UUID uuid) {
        return this.members.remove(uuid);
    }

    public boolean isMember(UUID uuid) {
        return this.members.contains(uuid);
    }

    public boolean isLeader(UUID uuid) {
        return this.leader.equals(uuid);
    }

    public int getSize() {
        return this.members.size();
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public boolean isFull() {
        return this.members.size() >= this.maxSize;
    }

    public void sendMessage(String message) {
        for (Player player : this.getOnlineMembers()) {
            player.sendMessage(message);
        }
    }

    public long getCreatedAt() {
        return this.createdAt;
    }

    public boolean isOpen() {
        return this.open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public boolean isAllInvite() {
        return this.allInvite;
    }

    public void setAllInvite(boolean allInvite) {
        this.allInvite = allInvite;
    }
}

