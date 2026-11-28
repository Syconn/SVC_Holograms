package mod.syconn.svc.network.packets.server;

import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.server.ServerTextureUploadHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

public class TextureUploadPacket {

    private final String imageId;
    private final byte[] data;
    private final int chunkIndex;
    private final int totalChunks;

    public TextureUploadPacket(String imageId, byte[] data, int chunkIndex, int totalChunks) {
        this.imageId = imageId;
        this.data = data;
        this.chunkIndex = chunkIndex;
        this.totalChunks = totalChunks;
    }

    public TextureUploadPacket(FriendlyByteBuf buf) {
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
        context.get().queue(() -> {
            if (context.get().getPlayer() instanceof ServerPlayer sp) {
                if (ServerTextureUploadHandler.allowedToUpload(sp)) ServerTextureUploadHandler.receiveChunk(sp, this.imageId, this.data, this.chunkIndex, this.totalChunks);
                else sp.sendSystemMessage(Component.literal("Failed to Upload, Missing Permission").withStyle(ChatFormatting.RED));
            }
        });
    }
}
