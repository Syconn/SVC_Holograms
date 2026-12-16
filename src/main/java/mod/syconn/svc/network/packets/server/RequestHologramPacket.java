package mod.syconn.svc.network.packets.server;

//? if >=1.21.1 {
import mod.syconn.svc.utils.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? }
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.network.packets.client.RequestedHologramPacket;
import mod.syconn.svc.server.savedData.HologramNetwork;
import mod.syconn.svc.server.savedData.extra.CallData;
import mod.syconn.svc.utils.generic.NBTUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

//? if 1.20.1 {
/*//public class RequestHologramPacket {
    public RequestHologramPacket() { }

    public RequestHologramPacket(FriendlyByteBuf buf) { }

    public void encode(FriendlyByteBuf buf) { }

    public void apply(Supplier<NetworkManager.PacketContext> context) {
        context.get().queue(() -> {
            if (context.get().getPlayer() instanceof ServerPlayer sp)
                NetworkManager.sendToPlayer(sp, new RequestedHologramPacket(NBTUtil.putList(HologramNetwork.get(sp.server.overworld()).getCallsForPlayer(sp.getUUID()), CallData.Call::save)));
        });
    }
    *///? } else {
public record RequestHologramPacket() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RequestHologramPacket> TYPE = new CustomPacketPayload.Type<>(Constants.withId("request_hologram_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestHologramPacket> STREAM_CODEC = StreamCodec.unit(new RequestHologramPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

    public static void handle(RequestHologramPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> { if (context.getPlayer() instanceof ServerPlayer sp) NetworkManager.sendToPlayer(sp, new RequestedHologramPacket(NBTUtil.putList(HologramNetwork.get(sp.server.overworld()).getCallsForPlayer(sp.getUUID()), CallData.Call::save))); });
    }
    //? }
}
