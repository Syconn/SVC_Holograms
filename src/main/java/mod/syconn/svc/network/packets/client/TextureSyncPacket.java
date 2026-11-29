package mod.syconn.svc.network.packets.client;

import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.client.ClientTextureCache;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

public class TextureSyncPacket {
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
}
