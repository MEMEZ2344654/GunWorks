package com.example.gunworks.client;

import com.example.gunworks.Gunworks;
import com.example.gunworks.ModMenus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Gunworks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyMapping RELOAD =
            new KeyMapping("key.gunworks.reload", GLFW.GLFW_KEY_R, "key.categories.gunworks");
    public static final KeyMapping ATTACHMENTS =
            new KeyMapping("key.gunworks.attachments", GLFW.GLFW_KEY_Z, "key.categories.gunworks");

    public static final KeyMapping FIRE_MODE =
            new KeyMapping("key.gunworks.firemode", GLFW.GLFW_KEY_V, "key.categories.gunworks");

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.ATTACHMENT.get(), AttachmentScreen::new));
    }

    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent event) {
        event.register(RELOAD);
        event.register(ATTACHMENTS);
        event.register(FIRE_MODE);
    }

    @SubscribeEvent
    public static void onGuiLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(ResourceLocation.fromNamespaceAndPath(Gunworks.MOD_ID, "ammo_hud"), ClientEvents::renderHud);
        event.getLayeredDraw().addConditionTo(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.CROSSHAIR, () -> !ClientEvents.isAiming());
    }
}
