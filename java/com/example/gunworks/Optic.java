package com.example.gunworks;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum Optic {
    NONE("Iron sights", 0f, false),
    RED_DOT("Red dot sight", 0f, false),
    SCOPE_4X("4x scope", 3.5f, true),
    SCOPE_8X("8x scope", 7f, true);

    public final String label;
    public final float zoom;
    public final boolean overlay;

    Optic(String label, float zoom, boolean overlay) {
        this.label = label;
        this.zoom = zoom;
        this.overlay = overlay;
    }

    public Item item() {
        return switch (this) {
            case RED_DOT -> ModItems.RED_DOT_SIGHT.get();
            case SCOPE_4X -> ModItems.SCOPE_4X.get();
            case SCOPE_8X -> ModItems.SCOPE_8X.get();
            default -> null;
        };
    }

    public static Optic of(ItemStack stack) {
        for (Optic o : values()) if (o != NONE && stack.is(o.item())) return o;
        return NONE;
    }
}
