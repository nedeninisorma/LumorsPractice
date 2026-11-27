package me.arzolk.practice.util;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FakeConfigurationSection
implements ConfigurationSection {
    private final Map<String, Object> map;

    public FakeConfigurationSection(Map<String, Object> map) {
        this.map = map;
    }

    @NotNull
    public Set<String> getKeys(boolean deep) {
        return this.map.keySet();
    }

    @NotNull
    public Map<String, Object> getValues(boolean deep) {
        return this.map;
    }

    public boolean contains(@NotNull String path) {
        return this.map.containsKey(path);
    }

    public boolean contains(@NotNull String path, boolean ignoreCase) {
        return this.map.containsKey(path);
    }

    public boolean isSet(@NotNull String path) {
        return this.map.containsKey(path);
    }

    @Nullable
    public String getCurrentPath() {
        return null;
    }

    @NotNull
    public String getName() {
        return "";
    }

    @Nullable
    public Configuration getRoot() {
        return null;
    }

    @Nullable
    public ConfigurationSection getParent() {
        return null;
    }

    @Nullable
    public Object get(@NotNull String path) {
        return this.map.get(path);
    }

    @Nullable
    public Object get(@NotNull String path, @Nullable Object def) {
        return this.map.getOrDefault(path, def);
    }

    public void set(@NotNull String path, @Nullable Object value) {
        this.map.put(path, value);
    }

    @NotNull
    public ConfigurationSection createSection(@NotNull String path) {
        return this;
    }

    @NotNull
    public ConfigurationSection createSection(@NotNull String path, @NotNull Map<?, ?> map) {
        return this;
    }

    @Nullable
    public String getString(@NotNull String path) {
        return (String)this.map.get(path);
    }

    @Nullable
    public String getString(@NotNull String path, @Nullable String def) {
        return (String)this.map.getOrDefault(path, def);
    }

    public boolean isString(@NotNull String path) {
        return this.map.get(path) instanceof String;
    }

    public int getInt(@NotNull String path) {
        return ((Number)this.map.getOrDefault(path, 0)).intValue();
    }

    public int getInt(@NotNull String path, int def) {
        return ((Number)this.map.getOrDefault(path, def)).intValue();
    }

    public boolean isInt(@NotNull String path) {
        return this.map.get(path) instanceof Integer;
    }

    public boolean getBoolean(@NotNull String path) {
        return (Boolean)this.map.getOrDefault(path, false);
    }

    public boolean getBoolean(@NotNull String path, boolean def) {
        return (Boolean)this.map.getOrDefault(path, def);
    }

    public boolean isBoolean(@NotNull String path) {
        return this.map.get(path) instanceof Boolean;
    }

    public double getDouble(@NotNull String path) {
        return ((Number)this.map.getOrDefault(path, 0.0)).doubleValue();
    }

    public double getDouble(@NotNull String path, double def) {
        return ((Number)this.map.getOrDefault(path, def)).doubleValue();
    }

    public boolean isDouble(@NotNull String path) {
        return this.map.get(path) instanceof Double;
    }

    public long getLong(@NotNull String path) {
        return ((Number)this.map.getOrDefault(path, 0L)).longValue();
    }

    public long getLong(@NotNull String path, long def) {
        return ((Number)this.map.getOrDefault(path, def)).longValue();
    }

    public boolean isLong(@NotNull String path) {
        return this.map.get(path) instanceof Long;
    }

    @Nullable
    public List<?> getList(@NotNull String path) {
        return (List<?>)this.map.get(path);
    }

    @Nullable
    public List<?> getList(@NotNull String path, @Nullable List<?> def) {
        return (List<?>)this.map.getOrDefault(path, def);
    }

    public boolean isList(@NotNull String path) {
        return this.map.get(path) instanceof List;
    }

    @NotNull
    public List<String> getStringList(@NotNull String path) {
        return (List<String>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Integer> getIntegerList(@NotNull String path) {
        return (List<Integer>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Boolean> getBooleanList(@NotNull String path) {
        return (List<Boolean>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Double> getDoubleList(@NotNull String path) {
        return (List<Double>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Float> getFloatList(@NotNull String path) {
        return (List<Float>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Long> getLongList(@NotNull String path) {
        return (List<Long>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Byte> getByteList(@NotNull String path) {
        return (List<Byte>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Character> getCharacterList(@NotNull String path) {
        return (List<Character>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Short> getShortList(@NotNull String path) {
        return (List<Short>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @NotNull
    public List<Map<?, ?>> getMapList(@NotNull String path) {
        return (List<Map<?, ?>>)this.map.getOrDefault(path, Collections.emptyList());
    }

    @Nullable
    public <T extends ConfigurationSerializable> T getSerializable(@NotNull String path, @NotNull Class<T> clazz) {
        return null;
    }

    @Nullable
    public <T extends ConfigurationSerializable> T getSerializable(@NotNull String path, @NotNull Class<T> clazz, @Nullable T def) {
        return null;
    }

    @Nullable
    public Vector getVector(@NotNull String path) {
        return null;
    }

    @Nullable
    public Vector getVector(@NotNull String path, @Nullable Vector def) {
        return null;
    }

    public boolean isVector(@NotNull String path) {
        return false;
    }

    @Nullable
    public OfflinePlayer getOfflinePlayer(@NotNull String path) {
        return null;
    }

    @Nullable
    public OfflinePlayer getOfflinePlayer(@NotNull String path, @Nullable OfflinePlayer def) {
        return null;
    }

    public boolean isOfflinePlayer(@NotNull String path) {
        return false;
    }

    @Nullable
    public ItemStack getItemStack(@NotNull String path) {
        return null;
    }

    @Nullable
    public ItemStack getItemStack(@NotNull String path, @Nullable ItemStack def) {
        return null;
    }

    public boolean isItemStack(@NotNull String path) {
        return false;
    }

    @Nullable
    public Color getColor(@NotNull String path) {
        return null;
    }

    @Nullable
    public Color getColor(@NotNull String path, @Nullable Color def) {
        return null;
    }

    public boolean isColor(@NotNull String path) {
        return false;
    }

    @Nullable
    public ConfigurationSection getConfigurationSection(@NotNull String path) {
        Object val = this.map.get(path);
        if (val instanceof Map) {
            return new FakeConfigurationSection((Map)val);
        }
        return null;
    }

    public boolean isConfigurationSection(@NotNull String path) {
        return this.map.get(path) instanceof Map;
    }

    @Nullable
    public ConfigurationSection getDefaultSection() {
        return null;
    }

    public void addDefault(@NotNull String path, @Nullable Object value) {
    }

    @Nullable
    public List<String> getComments(@NotNull String path) {
        return Collections.emptyList();
    }

    @NotNull
    public List<String> getInlineComments(@NotNull String path) {
        return Collections.emptyList();
    }

    public void setComments(@NotNull String path, @Nullable List<String> comments) {
    }

    public void setInlineComments(@NotNull String path, @Nullable List<String> comments) {
    }

    @Nullable
    public Location getLocation(@NotNull String path) {
        return null;
    }

    @Nullable
    public Location getLocation(@NotNull String path, @Nullable Location def) {
        return null;
    }

    public boolean isLocation(@NotNull String path) {
        return false;
    }

    @Nullable
    public <T> T getObject(@NotNull String path, @NotNull Class<T> clazz) {
        return null;
    }

    @Nullable
    public <T> T getObject(@NotNull String path, @NotNull Class<T> clazz, @Nullable T def) {
        return null;
    }
}

