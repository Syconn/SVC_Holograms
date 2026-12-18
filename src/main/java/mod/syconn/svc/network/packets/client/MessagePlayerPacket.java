package mod.syconn.svc.network.packets.client;

//? if 1.20.1 {
/*import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Supplier;
*///? } else {
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import mod.syconn.svc.utils.Constants;
//? }
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.chat.Component;

//? if 1.20.1 {
/*public class MessagePlayerPacket {

    private final Component msg;

    public MessagePlayerPacket(Component msg) {
        this.msg = msg;
    }

    public MessagePlayerPacket(FriendlyByteBuf buf) {
        this.msg = buf.readComponent();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeComponent(this.msg);
    }

    public void apply(Supplier<NetworkManager.PacketContext> context) {
        context.get().queue(() -> context.get().getPlayer().sendSystemMessage(this.msg));
    }
    *///? } else {
    public record MessagePlayerPacket(Component msg) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessagePlayerPacket> TYPE = new CustomPacketPayload.Type<>(Constants.withId("message_player_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessagePlayerPacket> STREAM_CODEC = StreamCodec.composite(ComponentSerialization.TRUSTED_STREAM_CODEC, MessagePlayerPacket::msg, MessagePlayerPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessagePlayerPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> context.getPlayer().sendSystemMessage(packet.msg));
    }
    //? }
}
