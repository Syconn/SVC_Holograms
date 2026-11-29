package mod.syconn.svc.utils.generic;

import net.minecraft.util.Mth;

public class ColorUtil {

    public static int packArgb(int r, int g, int b, int a) {
        var rgb = (a & 0xFF);
        rgb = (rgb << 8) + (r & 0xFF);
        rgb = (rgb << 8) + (g & 0xFF);
        rgb = (rgb << 8) + (b & 0xFF);
        return rgb;
    }

    public static int packFloatRgb(final float r, final float g, final float b) {
        return packFloatArgb(r, g, b, 0);
    }

    public static int packFloatArgb(final float r, final float g, final float b, final float a) {
        return packArgb((int)(r * 255), (int)(g * 255), (int)(b * 255), (int)(a * 255));
    }

    public static int hsvToRgbInt(final float hue, final float saturation, final float value) {
        final var normalizedHue = (hue - (float)Math.floor(hue));
        final var h = (int)(normalizedHue * 6);
        final var f = normalizedHue * 6 - h;
        final var p = value * (1 - saturation);
        final var q = value * (1 - f * saturation);
        final var t = value * (1 - (1 - f) * saturation);

        return switch (h) {
            case 0 -> packFloatRgb(value, t, p);
            case 1 -> packFloatRgb(q, value, p);
            case 2 -> packFloatRgb(p, value, t);
            case 3 -> packFloatRgb(p, q, value);
            case 4 -> packFloatRgb(t, p, value);
            case 5 -> packFloatRgb(value, p, q);
            default -> 0;
        };
    }

    public static float hsvGetH(int color) {
        return ((color & 0xFF0000) >> 16) / 255f;
    }

    public static float hsvGetS(int color) {
        return ((color & 0xFF00) >> 8) / 255f;
    }

    public static float hsvGetV(int color) {
        return (color & 0xFF) / 255f;
    }

    public static float getValue(double layer, double target) {
        return (float) Mth.lerp(AnimationUtil.outCubic((float)(layer / 75)), 1, target);
    }
}
