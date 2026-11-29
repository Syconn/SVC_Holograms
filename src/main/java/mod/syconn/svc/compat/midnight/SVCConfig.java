package mod.syconn.svc.compat.midnight;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.util.FastColor;

import java.util.ArrayList;
import java.util.List;

public class SVCConfig extends MidnightConfig {

    private static final String SVC = "svc_holograms";
    public enum UploadMode {
        ALL, WHITELIST, BLACKLIST, OPERATORS, NONE
    }

    //Client
    @Entry(category = SVC, name = "Play Static Hologram Sounds")
    public static boolean staticHologramSoundsOn = true;

    @Entry(category = SVC, name = "Show Scan Lines")
    public static boolean showScanLines = true;

    @Entry(category = SVC, name = "Show Holographic Effect")
    public static boolean showHolographicEffect = true;

    @Entry(category = SVC, name = "Flickering Hologram")
    public static boolean flickeringHologram = true;

    @Entry(category = SVC, name = "Flickering Occurrence", isSlider = true, min = 1, max = 250)
    @Condition(requiredOption = "flickeringHologram")
    public static int flickerOccurrence = 30;

    @Entry(category = SVC, name = "Tint Hologram")
    public static boolean tintHologram = true;

    @Entry(category = SVC, isColor = true, name = "Holographic Tint Coloring")
    @Condition(requiredOption = "tintHologram")
    public static String holographicColoring = String.format("#%06X", FastColor.ARGB32.color(255, 0, 148, 255) & 0xFFFFFF);

    // Server
    @Server
    @Entry(category = SVC, name = "Allowed Upload Mode")
    public static UploadMode uploadMode = UploadMode.OPERATORS;

    @Server
    @Entry(category = SVC, name = "Whitelist")
    public static List<String> whitelist = new ArrayList<>();

    @Server
    @Entry(category = SVC, name = "Blacklist")
    public static List<String> blacklist = new ArrayList<>();
}
