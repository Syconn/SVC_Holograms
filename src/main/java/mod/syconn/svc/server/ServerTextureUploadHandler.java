package mod.syconn.svc.server;

import com.mojang.blaze3d.platform.NativeImage;
import mod.syconn.svc.compat.midnight.SVCConfig;
import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.network.packets.client.TextureSyncPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ServerTextureUploadHandler {
    private static final Map<UUID, Map<Integer, byte[]>> pending = new ConcurrentHashMap<>();
    private static final int MAX_SIZE_BYTES = 200_000;
    private static final int MAX_DIMENSION = 64;

    public static boolean allowedToUpload(ServerPlayer player) {
        if (SVCConfig.uploadMode == SVCConfig.UploadMode.ALL) return true;
        else if (SVCConfig.uploadMode == SVCConfig.UploadMode.OPERATORS) return player.hasPermissions(2);
        else if (SVCConfig.uploadMode == SVCConfig.UploadMode.WHITELIST) return !SVCConfig.whitelist.contains(player.getGameProfile().getName().toLowerCase());
        else return !SVCConfig.blacklist.contains(player.getGameProfile().getName().toLowerCase());
    }

    public static void receiveChunk(ServerPlayer sender, String imageId, byte[] data, int index, int total) {
        if (!sender.hasPermissions(2)) {
            sender.sendSystemMessage(Component.literal("You must be an operator to upload textures."));
            return;
        }

        var chunks = pending.computeIfAbsent(sender.getUUID(), k -> new ConcurrentHashMap<>());
        chunks.put(index, data);
        if (chunks.size() == total) {
            pending.remove(sender.getUUID());
            var full = reassemble(chunks, total);
            validateAndStore(sender, imageId, full);
        }
    }

    private static byte[] reassemble(Map<Integer, byte[]> chunks, int total) {
        int size = chunks.values().stream().mapToInt(b -> b.length).sum(), pos = 0;
        var out = new byte[size];
        for (int i = 0; i < total; i++) {
            var c = chunks.get(i);
            System.arraycopy(c, 0, out, pos, c.length);
            pos += c.length;
        }
        return out;
    }

    private static void validateAndStore(ServerPlayer sender, String imageId, byte[] pngBytes) {
        if (pngBytes.length > MAX_SIZE_BYTES) {
            sender.sendSystemMessage(Component.literal("Texture too large."));
            return;
        }

        try (var in = new ByteArrayInputStream(pngBytes)) {
            var image = ImageIO.read(in);
            if (image == null) {
                sender.sendSystemMessage(Component.literal("Invalid image file."));
                return;
            }
            if (image.getWidth() > MAX_DIMENSION || image.getHeight() > MAX_DIMENSION) {
                sender.sendSystemMessage(Component.literal("Texture dimensions too large."));
                return;
            }
        } catch (IOException e) {
            sender.sendSystemMessage(Component.literal("Invalid image file."));
            return;
        }

        var file = ServerRenderSystem.getSkinPath(sender.server, imageId);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, pngBytes);
        } catch (IOException e) {
            System.out.println("Failed to save uploaded texture for {" + imageId + "} " + e);
            return;
        }

        sender.sendSystemMessage(Component.literal("Texture uploaded successfully."));
        broadcastToAll(sender.server, imageId, pngBytes);
    }

    private static void broadcastToAll(MinecraftServer server, String imageId, byte[] pngBytes) {
        int chunkSize = 32000;
        int totalChunks = (int) Math.ceil(pngBytes.length / (double) chunkSize);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            for (int i = 0; i < totalChunks; i++) {
                int start = i * chunkSize;
                int end = Math.min(start + chunkSize, pngBytes.length);
                byte[] chunk = Arrays.copyOfRange(pngBytes, start, end);
                NetworkManager.sendToPlayer(p, new TextureSyncPacket(imageId, chunk, i, totalChunks));
            }
        }
    }
}
