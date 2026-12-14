package mod.syconn.svc.client;

import mod.syconn.svc.utils.client.HologramData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientLightTracker { // TODO untested
    private static final Map<BlockPos, Integer> FAKE_LIGHTS = new ConcurrentHashMap<>();

    public static void updateHologram(HologramData data) {
        var cur = data.getCurrentPosition();
        var pre = data.getPreviousPosition();
        if ((pre != null && FAKE_LIGHTS.containsKey(new BlockPos((int) pre.x, (int) pre.y, (int) pre.z))) || (cur != null && !FAKE_LIGHTS.containsKey(new BlockPos((int) cur.x, (int) cur.y, (int) cur.z)))) {
            removeLight(new BlockPos((int) pre.x, (int) pre.y, (int) pre.z));
            setLight(new BlockPos((int) cur.x, (int) cur.y, (int) cur.z), 6);
        }
    }

    public static void removeHologram(HologramData data) {
        var cur = data.getCurrentPosition();
        var pre = data.getPreviousPosition();
        if (cur != null) removeLight(new BlockPos((int) cur.x, (int) cur.y, (int) cur.z));
        if (pre != null) removeLight(new BlockPos((int) pre.x, (int) pre.y, (int) pre.z));
    }

    public static void setLight(BlockPos pos, int level) {
        var existing = FAKE_LIGHTS.get(pos);
        if (existing != null && existing == level) return;
        FAKE_LIGHTS.put(pos, level);
        scheduleRelight(pos);
    }

    private static void removeLight(BlockPos pos) {
        if (FAKE_LIGHTS.remove(pos) != null) scheduleRelight(pos);
    }

    public static int getFakeEmission(BlockPos pos) {
        return FAKE_LIGHTS.getOrDefault(pos, 0);
    }

    private static void scheduleRelight(BlockPos pos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.getChunkSource().getLightEngine().checkBlock(pos);
    }
}
