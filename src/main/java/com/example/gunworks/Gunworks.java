package com.example.gunworks;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Gunworks.MOD_ID)
public class Gunworks {
    public static final String MOD_ID = "gunworks";   // must match assets/gunworks and mods.toml

    public Gunworks() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Guns.init();                       // defines every gun (registers its items) before the registry is hooked up
        ModItems.ITEMS.register(bus);
        ModMenus.MENUS.register(bus);
        ModTabs.TABS.register(bus);
        Network.register();
    }
}
