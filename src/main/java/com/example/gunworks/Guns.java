package com.example.gunworks;

import java.util.List;

public final class Guns {
    private Guns() {}

    public static final GunDef MAC10 = new GunDef(
            "mac10", ModItems.AMMO_9MM,
            2.5f,
            2,
            true,
            0.025f,
            64.0,
            new int[] {30, 50, 90},
            new int[] {40, 50, 70});

    public static final GunDef AR15 = new GunDef(
            "ar15", ModItems.AMMO_556,
            4.0f,
            3,
            false,
            0.01f,
            128.0,
            new int[] {30, 40, 60},
            new int[] {50, 60, 85});

    public static final List<GunDef> ALL = List.of(MAC10, AR15);

    public static void init() {}
}
