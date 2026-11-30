package com.example.gunworks.client;

import com.example.gunworks.FireMode;
import com.example.gunworks.GunActionPacket;
import com.example.gunworks.GunAttachments;
import com.example.gunworks.GunAttachments.Mag;
import com.example.gunworks.GunDef;
import com.example.gunworks.GunData;
import com.example.gunworks.GunItem;
import com.example.gunworks.Gunworks;
import com.example.gunworks.Network;
import com.example.gunworks.Optic;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    private static float recoil, prevRecoil;
    private static int lastAmmo = -1;
    private static boolean wasDown;
    private static int attackClicks, burstLeft;
    private static float aimProgress, prevAimProgress, lastZoom = 1f;
    private static boolean aiming, aimSent;
    private static Optic aimOptic = Optic.NONE;
    private static Double savedSens;

    private static final float AIM_STEP = 0.2f;
    private static final float AIM_MOVE_SCALE = 0.6f;

    private static float ease(float t) { return t * t * (3f - 2f * t); }

    public static float aim(float partialTick) { return ease(Mth.lerp(partialTick, prevAimProgress, aimProgress)); }

    public static boolean isAiming() { return aiming || aimProgress > 0f; }

    public static float overlayAlpha(float partialTick) {
        if (!aimOptic.overlay) return 0f;
        return Mth.clamp((aim(partialTick) - 0.75f) / 0.25f, 0f, 1f);
    }

    public static boolean weaponHidden(float partialTick) { return overlayAlpha(partialTick) > 0.5f; }

    private static void updateSensitivity(Minecraft mc, boolean scoped) {
        OptionInstance<Double> opt = mc.options.sensitivity();
        if (scoped && savedSens == null) {
            savedSens = opt.get();
            opt.set(Math.max(0.0, savedSens / Math.sqrt(lastZoom)));
        } else if (!scoped && savedSens != null) {
            opt.set(savedSens);
            savedSens = null;
        }
    }

    public static float recoil(float partialTick) { return Mth.lerp(partialTick, prevRecoil, recoil); }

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
        prevAimProgress = aimProgress;
        int clicks = attackClicks;
        attackClicks = 0;

        if (player == null) {
            updateSensitivity(mc, false);
            burstLeft = 0;
            lastAmmo = -1;
            wasDown = false;
            aiming = false;
            aimSent = false;
            aimProgress = 0f;
            prevAimProgress = 0f;
            return;
        }

        ItemStack gun = player.getMainHandItem();
        boolean holding = gun.getItem() instanceof GunItem;
        boolean wantAim = holding
                && mc.screen == null
                && mc.mouseHandler.isMouseGrabbed()
                && mc.options.keyUse.isDown()
                && !GunData.isReloading(gun)
                && !player.isSpectator()
                && player.isAlive();
        if (holding) {
            GunDef gd = ((GunItem) gun.getItem()).def();
            aimOptic = GunAttachments.optic(gun);
            lastZoom = aimOptic.zoom > 0f ? aimOptic.zoom : gd.aimZoom;
        }
        aiming = wantAim;
        aimProgress = Mth.clamp(aimProgress + (wantAim ? AIM_STEP : -AIM_STEP), 0f, 1f);
        updateSensitivity(mc, holding && aimOptic.overlay && aimProgress > 0.5f);
        if (wantAim != aimSent) {
            Network.sendToServer(wantAim ? GunActionPacket.AIM_ON : GunActionPacket.AIM_OFF);
            aimSent = wantAim;
        }

        if (!(gun.getItem() instanceof GunItem gi)) { lastAmmo = -1; wasDown = false; burstLeft = 0; return; }

        int ammo = GunData.getAmmo(gun);
        if (lastAmmo >= 0 && ammo < lastAmmo) recoil = 1f;
        lastAmmo = ammo;

        if (mc.screen != null) { wasDown = false; return; }

        while (ClientSetup.RELOAD.consumeClick()) Network.sendToServer(GunActionPacket.RELOAD);
        while (ClientSetup.ATTACHMENTS.consumeClick()) Network.sendToServer(GunActionPacket.ATTACHMENTS);
        while (ClientSetup.FIRE_MODE.consumeClick()) Network.sendToServer(GunActionPacket.CYCLE_MODE);

        FireMode mode = gi.def().mode(gun);
        boolean down = mc.options.keyAttack.isDown() && mc.mouseHandler.isMouseGrabbed();
        boolean pressed = clicks > 0 || (down && !wasDown);
        wasDown = down;

        boolean want;
        switch (mode) {
            case AUTO -> { burstLeft = 0; want = down; }
            case BURST -> {
                if (pressed && burstLeft == 0) burstLeft = gi.def().burstSize;
                want = burstLeft > 0;
            }
            default -> { burstLeft = 0; want = pressed; }
        }
        if (burstLeft > 0 && (ammo <= 0 || GunData.isReloading(gun))) {
            burstLeft = 0;
            want = false;
        }
        if (want && !player.getCooldowns().isOnCooldown(gun.getItem())) {
            Network.sendToServer(GunActionPacket.FIRE);
            if (burstLeft > 0) burstLeft--;
        }
    }

    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        if (event.getPlayer() != Minecraft.getInstance().player || aimProgress <= 0f) return;
        event.setNewFovModifier(event.getNewFovModifier() * Mth.lerp(ease(aimProgress), 1f, 1f / lastZoom));
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        updateSensitivity(Minecraft.getInstance(), false);
    }

    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (!aiming || event.getEntity() != Minecraft.getInstance().player) return;
        event.getInput().leftImpulse *= AIM_MOVE_SCALE;
        event.getInput().forwardImpulse *= AIM_MOVE_SCALE;
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof GunItem
                && (event.isAttack() || event.isUseItem())) {
            if (event.isAttack()) attackClicks = Math.min(attackClicks + 1, 4);
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    public static void renderHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) return;
        ItemStack gun = mc.player.getMainHandItem();
        if (!(gun.getItem() instanceof GunItem gi)) return;

        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();

        float pt = delta.getGameTimeDeltaPartialTick(false);
        float ov = overlayAlpha(pt);
        float aimA = aim(pt);
        if (ov > 0f) ScopeOverlay.draw(g, aimOptic, ov);
        else if (!aimOptic.overlay && aimA > 0.05f) Reticle.draw(g, w / 2, h / 2, aimA);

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

        String info = gi.def().mode(gun).label + "  \u2022  " + (mag == Mag.EXTENDED ? "EXT MAG" : mag == Mag.DRUM ? "DRUM MAG" : "STD MAG")
                + (GunAttachments.suppressed(gun) ? "  \u2022  SUPPRESSED" : "")
                + (GunAttachments.optic(gun) != Optic.NONE ? "  \u2022  " + GunAttachments.optic(gun).label.toUpperCase() : "");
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
