package me.arzolk.practice.arena;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;

public interface CachedBlockChange {
    public Location getLocation();

    public BlockData getOriginalBlockData();

    public BlockData getNewBlockData();

    public void rollback();
}

