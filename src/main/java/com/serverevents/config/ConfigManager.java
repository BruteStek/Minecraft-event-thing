package com.serverevents.config;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigManager {
    private final ServerEventsPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(ServerEventsPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public boolean allowOverlappingEvents() {
        return config.getBoolean("settings.allow-overlapping-events", true);
    }

    public String guiTitle() {
        return color(config.getString("settings.gui-title", "&8Server Events Control"));
    }

    public String announcement(boolean start, EventType type) {
        String path = start ? "settings.announcements.start" : "settings.announcements.stop";
        String raw = config.getString(path, start ? "&aStarted {event}" : "&cStopped {event}");
        return color(raw
                .replace("{event}", type.displayName())
                .replace("{description}", description(type)));
    }

    public boolean isEnabled(EventType type) {
        return config.getBoolean("events." + type.configKey() + ".enabled", true);
    }

    public String description(EventType type) {
        return config.getString("events." + type.configKey() + ".description", "");
    }

    public double forbiddenFruitChance() {
        return Math.max(0.0, Math.min(100.0, config.getDouble("events.forbidden-fruit.chance", 5.0)));
    }

    public void setForbiddenFruitChance(double chance) {
        double clamped = Math.max(0.0, Math.min(100.0, chance));
        config.set("events.forbidden-fruit.chance", clamped);
        plugin.saveConfig();
    }

    public boolean preventPlayerPlacedLeaves() {
        return config.getBoolean("events.forbidden-fruit.prevent-player-placed-leaves", true);
    }

    public int trailMultiplier(String key) {
        return Math.max(1, config.getInt("events.trail-rush." + key, 2));
    }

    public int minerFavorMultiplier() {
        return Math.max(1, config.getInt("events.miner-favor.multiplier", 2));
    }

    public boolean trackPlacedOres() {
        return config.getBoolean("events.miner-favor.track-placed-ores", true);
    }

    public String anonymousNametag() {
        return config.getString("events.anonymous.nametag", "?????");
    }

    public Set<String> blockedCommands() {
        List<String> list = config.getStringList("events.anonymous.blocked-commands");
        Set<String> set = new HashSet<>();
        for (String cmd : list) {
            set.add(cmd.toLowerCase());
        }
        return set;
    }

    public int shoppingSpreeAmplifier() {
        return Math.max(0, config.getInt("events.shopping-spree.amplifier", 9));
    }

    public static String color(String s) {
        return s == null ? "" : s.replace('&', '§');
    }
}
