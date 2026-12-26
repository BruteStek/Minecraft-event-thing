package com.serverevents.command;

import com.serverevents.ServerEventsPlugin;
import com.serverevents.event.EventType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EventsCommand implements CommandExecutor, TabCompleter {
    private final ServerEventsPlugin plugin;

    public EventsCommand(ServerEventsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("serverevents.admin") && !sender.isOp()) {
            sender.sendMessage("§cOnly OP administrators can use this command.");
            return true;
        }

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("§cOnly players can open the GUI.");
                return true;
            }
            plugin.getGuiManager().open(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                sender.sendMessage("§6Active Events:");
                for (EventType type : EventType.values()) {
                    boolean active = plugin.getEventManager().isActive(type);
                    sender.sendMessage(" §7- §e" + type.displayName() + ": " + (active ? "§aACTIVE" : "§cINACTIVE"));
                }
            }
            case "reload" -> {
                plugin.getConfigManager().reload();
                sender.sendMessage("§aServerEvents configuration reloaded.");
            }
            case "start", "stop" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /events " + args[0].toLowerCase() + " <event>");
                    return true;
                }
                EventType type = EventType.fromInput(args[1]);
                if (type == null) {
                    sender.sendMessage("§cUnknown event: " + args[1]);
                    return true;
                }
                boolean ok = args[0].equalsIgnoreCase("start")
                        ? plugin.getEventManager().startEvent(type)
                        : plugin.getEventManager().stopEvent(type);
                sender.sendMessage(ok
                        ? "§aUpdated " + type.displayName() + "."
                        : "§cCould not change state (already active/inactive, disabled, or overlap blocked).");
            }
            default -> sender.sendMessage("§cUsage: /events [start|stop|list|reload]");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("serverevents.admin") && !sender.isOp()) return Collections.emptyList();
        if (args.length == 1) return Arrays.asList("start", "stop", "list", "reload");
        if (args.length == 2 && (args[0].equalsIgnoreCase("start") || args[0].equalsIgnoreCase("stop"))) {
            return Arrays.stream(EventType.values()).map(EventType::configKey).toList();
        }
        return Collections.emptyList();
    }
}
