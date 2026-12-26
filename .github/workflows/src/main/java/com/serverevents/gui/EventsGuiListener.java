package com.serverevents.gui;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class EventsGuiListener implements Listener {
    private static final EventType[] SLOT_MAP = {
            null, null, null, null, null, null, null, null, null, null,
            EventType.FORBIDDEN_FRUIT, EventType.TRAIL_RUSH, null, EventType.MINER_FAVOR, null,
            EventType.ANONYMOUS, EventType.SHOPPING_SPREE
    };
    private static final double[] CHANCE_PRESETS = {1.0, 5.0, 10.0, 25.0};

    private final ServerEventsPlugin plugin;

    public EventsGuiListener(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(plugin.getConfigManager().guiTitle())) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!player.hasPermission("serverevents.admin") && !player.isOp()) return;

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= SLOT_MAP.length) return;
        EventType type = SLOT_MAP[slot];
        if (type == null) return;

        if (type == EventType.FORBIDDEN_FRUIT && event.isShiftClick()) {
            double current = plugin.getConfigManager().forbiddenFruitChance();
            double next = CHANCE_PRESETS[0];
            for (int i = 0; i < CHANCE_PRESETS.length; i++) {
                if (Math.abs(CHANCE_PRESETS[i] - current) < 0.01) {
                    next = CHANCE_PRESETS[(i + 1) % CHANCE_PRESETS.length];
                    break;
                }
            }
            plugin.getConfigManager().setForbiddenFruitChance(next);
            player.sendMessage("§aForbidden Fruit chance set to §e" + next + "%");
            plugin.getGuiManager().open(player);
            return;
        }

        if (event.isRightClick()) {
            plugin.getEventManager().stopEvent(type);
        } else {
            plugin.getEventManager().startEvent(type);
        }
        plugin.getGuiManager().open(player);
    }
}
