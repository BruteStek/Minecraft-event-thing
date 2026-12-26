package com.serverevents.listener;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.*;

public class AnonymousListener implements Listener {
    private final ServerEventsPlugin plugin;
    private final Map<UUID, String> savedListNames = new HashMap<>();

    public AnonymousListener(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    public void applyToOnline() {
        String tag = plugin.getConfigManager().anonymousNametag();
        for (Player p : Bukkit.getOnlinePlayers()) {
            applyToPlayer(p, tag);
        }
    }

    public void restoreAllOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            restorePlayer(p);
        }
        savedListNames.clear();
    }

    private void applyToPlayer(Player player, String tag) {
        savedListNames.putIfAbsent(player.getUniqueId(), player.getPlayerListName());
        player.setPlayerListName(tag);
        player.setDisplayName(tag);
    }

    private void restorePlayer(Player player) {
        String original = savedListNames.remove(player.getUniqueId());
        if (original != null) {
            player.setPlayerListName(original);
            player.setDisplayName(player.getName());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        if (plugin.getEventManager().isActive(EventType.ANONYMOUS)) {
            applyToPlayer(event.getPlayer(), plugin.getConfigManager().anonymousNametag());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        restorePlayer(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!plugin.getEventManager().isActive(EventType.ANONYMOUS)) return;
        String msg = event.getMessage().toLowerCase(Locale.ROOT);
        String label = msg.split("\\s+")[0].replaceFirst("^/", "");
        if (plugin.getConfigManager().blockedCommands().contains(label)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cPrivate messaging is disabled during the Anonymous event.");
        }
    }
}
