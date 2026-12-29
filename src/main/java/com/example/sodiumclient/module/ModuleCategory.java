package com.example.sodiumclient.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    VISUALS("Visuals"),
    HUD("HUD"),
    PERFORMANCE("Performance"),
    CHAT("Chat"),
    UTILITY("Utility"),
    SETTINGS("Settings");

    public final String label;

    ModuleCategory(String label) {
        this.label = label;
    }
}
