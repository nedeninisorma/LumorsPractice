package me.arzolk.practice.util;

import java.util.Map;
import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

public abstract class FFARegion
implements ConfigurationSerializable {
    public abstract boolean contains(Location var1);

    public abstract Map<String, Object> serialize();
}

