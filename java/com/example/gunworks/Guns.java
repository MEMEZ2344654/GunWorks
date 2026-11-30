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
            new int[] {40, 50, 70})
            .aim(-0.5274f, 0.1990f, 0.5926f, -10f, 0.50f, 1.15f, 0.5f)
            .optic(Optic.RED_DOT, -0.5592f, 0.1821f, 0.4123f)
            .optic(Optic.SCOPE_4X, -0.5893f, 0.1659f, 0.2411f)
            .optic(Optic.SCOPE_8X, -0.5970f, 0.1561f, 0.1979f);

    public static final GunDef AR15 = new GunDef(
            "ar15", ModItems.AMMO_556,
            4.0f,
            3,
            false,
            0.01f,
            128.0,
            new int[] {30, 40, 60},
            new int[] {50, 60, 85})
            .aim(-0.5689f, 0.2183f, 0.5573f, -10f, 0.30f, 1.30f, 0.3f)
            .modes(FireMode.AUTO, FireMode.SEMI)
            .optic(Optic.RED_DOT, -0.5611f, 0.2169f, 0.6011f)
            .optic(Optic.SCOPE_4X, -0.5745f, 0.2034f, 0.5254f)
            .optic(Optic.SCOPE_8X, -0.5796f, 0.1953f, 0.4961f);

    public static final GunDef M16 = new GunDef(
            "m16", ModItems.AMMO_556,
            4.5f,
            2,
            true,
            0.008f,
            160.0,
            new int[] {30, 40, 60},
            new int[] {50, 60, 85})
            .aim(-0.5703f, 0.1980f, 0.5493f, -10f, 0.30f, 1.25f, 0.25f)
            .modes(FireMode.AUTO, FireMode.BURST, FireMode.SEMI)
            .optic(Optic.RED_DOT, -0.5607f, 0.1710f, 0.6038f)
            .optic(Optic.SCOPE_4X, -0.5764f, 0.1575f, 0.5147f)
            .optic(Optic.SCOPE_8X, -0.5815f, 0.1494f, 0.4855f);

    public static final List<GunDef> ALL = List.of(MAC10, AR15, M16);

    public static void init() {}
}
