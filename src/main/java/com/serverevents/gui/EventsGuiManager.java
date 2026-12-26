package com.serverevents.gui;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class EventsGuiManager {
    private final ServerEventsPlugin plugin;

    public EventsGuiManager(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, plugin.getConfigManager().guiTitle());
        int[] slots = {10, 11, 13, 15, 16};
        EventType[] types = EventType.values();

        for (int i = 0; i < types.length; i++) {
            EventType type = types[i];
            boolean active = plugin.getEventManager().isActive(type);
            Material icon = active ? Material.LIME_CONCRETE : iconFor(type);
            ItemStack item = new ItemStack(icon);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName((active ? "§a● " : "§c○ ") + "§e" + type.displayName());
                List<String> lore = new ArrayList<>();
                lore.add("§7Status: " + (active ? "§aACTIVE" : "§cINACTIVE"));
                lore.add("§7" + plugin.getConfigManager().description(type));
                if (type == EventType.FORBIDDEN_FRUIT) {
                    lore.add("§6Chance: §f" + plugin.getConfigManager().forbiddenFruitChance() + "%");
                    lore.add("§bShift-Click: §fCycle chance (1% / 5% / 10% / 25%)");
                }
                lore.add("§aLeft-Click: §fStart Event");
                lore.add("§cRight-Click: §fStop Event");
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            inv.setItem(slots[i], item);
        }
        player.openInventory(inv);
    }

    private Material iconFor(EventType type) {
        return switch (type) {
            case FORBIDDEN_FRUIT -> Material.GOLDEN_APPLE;
            case TRAIL_RUSH -> Material.BREEZE_ROD;
            case MINER_FAVOR -> Material.DIAMOND_ORE;
            case ANONYMOUS -> Material.COAL_BLOCK;
            case SHOPPING_SPREE -> Material.EMERALD;
        };
    }
}
