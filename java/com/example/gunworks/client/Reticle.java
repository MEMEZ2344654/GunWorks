package com.example.gunworks.client;

import com.example.gunworks.Gunworks;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID, value = Dist.CLIENT)
public final class Reticle {
    private Reticle() {}

    public enum Style { DOT, CROSS, CIRCLE, CHEVRON }

    private static Style style = Style.CROSS;
    private static int color = 0xFF3B30;
    private static int size = 2;
    private static boolean loaded;

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("gunworks-reticle.properties");
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        Path p = file();
        if (!Files.exists(p)) return;
        try (InputStream in = Files.newInputStream(p)) {
            Properties pr = new Properties();
            pr.load(in);
            style = Style.valueOf(pr.getProperty("style", "CROSS").toUpperCase(Locale.ROOT));
            color = Integer.parseInt(pr.getProperty("color", "FF3B30"), 16) & 0xFFFFFF;
            size = Mth.clamp(Integer.parseInt(pr.getProperty("size", "2")), 1, 4);
        } catch (Exception ignored) {
        }
    }

    private static void save() {
        Properties pr = new Properties();
        pr.setProperty("style", style.name());
        pr.setProperty("color", String.format("%06X", color));
        pr.setProperty("size", String.valueOf(size));
        try (OutputStream out = Files.newOutputStream(file())) {
            pr.store(out, "Gunworks aiming reticle");
        } catch (Exception ignored) {
        }
    }

    private static List<int[]> shape() {
        List<int[]> r = new ArrayList<>();
        int t = size <= 2 ? 1 : 2;
        switch (style) {
            case DOT -> r.add(new int[] {-size, -size, size + 1, size + 1});
            case CROSS -> {
                int gap = 3 + size, len = 4 + size * 3;
                r.add(new int[] {-gap - len, 0, -gap, t});
                r.add(new int[] {gap + 1, 0, gap + 1 + len, t});
                r.add(new int[] {0, -gap - len, t, -gap});
                r.add(new int[] {0, gap + 1, t, gap + 1 + len});
                if (size >= 2) r.add(new int[] {0, 0, t, t});
            }
            case CIRCLE -> {
                int rad = 5 + size * 2;
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI * 2 / 48;
                    int x = (int) Math.round(Math.cos(a) * rad), y = (int) Math.round(Math.sin(a) * rad);
                    r.add(new int[] {x, y, x + t, y + t});
                }
                r.add(new int[] {0, 0, t, t});
            }
            case CHEVRON -> {
                int len = 4 + size * 3;
                for (int i = 0; i <= len; i++) {
                    r.add(new int[] {-i, i, -i + t + 1, i + t});
                    r.add(new int[] {i, i, i + t + 1, i + t});
                }
            }
        }
        return r;
    }

    public static void draw(GuiGraphics g, int cx, int cy, float alpha) {
        load();
        int a = Mth.clamp(Math.round(alpha * 255f), 0, 255) << 24;
        int oa = Mth.clamp(Math.round(alpha * 160f), 0, 255) << 24;
        List<int[]> rects = shape();
        for (int[] q : rects) g.fill(cx + q[0] - 1, cy + q[1] - 1, cx + q[2] + 1, cy + q[3] + 1, oa);
        for (int[] q : rects) g.fill(cx + q[0], cy + q[1], cx + q[2], cy + q[3], a | color);
    }

    private static String describe() {
        load();
        return "reticle: style=" + style.name().toLowerCase(Locale.ROOT) + " color=" + String.format("%06x", color) + " size=" + size;
    }

    @SubscribeEvent
    public static void onCommands(RegisterClientCommandsEvent event) {
        String[] styles = java.util.Arrays.stream(Style.values()).map(s -> s.name().toLowerCase(Locale.ROOT)).toArray(String[]::new);
        event.getDispatcher().register(Commands.literal("gunreticle")
                .then(Commands.literal("show").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(describe()), false);
                    return 1;
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    load();
                    style = Style.CROSS;
                    color = 0xFF3B30;
                    size = 2;
                    save();
                    ctx.getSource().sendSuccess(() -> Component.literal("Reset. " + describe()), false);
                    return 1;
                }))
                .then(Commands.literal("style")
                        .then(Commands.argument("style", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(styles, b))
                                .executes(ctx -> {
                                    load();
                                    try {
                                        style = Style.valueOf(StringArgumentType.getString(ctx, "style").toUpperCase(Locale.ROOT));
                                    } catch (IllegalArgumentException e) {
                                        ctx.getSource().sendFailure(Component.literal("Styles: " + String.join(", ", styles)));
                                        return 0;
                                    }
                                    save();
                                    ctx.getSource().sendSuccess(() -> Component.literal(describe()), false);
                                    return 1;
                                })))
                .then(Commands.literal("color")
                        .then(Commands.argument("hex", StringArgumentType.word())
                                .executes(ctx -> {
                                    load();
                                    try {
                                        String h = StringArgumentType.getString(ctx, "hex").replace("#", "");
                                        color = Integer.parseInt(h, 16) & 0xFFFFFF;
                                    } catch (NumberFormatException e) {
                                        ctx.getSource().sendFailure(Component.literal("Use a hex colour like ff3b30"));
                                        return 0;
                                    }
                                    save();
                                    ctx.getSource().sendSuccess(() -> Component.literal(describe()), false);
                                    return 1;
                                })))
                .then(Commands.literal("size")
                        .then(Commands.argument("size", IntegerArgumentType.integer(1, 4))
                                .executes(ctx -> {
                                    load();
                                    size = IntegerArgumentType.getInteger(ctx, "size");
                                    save();
                                    ctx.getSource().sendSuccess(() -> Component.literal(describe()), false);
                                    return 1;
                                }))));
    }
}
