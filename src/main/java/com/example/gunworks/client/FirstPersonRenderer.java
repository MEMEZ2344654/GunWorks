package com.example.gunworks.client;

import com.example.gunworks.GunItem;
import com.example.gunworks.Gunworks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Draws the gun in first person together with your real arms (your skin), with recoil and a reload animation.
 * Positions are tweakable live with /gunhand (see HandTuning).
 */
@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID, value = Dist.CLIENT)
public final class FirstPersonRenderer {
    private FirstPersonRenderer() {}

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof GunItem)) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;

        event.setCanceled(true);     // we draw the hand + item ourselves

        PoseStack pose = event.getPoseStack();
        MultiBufferSource buf = event.getMultiBufferSource();
        int light = event.getPackedLight();
        float pt = event.getPartialTick();
        float equip = event.getEquipProgress();
        float kick = ClientEvents.recoil(pt);
        float rel = ClientEvents.reloadProgress(stack, mc.level.getGameTime(), pt);
        float rs = rel >= 0 ? (float) Math.sin(rel * Math.PI) : 0f;      // 0 -> 1 -> 0 over the reload

        pose.pushPose();

        // whole weapon (gun + both hands) moves together: lowering on equip, kick on shot, tilt on reload
        pose.translate(0f, -0.6f * equip - 0.30f * rs, 0.06f * kick + 0.10f * rs);
        pose.translate(0.45f, -0.5f, -0.7f);
        pose.mulPose(Axis.XP.rotationDegrees(-3.5f * kick + 22f * rs));
        pose.mulPose(Axis.ZP.rotationDegrees(-8f * rs));
        pose.translate(-0.45f, 0.5f, 0.7f);

        // ---- the gun
        pose.pushPose();
        pose.translate(0.56f + HandTuning.get("gunx"), -0.52f + HandTuning.get("guny"), -0.72f + HandTuning.get("gunz"));
        pose.mulPose(Axis.YP.rotationDegrees(HandTuning.get("gunyaw")));
        pose.mulPose(Axis.XP.rotationDegrees(HandTuning.get("gunpitch")));
        float s = HandTuning.get("gunscale");
        pose.scale(s, s, s);
        ItemDisplayContext ctx = ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        mc.getItemRenderer().renderStatic(player, stack, ctx, false, pose, buf, mc.level, light,
                OverlayTexture.NO_OVERLAY, player.getId() + ctx.ordinal());
        pose.popPose();

        // ---- hands
        renderArm(pose, buf, light, player, 1f, HandTuning.get("rx"), HandTuning.get("ry"), HandTuning.get("rz"));
        if (HandTuning.get("left") > 0.5f)
            renderArm(pose, buf, light, player, -1f, HandTuning.get("lx"), HandTuning.get("ly"), HandTuning.get("lz"));

        pose.popPose();
    }

    /** Same arm placement vanilla uses for an empty hand (f = 1 right, -1 left), plus an offset. */
    private static void renderArm(PoseStack pose, MultiBufferSource buf, int light, LocalPlayer p,
                                  float f, float ox, float oy, float oz) {
        PlayerRenderer r = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p);
        pose.pushPose();
        pose.translate(f * 0.64000005F + ox, -0.6F + oy, -0.71999997F + oz);
        pose.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        pose.translate(f * -1.0F, 3.6F, 3.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        pose.mulPose(Axis.XP.rotationDegrees(200.0F));
        pose.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        pose.translate(f * 5.6F, 0.0F, 0.0F);
        if (f > 0) r.renderRightHand(pose, buf, light, p);
        else r.renderLeftHand(pose, buf, light, p);
        pose.popPose();
    }
}
