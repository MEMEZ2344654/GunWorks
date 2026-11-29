package com.example.gunworks.client;

import com.example.gunworks.GunActionPacket;
import com.example.gunworks.GunAttachments;
import com.example.gunworks.GunAttachments.Mag;
import com.example.gunworks.GunData;
import com.example.gunworks.GunItem;
import com.example.gunworks.Gunworks;
import com.example.gunworks.Network;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-side gun controls (fire / reload / attachments keys), recoil tracking and the ammo HUD. */
@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    private static float recoil, prevRecoil;
    private static int lastAmmo = -1;
    private static boolean wasDown;

    /** 0..1, how much the gun is kicked back right now (for the hand animation). */
    public static float recoil(float partialTick) { return Mth.lerp(partialTick, prevRecoil, recoil); }

    /** -1 when not reloading, otherwise 0..1 progress. */
    public static float reloadProgress(ItemStack gun, long gameTime, float partialTick) {
        long end = GunData.reloadEnd(gun);
        int len = GunData.reloadLen(gun);
        if (end <= 0 || len <= 0) return -1f;
        return Mth.clamp(1f - ((end - gameTime) - partialTick) / len, 0f, 1f);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        prevRecoil = recoil;
        recoil *= 0.55f;

        if (player == null) { lastAmmo = -1; wasDown = false; return; }
        ItemStack gun = player.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem gi)) { lastAmmo = -1; wasDown = false; return; }

        // a drop in ammo means the server fired a shot -> kick the gun
        int ammo = GunData.getAmmo(gun);
        if (lastAmmo >= 0 && ammo < lastAmmo) recoil = 1f;
        lastAmmo = ammo;

        if (mc.screen != null) { wasDown = false; return; }

        while (ClientSetup.RELOAD.consumeClick()) Network.sendToServer(GunActionPacket.RELOAD);
        while (ClientSetup.ATTACHMENTS.consumeClick()) Network.sendToServer(GunActionPacket.ATTACHMENTS);

        boolean down = mc.options.keyAttack.isDown() && mc.mouseHandler.isMouseGrabbed();
        boolean want = gi.def().automatic ? down : (down && !wasDown);
        wasDown = down;
        if (want && !player.getCooldowns().isOnCooldown(gun.getItem())) Network.sendToServer(GunActionPacket.FIRE);
    }

    /** Left click shoots with a gun - it must not also punch or swing. */
    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof GunItem && event.isAttack()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) return;
        ItemStack gun = mc.player.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem gi)) return;

        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();

        Mag mag = GunAttachments.mag(gun);
        int cap = gi.def().magSize(mag);
        int ammo = GunData.getAmmo(gun);
        boolean reloading = GunData.isReloading(gun);

        String a = String.valueOf(ammo);
        String c = " / " + cap;
        int baseX = w - 14, baseY = h - 46;

        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(baseX - font.width(c) - font.width(a) * 2, baseY, 0);
        pose.scale(2f, 2f, 1f);
        g.drawString(font, a, 0, 0, ammo == 0 ? 0xFF5555 : 0xFFFFFF, true);
        pose.popPose();
        g.drawString(font, c, baseX - font.width(c), baseY + 8, 0xAAAAAA, true);

        String info = (mag == Mag.EXTENDED ? "EXT MAG" : mag == Mag.DRUM ? "DRUM MAG" : "STD MAG")
                + (GunAttachments.suppressed(gun) ? "  \u2022  SUPPRESSED" : "");
        g.drawString(font, info, baseX - font.width(info), baseY - 11, 0xE6C84A, true);

        if (reloading) {
            float p = reloadProgress(gun, mc.level.getGameTime(), 0f);
            int bw = 70, bx = baseX - bw, by = baseY + 20;
            g.fill(bx - 1, by - 1, bx + bw + 1, by + 5, 0xFF000000);
            g.fill(bx, by, bx + Math.round(bw * Math.max(0f, p)), by + 4, 0xFFE6C84A);
            g.drawString(font, "RELOADING", baseX - font.width("RELOADING"), by + 7, 0xFFFFFF, true);
        } else if (ammo == 0) {
            String t = "Press " + ClientSetup.RELOAD.getTranslatedKeyMessage().getString() + " to reload";
            g.drawString(font, t, baseX - font.width(t), baseY + 22, 0xFF5555, true);
        }
    }
}
