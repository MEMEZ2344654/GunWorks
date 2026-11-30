package com.example.gunworks;

import com.example.gunworks.GunAttachments.Mag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

public final class GunDef {
    public final String id;
    public final float damage;
    public final int fireInterval;
    public final boolean automatic;
    public final float spread;
    public final double range;
    private final int[] magSize;
    private final int[] reloadTicks;

    public FireMode[] fireModes;
    public int burstSize = 3;

    public float aimX, aimY, aimZ, aimYaw = -10f, aimDist = 0.3f, aimZoom = 1.2f, aimSpread = 0.4f;

    public final float[][] opticAim = new float[4][];

    public final RegistryObject<Item> ammo, gun, suppressor, extMag, drumMag;

    public GunDef(String id, RegistryObject<Item> ammo, float damage, int fireInterval, boolean automatic,
                  float spread, double range, int[] magSize, int[] reloadTicks) {
        this.id = id;
        this.ammo = ammo;
        this.damage = damage;
        this.fireInterval = fireInterval;
        this.automatic = automatic;
        this.spread = spread;
        this.range = range;
        this.magSize = magSize;
        this.reloadTicks = reloadTicks;
        this.fireModes = automatic ? new FireMode[] {FireMode.AUTO} : new FireMode[] {FireMode.SEMI};
        this.gun        = ModItems.ITEMS.register(id, () -> new GunItem(this, new Item.Properties().stacksTo(1)));
        this.suppressor = ModItems.ITEMS.register(id + "_suppressor",   () -> new Item(new Item.Properties().stacksTo(16)));
        this.extMag     = ModItems.ITEMS.register(id + "_extended_mag", () -> new Item(new Item.Properties().stacksTo(16)));
        this.drumMag    = ModItems.ITEMS.register(id + "_drum_mag",     () -> new Item(new Item.Properties().stacksTo(16)));
    }

    public GunDef aim(float x, float y, float z, float yaw, float dist, float zoom, float spreadMul) {
        this.aimX = x;
        this.aimY = y;
        this.aimZ = z;
        this.aimYaw = yaw;
        this.aimDist = dist;
        this.aimZoom = zoom;
        this.aimSpread = spreadMul;
        return this;
    }

    public GunDef optic(Optic o, float x, float y, float z) {
        opticAim[o.ordinal()] = new float[] {x, y, z};
        return this;
    }

    public float aimX(Optic o) { float[] v = opticAim[o.ordinal()]; return v == null ? aimX : v[0]; }
    public float aimY(Optic o) { float[] v = opticAim[o.ordinal()]; return v == null ? aimY : v[1]; }
    public float aimZ(Optic o) { float[] v = opticAim[o.ordinal()]; return v == null ? aimZ : v[2]; }

    public GunDef modes(FireMode... modes) {
        this.fireModes = modes;
        return this;
    }

    public FireMode mode(ItemStack stack) {
        return fireModes[Math.floorMod(GunData.getMode(stack), fireModes.length)];
    }

    public int magSize(Mag m)     { return magSize[m.ordinal()]; }
    public int reloadTicks(Mag m) { return reloadTicks[m.ordinal()]; }
}
