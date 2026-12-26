package com.serverevents.listener;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ShoppingSpreeListener implements Listener {
    private static final int INFINITE_DURATION = PotionEffect.INFINITE_DURATION;
    private final ServerEventsPlugin plugin;
    private final Set<UUID> appliedByEvent = new HashSet<>();

    public ShoppingSpreeListener(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    public void applyToOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            grantEffect(p);
        }
    }

    public void removeFromOnline() {
        for (UUID uuid : new HashSet<>(appliedByEvent)) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                PotionEffect current = p.getPotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE);
                if (current != null && current.getAmplifier() == plugin.getConfigManager().shoppingSpreeAmplifier()) {
                    p.removePotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE);
                }
            }
        }
        appliedByEvent.clear();
    }

    private void grantEffect(Player player) {
        int amp = plugin.getConfigManager().shoppingSpreeAmplifier();
        PotionEffect existing = player.getPotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE);
        if (existing != null && existing.getAmplifier() > amp) {
            return;
        }
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.HERO_OF_THE_VILLAGE,
                INFINITE_DURATION,
                amp,
                false,
                false,
                true
        ));
        appliedByEvent.add(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        if (plugin.getEventManager().isActive(EventType.SHOPPING_SPREE)) {
            grantEffect(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        if (!plugin.getEventManager().isActive(EventType.SHOPPING_SPREE)) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> grantEffect(event.getPlayer()), 1L);
    }
}
