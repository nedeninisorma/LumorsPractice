package me.arzolk.practice.arena;

import me.arzolk.practice.arena.CachedBlockChange;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public class CachedBlockChangeImpl
implements CachedBlockChange {
    private final Location location;
    private final BlockData originalBlockData;
    private final BlockData newBlockData;

    public CachedBlockChangeImpl(Location location, BlockData originalBlockData, BlockData newBlockData) {
        this.location = location;
        this.originalBlockData = originalBlockData;
        this.newBlockData = newBlockData;
    }

    @Override
    public Location getLocation() {
        return this.location;
    }

    @Override
    public BlockData getOriginalBlockData() {
        return this.originalBlockData;
    }

    @Override
    public BlockData getNewBlockData() {
        return this.newBlockData;
    }

    @Override
    public void rollback() {
        if (this.location.getWorld() != null) {
            Block block = this.location.getBlock();
            block.setBlockData(this.originalBlockData);
        }
    }
}

