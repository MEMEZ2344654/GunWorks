package com.example.gunworks;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record GunActionPacket(int action) {
    public static final int FIRE = 0, RELOAD = 1, ATTACHMENTS = 2, AIM_ON = 3, AIM_OFF = 4, CYCLE_MODE = 5;

    public static void encode(GunActionPacket p, FriendlyByteBuf buf) { buf.writeByte(p.action); }
    public static GunActionPacket decode(FriendlyByteBuf buf) { return new GunActionPacket(buf.readByte()); }

    public static void handle(GunActionPacket p, CustomPayloadEvent.Context ctx) {
        ServerPlayer sp = ctx.getSender();
        if (sp == null) return;
        if (p.action == AIM_ON || p.action == AIM_OFF) {
            GunLogic.setAiming(sp, p.action == AIM_ON);
            return;
        }
        if (!(sp.getMainHandItem().getItem() instanceof GunItem)) return;
        switch (p.action) {
            case FIRE -> GunLogic.fire(sp);
            case RELOAD -> GunLogic.startReload(sp);
            case CYCLE_MODE -> GunLogic.cycleMode(sp);
            case ATTACHMENTS -> sp.openMenu(new SimpleMenuProvider(
                    (id, inv, player) -> new AttachmentMenu(id, inv),
                    Component.translatable("gui.gunworks.attachments")));
            default -> { }
        }
    }
}
