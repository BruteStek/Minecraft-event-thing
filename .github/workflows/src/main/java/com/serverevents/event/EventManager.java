package com.serverevents.event;

import com.serverevents.ServerEventsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class EventManager {
    private final ServerEventsPlugin plugin;
    private final Set<EventType> active = EnumSet.noneOf(EventType.class);
    private final File stateFile;

    public EventManager(ServerEventsPlugin plugin) {
        this.plugin = plugin;
        this.stateFile = new File(plugin.getDataFolder(), "active-events.yml");
    }

    public boolean isActive(EventType type) {
        return active.contains(type);
    }

    public Set<EventType> getActiveEvents() {
        return Collections.unmodifiableSet(active);
    }

    public boolean startEvent(EventType type) {
        if (!plugin.getConfigManager().isEnabled(type)) return false;
        if (active.contains(type)) return false;
        if (!plugin.getConfigManager().allowOverlappingEvents() && !active.isEmpty()) {
            return false;
        }
        active.add(type);
        saveState();
        plugin.onEventStarted(type);
        Bukkit.broadcastMessage(plugin.getConfigManager().announcement(true, type));
        return true;
    }

    public boolean stopEvent(EventType type) {
        if (!active.remove(type)) return false;
        saveState();
        plugin.onEventStopped(type);
        Bukkit.broadcastMessage(plugin.getConfigManager().announcement(false, type));
        return true;
    }

    public void cleanupAllOnDisable() {
        for (EventType type : new ArrayList<>(active)) {
            plugin.onEventStopped(type);
        }
    }

    public void restoreAfterRestart() {
        if (!stateFile.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(stateFile);
        for (String name : yaml.getStringList("active")) {
            EventType type = EventType.fromInput(name);
            if (type != null && plugin.getConfigManager().isEnabled(type)) {
                active.add(type);
                plugin.onEventStarted(type);
            }
        }
    }

    private void saveState() {
        YamlConfiguration yaml = new YamlConfiguration();
        List<String> names = active.stream().map(EventType::name).toList();
        yaml.set("active", names);
        try {
            yaml.save(stateFile);
        } catch (IOException ex) {
            plugin.getLogger().warning("Failed to persist active-events.yml: " + ex.getMessage());
        }
    }
}
