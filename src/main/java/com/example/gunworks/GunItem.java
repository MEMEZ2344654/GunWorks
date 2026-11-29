package com.example.gunworks;

import com.example.gunworks.GunAttachments.Mag;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class GunItem extends Item {
    private final GunDef def;

    public GunItem(GunDef def, Properties props) {
        super(props);
        this.def = def;
    }

    public GunDef def() { return def; }

    /** New guns from the creative tab come with a full standard mag. */
    @Override
    public ItemStack getDefaultInstance() {
        ItemStack s = super.getDefaultInstance();
        GunData.setAmmo(s, def.magSize(Mag.STANDARD));
        return s;
    }

    /** Left click is for shooting, never for breaking blocks. */
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) { return false; }

    /** Firing changes the stack's data every shot - don't replay the "pull the item out" animation for that. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    /** Runs every tick on the server for guns in an inventory: finishes reloads. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer sp)) return;
        long end = GunData.reloadEnd(stack);
        if (end <= 0) return;
        if (!selected || sp.getMainHandItem() != stack) {      // put the gun away mid-reload = cancelled
            GunData.clearReload(stack);
            return;
        }
        if (level.getGameTime() >= end) GunLogic.finishReload(sp, stack, def);
    }

    // ammo bar under the item in inventories
    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) {
        int cap = def.magSize(GunAttachments.mag(stack));
        return Math.round(13f * Math.min(GunData.getAmmo(stack), cap) / Math.max(1, cap));
    }
    @Override public int getBarColor(ItemStack stack) { return 0xE6C84A; }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        Mag mag = GunAttachments.mag(stack);
        tooltip.add(Component.literal("Ammo: " + GunData.getAmmo(stack) + " / " + def.magSize(mag)));
        tooltip.add(Component.literal("Magazine: " + switch (mag) {
            case STANDARD -> "Standard";
            case EXTENDED -> "Extended";
            case DRUM -> "Drum";
        }));
        if (GunAttachments.suppressed(stack)) tooltip.add(Component.literal("Suppressed"));
        super.appendHoverText(stack, ctx, tooltip, flag);
    }
}
