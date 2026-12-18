package mod.syconn.svc.network.packets.client;

//? if 1.20.1 {
/*import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import java.util.function.Supplier;
*///? } else {
import mod.syconn.svc.utils.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? }
import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.client.ClientRenderSystem;
import mod.syconn.svc.utils.entity.RenderTargetInfo;

//? if 1.20.1 {
/*public class RenderTargetPacket {

    private final RenderTargetInfo info;

    public RenderTargetPacket(@NotNull Entity target) {
        info = new RenderTargetInfo(target);
    }

    public RenderTargetPacket(FriendlyByteBuf buffer) {
        info = new RenderTargetInfo(buffer);
    }

    public void encode(FriendlyByteBuf buffer) {
        info.encode(buffer);
    }

    public void apply(Supplier<NetworkManager.PacketContext> context) {
        context.get().queue(() -> ClientRenderSystem.get().handleRenderPlayerPacket(info));
    }
    *///? } else {
    public record RenderTargetPacket(RenderTargetInfo info) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<RenderTargetPacket> TYPE = new CustomPacketPayload.Type<>(Constants.withId("render_target_packet"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RenderTargetPacket> STREAM_CODEC = StreamCodec.composite(RenderTargetInfo.STREAM_CODEC, RenderTargetPacket::info, RenderTargetPacket::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(RenderTargetPacket packet, NetworkManager.PacketContext context) {
            context.queue(() -> ClientRenderSystem.get().handleRenderPlayerPacket(packet.info));
        }
    //? }
}
