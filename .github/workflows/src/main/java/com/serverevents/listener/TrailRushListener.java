package com.serverevents.listener;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class TrailRushListener implements Listener {
    private final ServerEventsPlugin plugin;
    private final Set<String> processedDrops = Collections.synchronizedSet(new HashSet<>());

    public TrailRushListener(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onBreezeDeath(EntityDeathEvent event) {
        if (!plugin.getEventManager().isActive(EventType.TRAIL_RUSH)) return;
        if (event.getEntityType() != EntityType.BREEZE) return;

        int mult = plugin.getConfigManager().trailMultiplier("breeze-rods-multiplier");
        if (mult <= 1) return;

        for (ItemStack drop : event.getDrops()) {
            if (drop.getType() == Material.BREEZE_ROD) {
                drop.setAmount(drop.getAmount() * mult);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onVaultOrSpawnerDrop(BlockDropItemEvent event) {
        if (!plugin.getEventManager().isActive(EventType.TRAIL_RUSH)) return;
        Block block = event.getBlock();
        Material type = block.getType();

        int mult = 1;
        if (type == Material.VAULT) {
            mult = plugin.getConfigManager().trailMultiplier("vault-rewards-multiplier");
        } else if (type == Material.TRIAL_SPAWNER || type == Material.SPAWNER) {
            mult = plugin.getConfigManager().trailMultiplier("spawner-loot-multiplier");
        } else {
            return;
        }
        if (mult <= 1) return;

        String tickKey = block.getWorld().getUID() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ()
                + ":" + event.getBlockState().getBlockData().getAsString();
        if (!processedDrops.add(tickKey)) return;

        for (var itemEntity : event.getItems()) {
            ItemStack stack = itemEntity.getItemStack();
            stack.setAmount(stack.getAmount() * mult);
        }
    }
}
