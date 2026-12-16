package mod.syconn.svc.client;

import mod.syconn.svc.utils.client.HologramData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.lighting.BlockLightEngine;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientLightTracker { // TODO untested
    private static final int LEVEL = 10;
    private static final Map<HologramData, Long> LIT = new ConcurrentHashMap<>();

    private static long toPacked(HologramData d) {
        var cur = d.getCurrentPosition();
        var w = d.getWorldPosition();
        return BlockPos.asLong(Mth.floor(cur.x) + w.getX(), Mth.floor(cur.y) + w.getY() + 1, Mth.floor(cur.z) + w.getZ());
    }

    public static void updateHologram(HologramData data) {
        if (data.getCurrentPosition() == null) return;
        long now = toPacked(data);
        Long old = LIT.put(data, now);
        if (old != null && old == now) return;
        if (old != null) relight(old);
        relight(now);
    }

    public static void removeHologram(HologramData data) {
        Long old = LIT.remove(data);
        if (old != null) relight(old);
    }

    public static int getFakeEmission(long packedPos) {
        for (long p : LIT.values()) if (p == packedPos) return LEVEL;
        return 0;
    }

    public static void clear() {
        var positions = new ArrayList<>(LIT.values());
        LIT.clear();
        for (long p : positions) relight(p);
    }

    private static void relight(long packed) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        level.getChunkSource().getLightEngine().checkBlock(BlockPos.of(packed));
    }

    public static void clearNoRelight() {
        LIT.clear();
    }
}
