package com.example.gunworks;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Gunworks.MOD_ID);

    public static final RegistryObject<MenuType<AttachmentMenu>> ATTACHMENT =
            MENUS.register("attachment", () -> IForgeMenuType.create((id, inv, data) -> new AttachmentMenu(id, inv)));
}
