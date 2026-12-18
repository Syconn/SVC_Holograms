package mod.syconn.svc.server;

import dev.architectury.networking.NetworkManager;
import mod.syconn.svc.network.packets.client.RenderTargetPacket;
import mod.syconn.svc.network.packets.client.TextureSyncPacket;
import mod.syconn.svc.server.savedData.HologramNetwork;
import mod.syconn.svc.utils.entity.RenderTargetInfo;
import mod.syconn.svc.utils.generic.ResourceUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ServerRenderSystem {

    private static ServerRenderSystem INSTANCE;

    public static void sendServerTexturesToPlayer(ServerPlayer serverPlayer) {
        var skins = getAllServerSkinPaths(serverPlayer.server);
        skins.forEach(path -> sendTextureToPlayer(serverPlayer, path));
    }

    private static void sendTextureToPlayer(ServerPlayer target, Path file) {
        if (!Files.exists(file)) return;
        final var imageId = file.getFileName().toString();

        try {
            var bytes = Files.readAllBytes(file);
            int chunkSize = 32000, totalChunks = (int) Math.ceil(bytes.length / (double) chunkSize);
            for (int i = 0; i < totalChunks; i++) {
                int start = i * chunkSize, end = Math.min(start + chunkSize, bytes.length);
                var chunk = Arrays.copyOfRange(bytes, start, end);
                NetworkManager.sendToPlayer(target, new TextureSyncPacket(imageId, chunk, i, totalChunks));
            }
        } catch (IOException e) {
            System.out.println("Failed to read texture for {" + imageId + "} " + e);
        }
    }

    private void sendPayload(@NotNull ServerPlayer player, @NotNull Entity target) {
        //? if 1.20.1
        //NetworkManager.sendToPlayer(player, new RenderTargetPacket(target));
        //? if >=1.21.1
        NetworkManager.sendToPlayer(player, new RenderTargetPacket(new RenderTargetInfo(target)));
    }

    private void sendPayloads(MinecraftServer server) {
        var players = server.getPlayerList().getPlayers();
        var cache = HologramNetwork.get(server.overworld()).getRenderCache();
        for (var player : players) {
            for (var uuid : cache) {
                if (uuid == null) continue;
                var target = server.getPlayerList().getPlayer(uuid);
                if (target == null) continue;
                sendPayload(player, target);
            }
        }
    }

    public void tick(MinecraftServer server) {
        sendPayloads(server);
    }

    private static void init() {
        INSTANCE = new ServerRenderSystem();
    }

    public static ServerRenderSystem get() {
        if (INSTANCE == null) init();
        return INSTANCE;
    }

    public static Path getSkinPath(MinecraftServer server, String imageId) {
        return server.getWorldPath(new LevelResource("serverconfig")).resolve("svc").resolve("skins").resolve(imageId);
    }

    public static List<Path> getAllServerSkinPaths(MinecraftServer server) {
        var configDir = server.getWorldPath(new LevelResource("serverconfig")).resolve("svc").resolve("skins");

        if (!Files.exists(configDir)) return Collections.emptyList();
        try (var stream = Files.list(configDir)) {
            return stream.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".png")).toList();
        } catch (IOException e) {
            System.out.println(e);
            return Collections.emptyList();
        }
    }
}
