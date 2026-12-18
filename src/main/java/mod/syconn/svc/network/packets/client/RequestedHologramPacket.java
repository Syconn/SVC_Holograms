package mod.syconn.svc.network.packets.client;

//? if 1.20.1 {
/*import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Supplier;
*///? } else {
import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.utils.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? }
import net.minecraft.nbt.CompoundTag;
import dev.architectury.utils.GameInstance;
import mod.syconn.svc.client.screen.HologramScreen;
import mod.syconn.svc.server.savedData.extra.CallData;
import mod.syconn.svc.utils.generic.NBTUtil;

//? if 1.20.1 {
/*public class RequestedHologramPacket {
    private final CompoundTag tag;

    public RequestedHologramPacket(CompoundTag tag) {
        this.tag = tag;
    }

    public RequestedHologramPacket(FriendlyByteBuf buf) {
        this.tag = buf.readNbt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(this.tag);
    }

    public void apply(Supplier<NetworkManager.PacketContext> context) {
        context.get().queue(() -> { if (GameInstance.getClient().screen instanceof HologramScreen screen) screen.hologramData(NBTUtil.getList(tag, CallData.Call::from)); });
    }
*///? } else {
public record RequestedHologramPacket(CompoundTag tag) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RequestedHologramPacket> TYPE = new CustomPacketPayload.Type<>(Constants.withId("requested_hologram_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestedHologramPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, RequestedHologramPacket::tag, RequestedHologramPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RequestedHologramPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> { if (GameInstance.getClient().screen instanceof HologramScreen screen) screen.hologramData(NBTUtil.getList(packet.tag, CallData.Call::from)); });
    }
//? }
}
