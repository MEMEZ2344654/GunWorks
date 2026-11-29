package com.example.gunmod;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GunMod.MOD_ID);

    public static final RegistryObject<Item> MAC10        = ITEMS.register("mac10",              () -> new Mac10Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SUPPRESSOR   = ITEMS.register("mac10_suppressor",   () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> EXTENDED_MAG = ITEMS.register("mac10_extended_mag", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DRUM_MAG     = ITEMS.register("mac10_drum_mag",     () -> new Item(new Item.Properties()));
}
