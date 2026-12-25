package com.serverevents.event;

public enum EventType {
    FORBIDDEN_FRUIT("forbidden-fruit", "Forbidden Fruit"),
    TRAIL_RUSH("trail-rush", "Trail Rush"),
    MINER_FAVOR("miner-favor", "Miner Favor"),
    ANONYMOUS("anonymous", "Anonymous"),
    SHOPPING_SPREE("shopping-spree", "Shopping Spree");

    private final String configKey;
    private final String displayName;

    EventType(String configKey, String displayName) {
        this.configKey = configKey;
        this.displayName = displayName;
    }

    public String configKey() { return configKey; }
    public String displayName() { return displayName; }

    public static EventType fromInput(String input) {
        if (input == null) return null;
        String norm = input.trim().toLowerCase().replace('_', '-');
        for (EventType type : values()) {
            if (type.configKey.equals(norm) || type.name().equalsIgnoreCase(input)) {
                return type;
            }
        }
        return null;
    }
}
