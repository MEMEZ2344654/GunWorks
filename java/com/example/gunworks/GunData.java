package com.example.gunworks;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class GunData {
    private GunData() {}

    private static CompoundTag tag(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static int getAmmo(ItemStack s) { return tag(s).getInt("ammo"); }
    public static void setAmmo(ItemStack s, int a) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt("ammo", Math.max(0, a)));
    }

    public static int getMode(ItemStack s) { return tag(s).getInt("mode"); }
    public static void setMode(ItemStack s, int m) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt("mode", Math.max(0, m)));
    }

    public static long reloadEnd(ItemStack s) { return tag(s).getLong("reloadEnd"); }
    public static int reloadLen(ItemStack s)  { return tag(s).getInt("reloadLen"); }
    public static boolean isReloading(ItemStack s) { return reloadEnd(s) > 0; }

    public static void startReload(ItemStack s, long endTick, int len) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putLong("reloadEnd", endTick); t.putInt("reloadLen", len); });
    }
    public static void clearReload(ItemStack s) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.remove("reloadEnd"); t.remove("reloadLen"); });
    }
}
