package com.serverevents.listener;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public class ForbiddenFruitListener implements Listener {
    private final ServerEventsPlugin plugin;

    public ForbiddenFruitListener(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onLeafPlace(BlockPlaceEvent event) {
        if (!plugin.getConfigManager().preventPlayerPlacedLeaves()) return;
        Block b = event.getBlockPlaced();
        if (Tag.LEAVES.isTagged(b.getType()) && b.getBlockData() instanceof Leaves leaves) {
            leaves.setPersistent(true);
            b.setBlockData(leaves, false);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onLeafBreak(BlockBreakEvent event) {
        if (!plugin.getEventManager().isActive(EventType.FORBIDDEN_FRUIT)) return;
        Block block = event.getBlock();
        if (!Tag.LEAVES.isTagged(block.getType())) return;

        if (plugin.getConfigManager().preventPlayerPlacedLeaves()
                && block.getBlockData() instanceof Leaves leaves
                && leaves.isPersistent()) {
            return;
        }

        double chance = plugin.getConfigManager().forbiddenFruitChance();
        if (chance <= 0.0) return;

        if (ThreadLocalRandom.current().nextDouble(100.0) < chance) {
            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5),
                    new ItemStack(Material.GOLDEN_APPLE, 1));
        }
    }
}
