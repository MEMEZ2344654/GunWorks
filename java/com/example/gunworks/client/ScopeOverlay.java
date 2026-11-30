package com.example.gunworks.client;

import com.example.gunworks.Gunworks;
import com.example.gunworks.Optic;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class ScopeOverlay {
    private ScopeOverlay() {}

    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(Gunworks.MOD_ID, "textures/gui/scope_overlay.png");

    public static void draw(GuiGraphics g, Optic optic, float alpha) {
        int w = g.guiWidth(), h = g.guiHeight();
        double t = System.nanoTime() / 1.0e9;
        int sx = 0, sy = 0;
        if (optic == Optic.SCOPE_8X) {
            sx = (int) Math.round(Math.sin(t * 0.9) * 2.0);
            sy = (int) Math.round(Math.cos(t * 1.3) * 1.5);
        }
        int cx = w / 2 + sx, cy = h / 2 + sy;
        int size = Math.round(h * 1.1f);
        int x0 = cx - size / 2, y0 = cy - size / 2;
        int a = Mth.clamp(Math.round(alpha * 255f), 0, 255) << 24;

        g.fill(0, 0, w, Math.max(0, y0), a);
        g.fill(0, Math.min(h, y0 + size), w, h, a);
        if (x0 > 0) g.fill(0, 0, x0, h, a);
        if (x0 + size < w) g.fill(x0 + size, 0, w, h, a);

        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, alpha);
        g.blit(TEX, x0, y0, size, size, 0f, 0f, 512, 512, 512, 512);
        g.setColor(1f, 1f, 1f, 1f);

        reticle(g, optic, cx, cy, Math.round(size * 0.5f * 0.86f), a, h);
    }

    private static void reticle(GuiGraphics g, Optic optic, int cx, int cy, int rc, int a, int h) {
        int c = a;
        int bar = Math.max(2, Math.round(h / 110f));
        int inner = Math.round(rc * 0.80f);
        boolean mil = optic == Optic.SCOPE_8X;
        int gap = mil ? Math.max(3, Math.round(rc * 0.035f)) : 0;

        g.fill(cx - rc, cy - bar / 2, cx - inner, cy - bar / 2 + bar, c);
        g.fill(cx + inner, cy - bar / 2, cx + rc, cy - bar / 2 + bar, c);

        g.fill(cx - inner, cy, cx - gap, cy + 1, c);
        g.fill(cx + gap, cy, cx + inner, cy + 1, c);
        g.fill(cx, cy - inner, cx + 1, cy - gap, c);
        g.fill(cx, cy + gap, cx + 1, cy + inner, c);

        int n = mil ? 8 : 10;
        float step = inner / (float) n;
        for (int i = 1; i <= n; i++) {
            int d = Math.round(step * i);
            int len = i % 5 == 0 ? 5 : 3;
            if (mil) {
                if (i % 2 == 0) {
                    g.fill(cx - d - 1, cy - 1, cx - d + 2, cy + 2, c);
                    g.fill(cx + d - 1, cy - 1, cx + d + 2, cy + 2, c);
                    g.fill(cx - 1, cy - d - 1, cx + 2, cy - d + 2, c);
                    g.fill(cx - 1, cy + d - 1, cx + 2, cy + d + 2, c);
                }
            } else {
                g.fill(cx - d, cy - len, cx - d + 1, cy + len + 1, c);
                g.fill(cx + d, cy - len, cx + d + 1, cy + len + 1, c);
                g.fill(cx - len, cy - d, cx + len + 1, cy - d + 1, c);
                g.fill(cx - len, cy + d, cx + len + 1, cy + d + 1, c);
            }
        }
        if (mil) g.fill(cx - 1, cy - 1, cx + 2, cy + 2, c);
    }
}
