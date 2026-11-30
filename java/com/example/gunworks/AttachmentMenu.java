package com.example.gunworks;

import com.example.gunworks.GunAttachments.Mag;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AttachmentMenu extends AbstractContainerMenu {
    public static final int SUPP_X = 8,   SUPP_Y = 30;
    public static final int OPTIC_X = 8,  OPTIC_Y = 72;
    public static final int MAG_X  = 206, MAG_Y  = 30;
    public static final int INV_X = 34, INV_Y = 122, HOTBAR_Y = 180;
    private static final int ATTACH_SLOTS = 3;

    private final SimpleContainer attach = new SimpleContainer(ATTACH_SLOTS);
    private final Player player;
    private final GunDef def;

    public AttachmentMenu(int id, Inventory inv) {
        super(ModMenus.ATTACHMENT.get(), id);
        this.player = inv.player;

        ItemStack gun = player.getMainHandItem();
        this.def = gun.getItem() instanceof GunItem gi ? gi.def() : Guns.MAC10;

        if (GunAttachments.suppressed(gun)) attach.setItem(0, new ItemStack(def.suppressor.get()));
        switch (GunAttachments.mag(gun)) {
            case EXTENDED -> attach.setItem(1, new ItemStack(def.extMag.get()));
            case DRUM     -> attach.setItem(1, new ItemStack(def.drumMag.get()));
            default -> { }
        }
        Optic optic = GunAttachments.optic(gun);
        if (optic != Optic.NONE) attach.setItem(2, new ItemStack(optic.item()));

        addSlot(new AttachSlot(attach, 0, SUPP_X, SUPP_Y, s -> s.is(def.suppressor.get())));
        addSlot(new AttachSlot(attach, 1, MAG_X, MAG_Y, s -> s.is(def.extMag.get()) || s.is(def.drumMag.get())));
        addSlot(new AttachSlot(attach, 2, OPTIC_X, OPTIC_Y, s -> Optic.of(s) != Optic.NONE));

        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + r * 9 + 9, INV_X + c * 18, INV_Y + r * 18));
        for (int c = 0; c < 9; c++) {
            final int idx = c;
            addSlot(new Slot(inv, c, INV_X + c * 18, HOTBAR_Y) {
                @Override public boolean mayPickup(Player p) { return idx != inv.selected; }
            });
        }

        attach.addListener(this::attachmentsChanged);
    }

    private void attachmentsChanged(Container c) {
        if (player.level().isClientSide) return;
        ItemStack gun = player.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem)) return;
        boolean sup = !attach.getItem(0).isEmpty();
        ItemStack m = attach.getItem(1);
        Mag mag = m.is(def.extMag.get()) ? Mag.EXTENDED
                : m.is(def.drumMag.get())  ? Mag.DRUM : Mag.STANDARD;
        Optic optic = Optic.of(attach.getItem(2));
        if (mag != GunAttachments.mag(gun)) GunData.clearReload(gun);
        GunAttachments.set(gun, sup, mag, optic);
        GunData.setAmmo(gun, Math.min(GunData.getAmmo(gun), def.magSize(mag)));
    }

    @Override
    public boolean stillValid(Player p) {
        return p.getMainHandItem().getItem() instanceof GunItem;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < ATTACH_SLOTS) {
            if (!moveItemStackTo(stack, ATTACH_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, ATTACH_SLOTS, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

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
