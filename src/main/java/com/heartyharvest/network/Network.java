package com.heartyharvest.network;

import com.heartyharvest.HeartyHarvest;
import net.minecraftforge.network.Channel.VersionTest;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/** One message: "fill the grid with recipe X" (from the recipe book, client to server). */
public final class Network {
    private static final int PROTOCOL_VERSION = 1;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(HeartyHarvest.id("main"))
            .clientAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
            .serverAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
            .networkProtocolVersion(PROTOCOL_VERSION)
            .simpleChannel()
                .play()
                    .serverbound()
                        .addMain(FillRecipePacket.class, FillRecipePacket.STREAM_CODEC, FillRecipePacket::handle)
            .build();

    private Network() {}

    public static void init() {
        HeartyHarvest.LOGGER.debug("Hearty Harvest network channel ready: {}", CHANNEL.getName());
    }

    public static void sendToServer(Object message) {
        CHANNEL.send(message, PacketDistributor.SERVER.noArg());
    }
}
