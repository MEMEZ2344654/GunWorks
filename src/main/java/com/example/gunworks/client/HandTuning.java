package com.example.gunworks.client;

import com.example.gunworks.Gunworks;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Live tuning for how the gun and your hands sit on screen - no rebuild needed.
 *   /gunhand show                  prints every value
 *   /gunhand set <name> <value>    changes one (try it while holding the gun)
 *   /gunhand reset                 back to the defaults
 * Send the numbers from /gunhand show and they can be made the permanent defaults.
 */
@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID, value = Dist.CLIENT)
public final class HandTuning {
    private HandTuning() {}

    // gun position/rotation/size, right hand offset, left hand on/off + offset   (units = blocks, degrees)
    public static final String[] NAMES = {"gunx", "guny", "gunz", "gunyaw", "gunpitch", "gunscale",
                                          "rx", "ry", "rz", "left", "lx", "ly", "lz"};
    private static final float[] DEFAULTS = {0f, 0f, 0f, 0f, 0f, 1f,
                                             0f, 0f, 0f, 1f, 0.95f, 0.12f, -0.20f};
    public static final float[] V = DEFAULTS.clone();

    public static float get(String name) {
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return V[i];
        return 0f;
    }

    private static String describe() {
        StringBuilder sb = new StringBuilder("gunhand: ");
        for (int i = 0; i < NAMES.length; i++) sb.append(NAMES[i]).append('=').append(V[i]).append(i < NAMES.length - 1 ? "  " : "");
        return sb.toString();
    }

    @SubscribeEvent
    public static void onCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("gunhand")
                .then(Commands.literal("show").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(describe()), false);
                    return 1;
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    System.arraycopy(DEFAULTS, 0, V, 0, V.length);
                    ctx.getSource().sendSuccess(() -> Component.literal("gunhand reset. " + describe()), false);
                    return 1;
                }))
                .then(Commands.literal("set")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(NAMES, b))
                                .then(Commands.argument("value", FloatArgumentType.floatArg())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            float val = FloatArgumentType.getFloat(ctx, "value");
                                            for (int i = 0; i < NAMES.length; i++) {
                                                if (NAMES[i].equals(name)) {
                                                    V[i] = val;
                                                    ctx.getSource().sendSuccess(() -> Component.literal(name + " = " + val), false);
                                                    return 1;
                                                }
                                            }
                                            ctx.getSource().sendFailure(Component.literal("Unknown name. Use: " + String.join(", ", NAMES)));
                                            return 0;
                                        })))));
    }
}
