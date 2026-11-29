package com.example.gunworks.client;

import com.example.gunworks.AttachmentMenu;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Attachment screen: a 3D preview of your gun you can spin with the mouse,
 * with the muzzle slot on the left and the magazine slot on the right.
 *   drag = rotate   scroll = zoom   right-click = reset view
 */
public class AttachmentScreen extends AbstractContainerScreen<AttachmentMenu> {
    // preview box (relative to the screen's top-left)
    private static final int PX1 = 30, PY1 = 18, PX2 = 200, PY2 = 112;
    private static final float DEFAULT_YAW = 30f, DEFAULT_PITCH = 0f, DEFAULT_ZOOM = 1f;

    private float yaw = DEFAULT_YAW, pitch = DEFAULT_PITCH, zoom = DEFAULT_ZOOM;

    public AttachmentScreen(AttachmentMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 230;
        this.imageHeight = 204;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;

        // main panel
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC6C6C6);

        // preview box
        g.fill(x + PX1 - 1, y + PY1 - 1, x + PX2 + 1, y + PY2 + 1, 0xFFE6C84A);
        g.fillGradient(x + PX1, y + PY1, x + PX2, y + PY2, 0xFF4A5E78, 0xFF27344A);

        // slot boxes: attachments + inventory
        slotBox(g, x + AttachmentMenu.SUPP_X, y + AttachmentMenu.SUPP_Y);
        slotBox(g, x + AttachmentMenu.MAG_X,  y + AttachmentMenu.MAG_Y);
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                slotBox(g, x + AttachmentMenu.INV_X + c * 18, y + AttachmentMenu.INV_Y + r * 18);
        for (int c = 0; c < 9; c++)
            slotBox(g, x + AttachmentMenu.INV_X + c * 18, y + AttachmentMenu.HOTBAR_Y);

        // labels
        g.drawString(font, "Muzzle", x + 4, y + 50, 0x404040, false);
        g.drawString(font, "Mag", x + AttachmentMenu.MAG_X + 1, y + 50, 0x404040, false);
        String hint = "Drag: rotate   Scroll: zoom   R-click: reset";
        g.drawString(font, hint, x + (imageWidth - font.width(hint)) / 2, y + PY2 + 3, 0x555555, false);

        // the gun, rotatable
        ItemStack gun = minecraft.player.getMainHandItem();
        if (!gun.isEmpty()) {
            g.enableScissor(x + PX1, y + PY1, x + PX2, y + PY2);
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x + (PX1 + PX2) / 2f, y + (PY1 + PY2) / 2f, 100f);
            float s = 7.5f * zoom;
            pose.scale(s, s, s);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.translate(0f, 0f, -150f);          // cancels renderItem's own +150 so we spin around the gun's centre
            g.renderItem(gun, -8, -8);
            pose.popPose();
            g.disableScissor();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 6, 0x404040, false);   // no "Inventory" label
    }

    private static void slotBox(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        g.fill(x, y, x + 17, y + 17, 0xFFFFFFFF);
        g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
    }

    private boolean inPreview(double mx, double my) {
        return mx >= leftPos + PX1 && mx < leftPos + PX2 && my >= topPos + PY1 && my < topPos + PY2;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0 && inPreview(mx, my)) {
            yaw += (float) dx * 0.9f;
            pitch = Math.max(-80f, Math.min(80f, pitch + (float) dy * 0.9f));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (inPreview(mx, my)) {
            zoom = Math.max(0.4f, Math.min(2.5f, zoom + (float) scrollY * 0.1f));
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1 && inPreview(mx, my)) {
            yaw = DEFAULT_YAW; pitch = DEFAULT_PITCH; zoom = DEFAULT_ZOOM;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
