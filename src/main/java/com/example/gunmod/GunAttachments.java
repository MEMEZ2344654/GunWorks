package com.example.gunmod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

/**
 * 1.21.1 stores custom_model_data as ONE int, and models/item/mac10.json picks a model from it:
 *   value = mag + (suppressor ? 3 : 0)       mag: 0 = standard, 1 = extended, 2 = drum
 * One number can only hold one mag, so "only one mag at a time" is automatic.
 */
public final class GunAttachments {
    public enum Mag { STANDARD, EXTENDED, DRUM }

    private GunAttachments() {}

    private static int raw(ItemStack gun) {
        CustomModelData d = gun.get(DataComponents.CUSTOM_MODEL_DATA);
        return d == null ? 0 : d.value();
    }
    public static boolean suppressed(ItemStack gun) { return raw(gun) >= 3; }
    public static Mag mag(ItemStack gun) {
        int m = raw(gun) % 3;
        return Mag.values()[Math.max(0, Math.min(2, m))];
    }
    public static void set(ItemStack gun, boolean suppressed, Mag mag) {
        gun.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(mag.ordinal() + (suppressed ? 3 : 0)));
    }
}
