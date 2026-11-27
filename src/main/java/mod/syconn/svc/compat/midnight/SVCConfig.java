package mod.syconn.svc.compat.midnight;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.util.FastColor;

public class SVCConfig extends MidnightConfig {

    public static final String SVC = "svc_holograms";

    @Entry(category = SVC, name = "Play Static Hologram Sounds")
    public static boolean staticHologramSoundsOn = true;

    @Entry(category = SVC, name = "Show Scan Lines")
    public static boolean showScanLines = true;

    @Entry(category = SVC, name = "Show Holographic Effect")
    public static boolean showHolographicEffect = true;

    @Entry(category = SVC, name = "Flickering Hologram")
    public static boolean flickeringHologram = true;

    @Entry(category = SVC, name = "Tint Hologram")
    public static boolean tintHologram = true;

    @Entry(category = SVC, isColor = true)
    @Condition(requiredOption = "tintHologram")
    public static String holographicColoring = String.format("#%08X", FastColor.ARGB32.color(255, 0, 148, 255));
}
