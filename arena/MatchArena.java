package me.arzolk.practice.arena;

import java.util.List;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.Arena;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.match.Match;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class MatchArena
implements Arena {
    private final UUID matchId = UUID.randomUUID();
    private final TemplateArena template;
    private final World arenasWorld;
    private final Location offset;
    private final Location templateMin;
    private Location spawn1;
    private Location spawn2;
    private Match currentMatch;
    private boolean inUse;

    public MatchArena(TemplateArena template, World arenasWorld, Location offset) {
        this(template, arenasWorld, offset, null);
    }

    public MatchArena(TemplateArena template, World arenasWorld, Location offset, Location templateMin) {
        this.template = template;
        this.arenasWorld = arenasWorld;
        this.offset = offset;
        this.templateMin = templateMin;
        this.inUse = false;
        if (template.getSpawn1() != null) {
            this.spawn1 = this.cloneSpawnLocation(template.getSpawn1(), offset);
            PracticePlugin.getInstance().getLogger().info("MatchArena: Cloned spawn1 from template spawn1: " + String.valueOf(this.spawn1));
        } else {
            PracticePlugin.getInstance().getLogger().warning("MatchArena: No spawn1 in template!");
        }
        if (template.getSpawn2() != null) {
            this.spawn2 = this.cloneSpawnLocation(template.getSpawn2(), offset);
            PracticePlugin.getInstance().getLogger().info("MatchArena: Cloned spawn2 from template spawn2: " + String.valueOf(this.spawn2));
        } else {
            PracticePlugin.getInstance().getLogger().warning("MatchArena: No spawn2 in template!");
        }
    }

    private Location cloneLocation(Location original, Location offset) {
        return new Location(this.arenasWorld, original.getX() + offset.getX(), original.getY() + offset.getY(), original.getZ() + offset.getZ(), original.getYaw(), original.getPitch());
    }

    private Location cloneSpawnLocation(Location original, Location offset) {
        Location min = this.templateMin;
        if (min == null && (min = this.template.getMinimum()) == null) {
            Location pos1 = this.template.getPos1();
            Location pos2 = this.template.getPos2();
            if (pos1 != null && pos2 != null) {
                min = new Location(pos1.getWorld(), Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
            }
        }
        if (min == null) {
            PracticePlugin.getInstance().getLogger().warning("cloneSpawnLocation: No template min! Using offset position.");
            return new Location(this.arenasWorld, offset.getX(), 70.0, offset.getZ(), original.getYaw(), original.getPitch());
        }
        double relX = original.getX() - min.getX();
        double relY = original.getY() - min.getY();
        double relZ = original.getZ() - min.getZ();
        double finalSpawnY = offset.getY() + relY + 0.01;
        Location result = new Location(this.arenasWorld, offset.getX() + relX, finalSpawnY, offset.getZ() + relZ, original.getYaw(), original.getPitch());
        return result;
    }

    @Override
    public String getName() {
        return this.template.getName() + "_" + this.matchId.toString().substring(0, 8);
    }

    @Override
    public String getDisplayName() {
        return this.template.getDisplayName();
    }

    @Override
    public void setDisplayName(String displayName) {
    }

    @Override
    public Location getPos1() {
        if (this.template.getPos1() == null) {
            return null;
        }
        return this.cloneLocation(this.template.getPos1(), this.offset);
    }

    @Override
    public void setLoc1(Location loc1) {
    }

    @Override
    public Location getPos2() {
        if (this.template.getPos2() == null) {
            return null;
        }
        return this.cloneLocation(this.template.getPos2(), this.offset);
    }

    @Override
    public void setLoc2(Location loc2) {
    }

    @Override
    public Location getCenter() {
        if (this.template.getCenter() == null) {
            Location min = this.getMinimum();
            Location max = this.getMaximum();
            if (min != null && max != null) {
                return new Location(this.arenasWorld, (min.getX() + max.getX()) / 2.0, (min.getY() + max.getY()) / 2.0, (min.getZ() + max.getZ()) / 2.0);
            }
            return null;
        }
        return this.cloneLocation(this.template.getCenter(), this.offset);
    }

    @Override
    public void setCenter(Location center) {
    }

    @Override
    public Location getCorner1() {
        if (this.template.getCorner1() == null) {
            return null;
        }
        return this.cloneLocation(this.template.getCorner1(), this.offset);
    }

    @Override
    public void setCorner1(Location corner1) {
    }

    @Override
    public Location getCorner2() {
        if (this.template.getCorner2() == null) {
            return null;
        }
        return this.cloneLocation(this.template.getCorner2(), this.offset);
    }

    @Override
    public void setCorner2(Location corner2) {
    }

    @Override
    public Location getSpawn1() {
        return this.spawn1;
    }

    @Override
    public void setSpawn1(Location spawn1) {
        this.spawn1 = spawn1;
    }

    @Override
    public Location getSpawn2() {
        return this.spawn2;
    }

    @Override
    public void setSpawn2(Location spawn2) {
        this.spawn2 = spawn2;
    }

    @Override
    public Location getMinimum() {
        if (this.template.getMinimum() == null) {
            Location pos1 = this.getPos1();
            Location pos2 = this.getPos2();
            if (pos1 != null && pos2 != null) {
                return new Location(this.arenasWorld, Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
            }
            return null;
        }
        return this.cloneLocation(this.template.getMinimum(), this.offset);
    }

    @Override
    public void setMinimum(Location minimum) {
    }

    @Override
    public Location getMaximum() {
        if (this.template.getMaximum() == null) {
            Location pos1 = this.getPos1();
            Location pos2 = this.getPos2();
            if (pos1 != null && pos2 != null) {
                return new Location(this.arenasWorld, Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
            }
            return null;
        }
        return this.cloneLocation(this.template.getMaximum(), this.offset);
    }

    @Override
    public void setMaximum(Location maximum) {
    }

    @Override
    public List<String> getKits() {
        return this.template.getKits();
    }

    @Override
    public void setKits(List<String> kits) {
    }

    @Override
    public boolean isBuild() {
        return this.template.isBuild();
    }

    @Override
    public void setBuild(boolean build) {
    }

    @Override
    public boolean isFFA() {
        return this.template.isFFA();
    }

    @Override
    public void setFFA(boolean ffa) {
    }

    @Override
    public boolean isEventArena() {
        return this.template.isEventArena();
    }

    @Override
    public ItemStack getIcon() {
        return this.template.getIcon();
    }

    @Override
    public void setIcon(ItemStack icon) {
    }

    @Override
    public int getCustomMaxChangesPerTick() {
        return this.template.getCustomMaxChangesPerTick();
    }

    @Override
    public void setCustomMaxChangesPerTick(int customMaxChangesPerTick) {
    }

    @Override
    public void saveForPractice() {
    }

    @Override
    public boolean removeFromPractice() {
        return true;
    }

    @Override
    public boolean canRollback() {
        return true;
    }

    @Override
    public void rollbackArena(Match match) {
    }

    @Override
    public void quickRollback() {
        Location min = this.getMinimum();
        Location max = this.getMaximum();
        if (min != null && max != null) {
            for (int x = min.getBlockX(); x <= max.getBlockX(); ++x) {
                for (int y = min.getBlockY(); y <= max.getBlockY(); ++y) {
                    for (int z = min.getBlockZ(); z <= max.getBlockZ(); ++z) {
                        this.arenasWorld.getBlockAt(x, y, z).setType(Material.AIR);
                    }
                }
            }
        }
    }

    @Override
    public void setUsing(boolean using, Match match) {
        this.inUse = using;
        this.currentMatch = match;
    }

    @Override
    public void setUsing(boolean using) {
        this.inUse = using;
    }

    @Override
    public boolean isUsing() {
        return this.inUse;
    }

    @Override
    public boolean needsRollback() {
        return this.currentMatch != null && this.currentMatch.hasEnded();
    }

    @Override
    public boolean hasWall() {
        return this.template.hasWall();
    }

    @Override
    public Match getCurrentMatch() {
        return this.currentMatch;
    }

    @Override
    public void setCurrentMatch(Match match) {
        this.currentMatch = match;
    }

    @Override
    public void sendPossibleWrongWorldInfo(Player player) {
        player.sendMessage("\u00a7cYou are in the wrong world! You should be in " + this.arenasWorld.getName());
    }

    @Override
    public void removeItems() {
        Location min = this.getMinimum();
        Location max = this.getMaximum();
        if (min != null && max != null) {
            for (int x = min.getBlockX(); x <= max.getBlockX(); ++x) {
                for (int y = min.getBlockY(); y <= max.getBlockY(); ++y) {
                    for (int z = min.getBlockZ(); z <= max.getBlockZ(); ++z) {
                        this.arenasWorld.getBlockAt(x, y, z);
                    }
                }
            }
        }
    }

    @Override
    public Location getLoc1() {
        return this.getPos1();
    }

    @Override
    public Location getLoc2() {
        return this.getPos2();
    }

    public TemplateArena getTemplate() {
        return this.template;
    }

    public Location getOffset() {
        return this.offset;
    }

    public UUID getMatchId() {
        return this.matchId;
    }

    @Override
    public ArenaGameMode getGameMode() {
        return this.template.getGameMode();
    }

    @Override
    public double getDeathLevel() {
        return this.template.getDeathLevel();
    }

    @Override
    public Location getPortal1() {
        if (this.template.getPortal1() == null) {
            return null;
        }
        return this.cloneSpawnLocation(this.template.getPortal1(), this.offset);
    }

    @Override
    public Location getPortal2() {
        if (this.template.getPortal2() == null) {
            return null;
        }
        return this.cloneSpawnLocation(this.template.getPortal2(), this.offset);
    }

    @Override
    public Location getBed1() {
        if (this.template.getBed1() == null) {
            return null;
        }
        return this.cloneSpawnLocation(this.template.getBed1(), this.offset);
    }

    @Override
    public Location getBed2() {
        if (this.template.getBed2() == null) {
            return null;
        }
        return this.cloneSpawnLocation(this.template.getBed2(), this.offset);
    }
}

