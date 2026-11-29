package com.example.gunmod;

import com.example.gunmod.GunAttachments.Mag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Gun in MAIN hand + attachment in OFF hand, right-click = install.
 * Sneak + right-click with an empty off hand = remove everything (items come back).
 * The suppressor is independent of the mag; a new mag replaces the old one.
 */
public class Mac10Item extends Item {
    public Mac10Item(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(gun);

        ItemStack off = player.getOffhandItem();
        boolean sup = GunAttachments.suppressed(gun);
        Mag mag = GunAttachments.mag(gun);
        boolean server = !level.isClientSide;
        boolean acted = true;

        if (off.is(ModItems.SUPPRESSOR.get()) && !sup) {
            if (server) { GunAttachments.set(gun, true, mag); off.shrink(1); }
        } else if (off.is(ModItems.EXTENDED_MAG.get()) && mag != Mag.EXTENDED) {
            if (server) { giveBack(player, mag); GunAttachments.set(gun, sup, Mag.EXTENDED); off.shrink(1); }
        } else if (off.is(ModItems.DRUM_MAG.get()) && mag != Mag.DRUM) {
            if (server) { giveBack(player, mag); GunAttachments.set(gun, sup, Mag.DRUM); off.shrink(1); }
        } else if (off.isEmpty() && player.isShiftKeyDown() && (sup || mag != Mag.STANDARD)) {
            if (server) {
                if (sup) player.addItem(new ItemStack(ModItems.SUPPRESSOR.get()));
                giveBack(player, mag);
                GunAttachments.set(gun, false, Mag.STANDARD);
            }
        } else {
            acted = false;   // nothing to install -> your shooting code can go here later
        }
        return acted ? InteractionResultHolder.sidedSuccess(gun, level.isClientSide())
                     : InteractionResultHolder.pass(gun);
    }

    private static void giveBack(Player p, Mag m) {
        if (m == Mag.EXTENDED) p.addItem(new ItemStack(ModItems.EXTENDED_MAG.get()));
        if (m == Mag.DRUM)     p.addItem(new ItemStack(ModItems.DRUM_MAG.get()));
    }
}
