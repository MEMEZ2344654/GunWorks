package com.example.gunworks;

public enum FireMode {
    SEMI("SEMI"),
    BURST("BURST"),
    AUTO("AUTO");

    public final String label;

    FireMode(String label) { this.label = label; }
}
