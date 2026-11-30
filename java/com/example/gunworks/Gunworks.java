package com.example.gunworks;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Gunworks.MOD_ID)
public class Gunworks {
    public static final String MOD_ID = "gunworks";

    public Gunworks(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        Guns.init();
        ModItems.ITEMS.register(bus);
        ModMenus.MENUS.register(bus);
        ModTabs.TABS.register(bus);
        Network.register();
    }
}
