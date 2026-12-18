package mod.syconn.svc.network.packets.client;

//? if 1.20.1 {
/*import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;
*///? } else {
import mod.syconn.svc.network.packets.server.TextureUploadPacket;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import static mod.syconn.svc.network.packets.server.TextureUploadPacket.MAX_CHUNK_SIZE;
import static mod.syconn.svc.network.packets.server.TextureUploadPacket.MAX_ID_LENGTH;
//? }
import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.client.ClientTextureCache;
import mod.syconn.svc.utils.Constants;

//? if 1.20.1 {
/*public class TextureSyncPacket {
    private final String imageId;
    private final byte[] data;
    private final int chunkIndex;
    private final int totalChunks;

    public TextureSyncPacket(String imageId, byte[] data, int chunkIndex, int totalChunks) {
        this.imageId = imageId;
        this.data = data;
        this.chunkIndex = chunkIndex;
        this.totalChunks = totalChunks;
    }

    public TextureSyncPacket(FriendlyByteBuf buf) {
        this.imageId = buf.readUtf();
        this.chunkIndex = buf.readInt();
        this.totalChunks = buf.readInt();
        this.data = buf.readByteArray();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(this.imageId);
        buf.writeInt(this.chunkIndex);
        buf.writeInt(this.totalChunks);
        buf.writeByteArray(this.data);
    }

    public void apply(Supplier<NetworkManager.PacketContext> context) {
        context.get().queue(() -> ClientTextureCache.receiveChunk(this.imageId, this.data, this.chunkIndex, this.totalChunks));
    }
    *///? } else {
public record TextureSyncPacket(String imageId, byte[] data, int chunkIndex, int totalChunks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TextureSyncPacket> TYPE = new CustomPacketPayload.Type<>(Constants.withId("texture_sync_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TextureSyncPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(MAX_ID_LENGTH), TextureSyncPacket::imageId,
            ByteBufCodecs.byteArray(MAX_CHUNK_SIZE),  TextureSyncPacket::data, ByteBufCodecs.VAR_INT, TextureSyncPacket::chunkIndex, ByteBufCodecs.VAR_INT, TextureSyncPacket::totalChunks, TextureSyncPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TextureSyncPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> ClientTextureCache.receiveChunk(packet.imageId, packet.data, packet.chunkIndex, packet.totalChunks));
    }
    //? }
}
