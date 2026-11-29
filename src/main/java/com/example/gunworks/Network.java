package com.example.gunworks;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/** The one network channel: the client tells the server "fire", "reload" or "open attachments". */
public final class Network {
    private Network() {}

    private static final int VERSION = 1;
    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(Gunworks.MOD_ID, "main"))
            .networkProtocolVersion(VERSION)
            .acceptedVersions(Channel.VersionTest.exact(VERSION))
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(GunActionPacket.class, 0)
                .encoder(GunActionPacket::encode)
                .decoder(GunActionPacket::decode)
                .consumerMainThread(GunActionPacket::handle)
                .add();
    }

    /** Call from client code. */
    public static void sendToServer(int action) {
        CHANNEL.send(new GunActionPacket(action), PacketDistributor.SERVER.noArg());
    }
}
