package mod.syconn.svc.network;

//? if 1.20.1 {
/*import dev.architectury.networking.NetworkChannel;
import mod.syconn.svc.utils.Constants;
*///? } else {
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

//? }
import mod.syconn.svc.network.packets.client.MessagePlayerPacket;
import mod.syconn.svc.network.packets.client.RenderTargetPacket;
import mod.syconn.svc.network.packets.client.RequestedHologramPacket;
import mod.syconn.svc.network.packets.server.HoloCallPacket;
import mod.syconn.svc.network.packets.server.RenderHoloPlayerPacket;
import mod.syconn.svc.network.packets.server.RequestHologramPacket;
import mod.syconn.svc.network.packets.client.TextureSyncPacket;
import mod.syconn.svc.network.packets.server.TextureUploadPacket;

public class Network {

    //? if 1.20.1 {
    /*public static final NetworkChannel CHANNEL = NetworkChannel.create(Constants.withId("network"));

    public static void init() {
        CHANNEL.register(TextureUploadPacket.class, TextureUploadPacket::encode, TextureUploadPacket::new, TextureUploadPacket::apply);
        CHANNEL.register(HoloCallPacket.class, HoloCallPacket::encode, HoloCallPacket::new, HoloCallPacket::apply);
        CHANNEL.register(RequestedHologramPacket.class, RequestedHologramPacket::encode, RequestedHologramPacket::new, RequestedHologramPacket::apply);
        CHANNEL.register(RequestHologramPacket.class, RequestHologramPacket::encode, RequestHologramPacket::new, RequestHologramPacket::apply);
        CHANNEL.register(MessagePlayerPacket.class, MessagePlayerPacket::encode, MessagePlayerPacket::new, MessagePlayerPacket::apply);
        CHANNEL.register(RenderHoloPlayerPacket.class, RenderHoloPlayerPacket::encode, RenderHoloPlayerPacket::new, RenderHoloPlayerPacket::apply);
        CHANNEL.register(RenderTargetPacket.class, RenderTargetPacket::encode, RenderTargetPacket::new, RenderTargetPacket::apply);
        CHANNEL.register(TextureSyncPacket.class, TextureSyncPacket::encode, TextureSyncPacket::new, TextureSyncPacket::apply);
    }
    *///? } else {
    public static void init() {
        // S2C Packets
        registerS2C(RequestedHologramPacket.TYPE, RequestedHologramPacket.STREAM_CODEC, RequestedHologramPacket::handle);
        registerS2C(MessagePlayerPacket.TYPE, MessagePlayerPacket.STREAM_CODEC, MessagePlayerPacket::handle);
        registerS2C(RenderTargetPacket.TYPE, RenderTargetPacket.STREAM_CODEC, RenderTargetPacket::handle);
        registerS2C(TextureSyncPacket.TYPE, TextureSyncPacket.STREAM_CODEC, TextureSyncPacket::handle);

        // C2S Packets
        registerC2S(TextureUploadPacket.TYPE, TextureUploadPacket.STREAM_CODEC, TextureUploadPacket::handle);
        registerC2S(RequestHologramPacket.TYPE, RequestHologramPacket.STREAM_CODEC, RequestHologramPacket::handle);
        registerC2S(RenderHoloPlayerPacket.TYPE, RenderHoloPlayerPacket.STREAM_CODEC, RenderHoloPlayerPacket::handle);
        registerC2S(HoloCallPacket.TYPE, HoloCallPacket.STREAM_CODEC, HoloCallPacket::handle);
    }

    private static <T extends CustomPacketPayload> void registerC2S(CustomPacketPayload.Type<T> id, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver) {
        NetworkManager.registerReceiver(NetworkManager.c2s(), id, codec, receiver);
    }

    private static <T extends CustomPacketPayload> void registerS2C(CustomPacketPayload.Type<T> id, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver) {
        if (Platform.getEnvironment() == Env.CLIENT) NetworkManager.registerReceiver(NetworkManager.s2c(), id, codec, receiver);
        else NetworkManager.registerS2CPayloadType(id, codec);
    }
    //? }
}
