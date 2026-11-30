package com.example.gunworks;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

public final class GunAttachments {
    public enum Mag { STANDARD, EXTENDED, DRUM }

    private GunAttachments() {}

    private static int raw(ItemStack gun) {
        CustomModelData d = gun.get(DataComponents.CUSTOM_MODEL_DATA);
        return d == null ? 0 : Math.max(0, d.value());
    }

    public static boolean suppressed(ItemStack gun) { return raw(gun) % 6 >= 3; }

    public static Mag mag(ItemStack gun) { return Mag.values()[raw(gun) % 3]; }

    public static Optic optic(ItemStack gun) { return Optic.values()[Math.min(3, raw(gun) / 6)]; }

    public static void set(ItemStack gun, boolean suppressed, Mag mag, Optic optic) {
        gun.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(mag.ordinal() + (suppressed ? 3 : 0) + 6 * optic.ordinal()));
    }
}
