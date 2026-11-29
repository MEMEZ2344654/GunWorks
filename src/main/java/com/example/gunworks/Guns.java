package com.example.gunworks;

import java.util.List;

/** The list of guns. Add new ones here. */
public final class Guns {
    private Guns() {}

    public static final GunDef MAC10 = new GunDef(
            "mac10", ModItems.AMMO_9MM,
            2.5f,                 // damage per bullet
            2,                    // ticks between shots (10 shots/sec)
            true,                 // full auto
            0.025f,               // spread
            64.0,                 // range in blocks
            new int[] {30, 50, 90},   // mag size: standard / extended / drum
            new int[] {40, 50, 70});  // reload ticks: standard / extended / drum

    public static final List<GunDef> ALL = List.of(MAC10);

    public static void init() { /* touching this class defines the guns */ }
}
