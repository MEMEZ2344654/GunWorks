package com.example.gunmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Sneak + right-click opens the attachment screen.
 * Plain right-click is left free for shooting (not added yet).
 */
public class Mac10Item extends Item {
    public Mac10Item(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer sp) {
                sp.openMenu(new SimpleMenuProvider(
                        (id, inv, p) -> new AttachmentMenu(id, inv),
                        Component.translatable("gui.gunmod.attachments")));
            }
            return InteractionResultHolder.sidedSuccess(gun, level.isClientSide());
        }
        return InteractionResultHolder.pass(gun);
    }
}
