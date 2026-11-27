package me.arzolk.practice.arena;

import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.arena.ArenaManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.match.Match;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface Arena {
    public static Arena getArena(String name) {
        PracticePlugin plugin = PracticePlugin.getInstance();
        if (plugin == null || plugin.getArenaManager() == null) {
            return null;
        }
        return plugin.getArenaManager().getTemplateArena(name);
    }

    public static void load(PracticePlugin plugin) {
    }

    public static Arena findEmptyBuildArena(Player player, Kit kit) {
        return ArenaManager.findEmptyBuildArena(player, kit);
    }

    public static Arena findEmptyArena(Player player, Kit kit) {
        return ArenaManager.findEmptyArena(player, kit);
    }

    public void saveForPractice();

    public boolean removeFromPractice();

    public boolean canRollback();

    public void rollbackArena(Match var1);

    public void quickRollback();

    public ArenaGameMode getGameMode();

    public double getDeathLevel();

    public Location getPortal1();

    public Location getPortal2();

    public Location getBed1();

    public Location getBed2();

    public void setUsing(boolean var1, Match var2);

    public boolean isUsing();

    public boolean isBuild();

    public boolean isFFA();

    public boolean isEventArena();

    public void setFFA(boolean var1);

    public boolean needsRollback();

    public void setBuild(boolean var1);

    public Location getLoc1();

    public Location getLoc2();

    public Location getCenter();

    public boolean hasWall();

    public List<String> getKits();

    public void setUsing(boolean var1);

    public void setKits(List<String> var1);

    public String getName();

    public String getDisplayName();

    public void setDisplayName(String var1);

    public void setLoc1(Location var1);

    public void setLoc2(Location var1);

    public void setCorner1(Location var1);

    public void setCorner2(Location var1);

    public Location getCorner1();

    public Location getCorner2();

    public void setCurrentMatch(Match var1);

    public void setCenter(Location var1);

    public Match getCurrentMatch();

    public int getCustomMaxChangesPerTick();

    public void setCustomMaxChangesPerTick(int var1);

    public void sendPossibleWrongWorldInfo(Player var1);

    public void removeItems();

    public ItemStack getIcon();

    public void setIcon(ItemStack var1);

    public Location getSpawn1();

    public void setSpawn1(Location var1);

    public Location getSpawn2();

    public void setSpawn2(Location var1);

    public Location getPos1();

    public Location getPos2();

    public Location getMinimum();

    public void setMinimum(Location var1);

    public Location getMaximum();

    public void setMaximum(Location var1);

    default public boolean isInsideBuildRegion(Location loc) {
        Location c1 = this.getCorner1();
        Location c2 = this.getCorner2();
        if (c1 == null || c2 == null) {
            return true;
        }
        if (loc.getWorld() == null || !loc.getWorld().equals((Object)c1.getWorld())) {
            return false;
        }
        double minX = Math.min(c1.getX(), c2.getX());
        double maxX = Math.max(c1.getX(), c2.getX());
        double minY = Math.min(c1.getY(), c2.getY());
        double maxY = Math.max(c1.getY(), c2.getY());
        double minZ = Math.min(c1.getZ(), c2.getZ());
        double maxZ = Math.max(c1.getZ(), c2.getZ());
        return loc.getX() >= minX && loc.getX() <= maxX && loc.getY() >= minY && loc.getY() <= maxY && loc.getZ() >= minZ && loc.getZ() <= maxZ;
    }
}

