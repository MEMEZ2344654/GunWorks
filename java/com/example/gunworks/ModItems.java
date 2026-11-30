package com.example.gunworks;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Gunworks.MOD_ID);

    public static final RegistryObject<Item> AMMO_9MM = ITEMS.register("ammo_9mm", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RED_DOT_SIGHT = ITEMS.register("red_dot_sight", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> SCOPE_4X = ITEMS.register("scope_4x", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> SCOPE_8X = ITEMS.register("scope_8x", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> AMMO_556 = ITEMS.register("ammo_556", () -> new Item(new Item.Properties()));
}
