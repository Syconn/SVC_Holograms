package mod.syconn.svc.network.packets.server;

//? if >=1.21.1 {
import mod.syconn.svc.utils.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? } else {
/*import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.network.packets.client.RequestedHologramPacket;
import mod.syconn.svc.server.savedData.HologramNetwork;
import mod.syconn.svc.server.savedData.extra.CallData;
import java.util.function.Supplier;
import mod.syconn.svc.utils.generic.NBTUtil;
import net.minecraft.network.FriendlyByteBuf;
*///? }
import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.server.ServerTextureUploadHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerPlayer;

//? if 1.20.1 {
/*public class TextureUploadPacket {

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
    *///? } else {
public record TextureUploadPacket(String imageId, byte[] data, int chunkIndex, int totalChunks) implements CustomPacketPayload {
    public static final int MAX_CHUNK_SIZE = 30_000;
    public static final int MAX_ID_LENGTH = 128;

    public static final CustomPacketPayload.Type<TextureUploadPacket> TYPE = new CustomPacketPayload.Type<>(Constants.withId("texture_upload_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TextureUploadPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(MAX_ID_LENGTH), TextureUploadPacket::imageId,
            ByteBufCodecs.byteArray(MAX_CHUNK_SIZE),  TextureUploadPacket::data, ByteBufCodecs.VAR_INT, TextureUploadPacket::chunkIndex, ByteBufCodecs.VAR_INT, TextureUploadPacket::totalChunks, TextureUploadPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TextureUploadPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                if (ServerTextureUploadHandler.allowedToUpload(sp)) ServerTextureUploadHandler.receiveChunk(sp, packet.imageId, packet.data, packet.chunkIndex, packet.totalChunks);
                else sp.sendSystemMessage(Component.literal("Failed to Upload, Missing Permission").withStyle(ChatFormatting.RED));
            }
        });
    }
    //? }
}
