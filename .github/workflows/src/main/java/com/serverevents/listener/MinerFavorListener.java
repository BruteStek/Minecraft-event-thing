package com.serverevents.listener;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class MinerFavorListener implements Listener {
    private static final Set<Material> ORES = EnumSet.of(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, Material.NETHER_GOLD_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.NETHER_QUARTZ_ORE,
            Material.ANCIENT_DEBRIS
    );

    private final ServerEventsPlugin plugin;
    private final NamespacedKey placedOreKey;
    private final Set<String> placedChunksOrCoords = Collections.synchronizedSet(new HashSet<>());

    public MinerFavorListener(ServerEventsPlugin plugin) {
        this.plugin = plugin;
        this.placedOreKey = new NamespacedKey(plugin, "player_placed_ore");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onOrePlace(BlockPlaceEvent event) {
        if (!plugin.getConfigManager().trackPlacedOres()) return;
        Material type = event.getBlockPlaced().getType();
        if (!ORES.contains(type)) return;
        placedChunksOrCoords.add(key(event.getBlockPlaced()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onOreBreak(BlockBreakEvent event) {
        if (!plugin.getEventManager().isActive(EventType.MINER_FAVOR)) return;
        Block block = event.getBlock();
        Material type = block.getType();
        if (!ORES.contains(type)) return;

        String coordKey = key(block);
        boolean isPlaced = placedChunksOrCoords.remove(coordKey);
        if (isPlaced) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        boolean hasSilkTouch = tool.containsEnchantment(Enchantment.SILK_TOUCH);

        int mult = plugin.getConfigManager().minerFavorMultiplier();
        if (mult <= 1) return;

        if (hasSilkTouch) {
            event.setDropItems(false);
            ItemStack oreItem = new ItemStack(type, 1);
            ItemMeta meta = oreItem.getItemMeta();
            if (meta != null) {
                meta.getPersistentDataContainer().set(placedOreKey, PersistentDataType.BYTE, (byte) 1);
                oreItem.setItemMeta(meta);
            }
            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), oreItem);
            return;
        }

        Collection<ItemStack> drops = block.getDrops(tool, player);
        event.setDropItems(false);
        for (ItemStack drop : drops) {
            ItemStack copy = drop.clone();
            copy.setAmount(drop.getAmount() * mult);
            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), copy);
        }
    }

    private String key(Block b) {
        return b.getWorld().getUID() + ":" + b.getX() + ":" + b.getY() + ":" + b.getZ();
    }
}
