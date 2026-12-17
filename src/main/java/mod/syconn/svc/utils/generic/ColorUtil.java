package mod.syconn.svc.utils.generic;

public class ColorUtil {

    public static int packArgb(int r, int g, int b, int a) {
        var rgb = (a & 0xFF);
        rgb = (rgb << 8) + (r & 0xFF);
        rgb = (rgb << 8) + (g & 0xFF);
        rgb = (rgb << 8) + (b & 0xFF);
        return rgb;
    }
}
