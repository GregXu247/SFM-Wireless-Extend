package dev.sfmwirelessextend.network;

import dev.sfmwirelessextend.SfmWirelessExtend;
import java.util.Optional;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** The mod's single packet channel (Forge SimpleChannel). */
public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            SfmWirelessExtend.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, SetBatchRadiusPacket.class, SetBatchRadiusPacket::encode,
                SetBatchRadiusPacket::decode, SetBatchRadiusPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
