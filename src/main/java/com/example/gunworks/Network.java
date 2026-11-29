package com.example.gunworks;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class Network {
    private Network() {}

    private static final int VERSION = 2;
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

    public static void sendToServer(int action) {
        CHANNEL.send(new GunActionPacket(action), PacketDistributor.SERVER.noArg());
    }
}
