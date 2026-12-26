package com.serverevents;

import com.serverevents.command.EventsCommand;
import com.serverevents.config.ConfigManager;
import com.serverevents.event.EventManager;
import com.serverevents.event.EventType;
import com.serverevents.gui.EventsGuiListener;
import com.serverevents.gui.EventsGuiManager;
import com.serverevents.listener.*;
import org.bukkit.plugin.java.JavaPlugin;

public class ServerEventsPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private EventManager eventManager;
    private EventsGuiManager guiManager;

    private ForbiddenFruitListener forbiddenFruitListener;
    private TrailRushListener trailRushListener;
    private MinerFavorListener minerFavorListener;
    private AnonymousListener anonymousListener;
    private ShoppingSpreeListener shoppingSpreeListener;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.eventManager = new EventManager(this);
        this.guiManager = new EventsGuiManager(this);

        this.forbiddenFruitListener = new ForbiddenFruitListener(this);
        this.trailRushListener = new TrailRushListener(this);
        this.minerFavorListener = new MinerFavorListener(this);
        this.anonymousListener = new AnonymousListener(this);
        this.shoppingSpreeListener = new ShoppingSpreeListener(this);

        var pm = getServer().getPluginManager();
        pm.registerEvents(forbiddenFruitListener, this);
        pm.registerEvents(trailRushListener, this);
        pm.registerEvents(minerFavorListener, this);
        pm.registerEvents(anonymousListener, this);
        pm.registerEvents(shoppingSpreeListener, this);
        pm.registerEvents(new EventsGuiListener(this), this);

        var cmd = getCommand("events");
        if (cmd != null) {
            EventsCommand executor = new EventsCommand(this);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        eventManager.restoreAfterRestart();
    }

    @Override
    public void onDisable() {
        if (eventManager != null) {
            eventManager.cleanupAllOnDisable();
        }
    }

    public void onEventStarted(EventType type) {
        if (type == EventType.ANONYMOUS) anonymousListener.applyToOnline();
        if (type == EventType.SHOPPING_SPREE) shoppingSpreeListener.applyToOnline();
    }

    public void onEventStopped(EventType type) {
        if (type == EventType.ANONYMOUS) anonymousListener.restoreAllOnline();
        if (type == EventType.SHOPPING_SPREE) shoppingSpreeListener.removeFromOnline();
    }

    public ConfigManager getConfigManager() { return configManager; }
    public EventManager getEventManager() { return eventManager; }
    public EventsGuiManager getGuiManager() { return guiManager; }
}
