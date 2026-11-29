package com.example.gunmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** The mod's own creative tab. */
public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GunMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> GUNS = TABS.register("guns", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gunmod"))
                    .icon(() -> new ItemStack(ModItems.MAC10.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.MAC10.get());
                        output.accept(ModItems.SUPPRESSOR.get());
                        output.accept(ModItems.EXTENDED_MAG.get());
                        output.accept(ModItems.DRUM_MAG.get());
                    })
                    .build());
}
