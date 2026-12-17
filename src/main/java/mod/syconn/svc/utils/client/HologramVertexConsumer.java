package mod.syconn.svc.utils.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.NotNull;

public class HologramVertexConsumer implements VertexConsumer {

    private final VertexConsumer delegate;

    public HologramVertexConsumer(VertexConsumer delegate) {
        this.delegate = delegate;
    }

    //? if 1.20.1 {
    @Override
    public @NotNull VertexConsumer vertex(double x, double y, double z) {
        return delegate.vertex(x, y, z);
    }

    @Override
    public @NotNull VertexConsumer color(int r, int g, int b, int a) {
        float tintR = 0.05f, tintG = 0.2f, tintB = 0.4f;
        r = (int)(r * tintR);
        g = (int)(g * tintG);
        b = (int)(b * tintB);
        a = Math.min(a, 127);
        return delegate.color(r, g, b, a);
    }

    @Override
    public @NotNull VertexConsumer uv(float u, float v) {
        return delegate.uv(u, v);
    }

    @Override
    public @NotNull VertexConsumer overlayCoords(int u, int v) {
        return delegate.overlayCoords(u, v);
    }

    @Override
    public @NotNull VertexConsumer uv2(int u, int v) {
        return delegate.uv2(u, v);
    }

    @Override
    public @NotNull VertexConsumer normal(float x, float y, float z) {
        return delegate.normal(x, y, z);
    }

    @Override
    public void endVertex() {
        delegate.endVertex();
    }

    @Override
    public void defaultColor(int r, int g, int b, int a) {
        delegate.defaultColor(r, g, b, a);
    }

    @Override
    public void unsetDefaultColor() {
        delegate.unsetDefaultColor();
    }
    //? } else {
    /*@Override
    public @NotNull VertexConsumer addVertex(float x, float y, float z) {
        this.delegate.addVertex(x, y, z);
        return this;
    }

    @Override
    public @NotNull VertexConsumer setColor(int r, int g, int b, int a) {
        float tintR = 0.05F;
        float tintG = 0.2F;
        float tintB = 0.4F;

        r = (int)(r * tintR);
        g = (int)(g * tintG);
        b = (int)(b * tintB);
        a = Math.min(a, 127);

        delegate.setColor(r, g, b, a);
        return this;
    }

    @Override
    public @NotNull VertexConsumer setUv(float u, float v) {
        delegate.setUv(u, v);
        return this;
    }

    @Override
    public @NotNull VertexConsumer setUv1(int u, int v) {
        return this.delegate.setUv1(u, v);
    }

    @Override
    public @NotNull VertexConsumer setUv2(int u, int v) {
        return this.delegate.setUv2(u, v);
    }

    @Override
    public @NotNull VertexConsumer setOverlay(int overlay) {
        delegate.setOverlay(overlay);
        return this;
    }

    @Override
    public @NotNull VertexConsumer setLight(int light) {
        delegate.setLight(light);
        return this;
    }

    @Override
    public @NotNull VertexConsumer setNormal(float x, float y, float z) {
        delegate.setNormal(x, y, z);
        return this;
    }
    *///? }
}
