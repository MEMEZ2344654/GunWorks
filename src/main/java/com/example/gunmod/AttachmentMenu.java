package com.example.gunmod;

import com.example.gunmod.GunAttachments.Mag;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Two attachment slots (suppressor, magazine) + the player's inventory.
 * The slots always mirror what is installed on the gun in the player's MAIN hand:
 * put an item in = installed, take it out = removed. The gun's model updates by itself.
 */
public class AttachmentMenu extends AbstractContainerMenu {
    // slot positions (relative to the screen's top-left) - AttachmentScreen draws boxes at the same spots
    public static final int SUPP_X = 8,   SUPP_Y = 30;
    public static final int MAG_X  = 206, MAG_Y  = 30;
    public static final int INV_X = 34, INV_Y = 122, HOTBAR_Y = 180;

    private final SimpleContainer attach = new SimpleContainer(2);
    private final Player player;

    public AttachmentMenu(int id, Inventory inv) {
        super(ModMenus.ATTACHMENT.get(), id);
        this.player = inv.player;

        ItemStack gun = player.getMainHandItem();
        if (GunAttachments.suppressed(gun)) attach.setItem(0, new ItemStack(ModItems.SUPPRESSOR.get()));
        switch (GunAttachments.mag(gun)) {
            case EXTENDED -> attach.setItem(1, new ItemStack(ModItems.EXTENDED_MAG.get()));
            case DRUM     -> attach.setItem(1, new ItemStack(ModItems.DRUM_MAG.get()));
            default -> { }
        }

        addSlot(new AttachSlot(attach, 0, SUPP_X, SUPP_Y, s -> s.is(ModItems.SUPPRESSOR.get())));
        addSlot(new AttachSlot(attach, 1, MAG_X, MAG_Y,
                s -> s.is(ModItems.EXTENDED_MAG.get()) || s.is(ModItems.DRUM_MAG.get())));

        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + r * 9 + 9, INV_X + c * 18, INV_Y + r * 18));
        for (int c = 0; c < 9; c++) {
            final int idx = c;
            addSlot(new Slot(inv, c, INV_X + c * 18, HOTBAR_Y) {
                @Override public boolean mayPickup(Player p) { return idx != inv.selected; }   // can't move the gun itself
            });
        }

        attach.addListener(this::attachmentsChanged);   // added last so filling the slots above doesn't trigger it
    }

    private void attachmentsChanged(Container c) {
        if (player.level().isClientSide) return;          // the server is the one that edits the gun
        ItemStack gun = player.getMainHandItem();
        if (!gun.is(ModItems.MAC10.get())) return;
        boolean sup = !attach.getItem(0).isEmpty();
        ItemStack m = attach.getItem(1);
        Mag mag = m.is(ModItems.EXTENDED_MAG.get()) ? Mag.EXTENDED
                : m.is(ModItems.DRUM_MAG.get())     ? Mag.DRUM : Mag.STANDARD;
        GunAttachments.set(gun, sup, mag);
    }

    @Override
    public boolean stillValid(Player p) {
        return p.getMainHandItem().is(ModItems.MAC10.get());   // closes if you swap away from the gun
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;   // attachment -> inventory
        } else {
            if (!moveItemStackTo(stack, 0, 2, false)) return ItemStack.EMPTY;             // inventory -> attachment
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    /** A slot that only takes certain items, one at a time. */
    private static class AttachSlot extends Slot {
        private final Predicate<ItemStack> filter;
        AttachSlot(Container c, int i, int x, int y, Predicate<ItemStack> filter) {
            super(c, i, x, y);
            this.filter = filter;
        }
        @Override public boolean mayPlace(ItemStack s) { return filter.test(s); }
        @Override public int getMaxStackSize() { return 1; }
    }
}
