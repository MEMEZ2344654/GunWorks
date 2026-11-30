package com.example.gunworks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Gunworks.MOD_ID);

    public static final RegistryObject<CreativeModeTab> GUNS = TABS.register("guns", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gunworks"))
                    .icon(() -> Guns.MAC10.gun.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        for (GunDef def : Guns.ALL) {
                            output.accept(def.gun.get().getDefaultInstance());
                            output.accept(def.suppressor.get());
                            output.accept(def.extMag.get());
                            output.accept(def.drumMag.get());
                        }
                        output.accept(ModItems.RED_DOT_SIGHT.get());
                        output.accept(ModItems.SCOPE_4X.get());
                        output.accept(ModItems.SCOPE_8X.get());
                        output.accept(ModItems.AMMO_9MM.get());
                        output.accept(ModItems.AMMO_556.get());
                    })
                    .build());
}
