package mod.syconn.svc.client;

import com.mojang.blaze3d.platform.NativeImage;
import mod.syconn.svc.utils.generic.ResourceUtil;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientTextureCache {
    private static final Map<String, Map<Integer, byte[]>> PENDING = new ConcurrentHashMap<>();

    public static void receiveChunk(String imageId, byte[] data, int index, int total) {
        var chunks = PENDING.computeIfAbsent(imageId, k -> new ConcurrentHashMap<>());
        chunks.put(index, data);

        if (chunks.size() == total) {
            PENDING.remove(imageId);
            var full = reassemble(chunks, total);
            registerAndLoad(imageId, full);
        }
    }

    private static byte[] reassemble(Map<Integer, byte[]> chunks, int total) {
        int size = chunks.values().stream().mapToInt(b -> b.length).sum();
        byte[] out = new byte[size];
        int pos = 0;
        for (int i = 0; i < total; i++) {
            byte[] c = chunks.get(i);
            System.arraycopy(c, 0, out, pos, c.length);
            pos += c.length;
        }
        return out;
    }

    private static void registerAndLoad(String imageId, byte[] pngBytes) {
        try (var in = new ByteArrayInputStream(pngBytes)) {
            ResourceUtil.registerServerTexture(imageId, new DynamicTexture(NativeImage.read(in)));
        } catch (IOException e) {
            System.out.println("Failed to decode synced texture" + e);
        }
    }
}
