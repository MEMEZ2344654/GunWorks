package com.example.gunworks;

import com.example.gunworks.GunAttachments.Mag;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

/**
 * Everything that makes one gun different from another. To add a gun: make a GunDef in Guns.java,
 * add its models (see README) and it gets ammo, reloading, shooting and the attachment screen for free.
 *
 * Item ids are derived from the id:  <id>, <id>_suppressor, <id>_extended_mag, <id>_drum_mag
 */
public final class GunDef {
    public final String id;
    public final float damage;          // per bullet (2 = 1 heart)
    public final int fireInterval;      // ticks between shots (20 ticks = 1 second)
    public final boolean automatic;     // true = hold to fire, false = one shot per click
    public final float spread;          // 0 = laser, 0.03 = fairly loose
    public final double range;          // blocks
    private final int[] magSize;        // indexed by Mag: standard, extended, drum
    private final int[] reloadTicks;    // indexed by Mag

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
        this.gun        = ModItems.ITEMS.register(id, () -> new GunItem(this, new Item.Properties().stacksTo(1)));
        this.suppressor = ModItems.ITEMS.register(id + "_suppressor",   () -> new Item(new Item.Properties().stacksTo(16)));
        this.extMag     = ModItems.ITEMS.register(id + "_extended_mag", () -> new Item(new Item.Properties().stacksTo(16)));
        this.drumMag    = ModItems.ITEMS.register(id + "_drum_mag",     () -> new Item(new Item.Properties().stacksTo(16)));
    }

    public int magSize(Mag m)     { return magSize[m.ordinal()]; }
    public int reloadTicks(Mag m) { return reloadTicks[m.ordinal()]; }
}
