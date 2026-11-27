package me.arzolk.practice.arena;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.util.VoidChunkGeneratorImpl;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.generator.ChunkGenerator;

public class ArenaWorldManager {
    private static final String ARENAS_WORLD_NAME = "arenas";
    private final PracticePlugin plugin;
    private World arenasWorld;

    public ArenaWorldManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.initializeWorld();
    }

    private void initializeWorld() {
        this.arenasWorld = Bukkit.getWorld((String)ARENAS_WORLD_NAME);
        if (this.arenasWorld == null) {
            this.plugin.getLogger().info("Creating arenas world...");
            WorldCreator creator = new WorldCreator(ARENAS_WORLD_NAME);
            creator.type(WorldType.FLAT);
            creator.generator((ChunkGenerator)new VoidChunkGeneratorImpl());
            creator.generateStructures(false);
            this.arenasWorld = creator.createWorld();
            if (this.arenasWorld != null) {
                this.arenasWorld.setAutoSave(false);
                this.arenasWorld.setKeepSpawnInMemory(true);
                this.plugin.getLogger().info("Arenas world created successfully!");
            } else {
                this.plugin.getLogger().severe("Failed to create arenas world!");
            }
        } else {
            this.plugin.getLogger().info("Arenas world already exists, loading...");
            this.arenasWorld.setAutoSave(false);
        }
    }

    public World getArenasWorld() {
        if (this.arenasWorld == null || !Bukkit.getWorlds().contains(this.arenasWorld)) {
            this.initializeWorld();
        }
        return this.arenasWorld;
    }

    public boolean isWorldLoaded() {
        return this.arenasWorld != null && Bukkit.getWorlds().contains(this.arenasWorld);
    }

    public void unloadWorld() {
        if (this.arenasWorld != null && Bukkit.getWorlds().contains(this.arenasWorld)) {
            this.arenasWorld = null;
        }
    }
}

