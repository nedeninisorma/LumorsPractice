package me.arzolk.practice.kit;

import java.util.Arrays;
import java.util.UUID;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Material;

public class CustomKit
extends Kit {
    private final UUID owner;
    private final String customName;

    public CustomKit(UUID owner, String customName, String displayName, Material icon) {
        super("custom_" + owner.toString() + "_" + customName.toLowerCase().replace(" ", "_"), displayName, icon, 0, Arrays.asList("\u00a77Custom Kit", "\u00a77Oyuncu taraf\u0131ndan olu\u015fturuldu"));
        this.owner = owner;
        this.customName = customName;
    }

    public UUID getOwner() {
        return this.owner;
    }

    public String getCustomName() {
        return this.customName;
    }

    public boolean isOwner(UUID uuid) {
        return this.owner.equals(uuid);
    }
}

