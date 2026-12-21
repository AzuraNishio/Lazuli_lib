package nishio.lazuli_lib.core.post_processing;
/** Utility for toggling zoom mechanics. */

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

public class LazuliZoom {
    /** Current zoom multiplier (e.g. 0.25 for 4× zoom) */
    private static double zoomFactor = 1.0;

    /** Are we currently zoom‑mode on? */
    private static boolean zooming = false;

    /** Sensitivity before zoom so we can restore it */
    private static double oldSensitivity = 0.0;

    /**
     * Toggle zoom on/off.  Uses the last set zoomFactor.
     * On enter: stores old sensitivity and applies zoomFactor.
     * On exit: restores original sensitivity.
     */
    public static void toggleZoom() {
        Minecraft client = Minecraft.getInstance();
        OptionInstance<Double> sensOpt = client.options.sensitivity();

        if (!zooming) {
            // Entering zoom
            oldSensitivity = sensOpt.get();
            sensOpt.set(oldSensitivity / (zoomFactor*2));
        } else {
            // Exiting zoom
            sensOpt.set(oldSensitivity);
        }

        zooming = !zooming;
    }

   public static void startZoom (){
        if (!zooming){
            toggleZoom();
        }
   }

    public static void stopZoom (){
        if (zooming){
            toggleZoom();
        }
    }

    public static void setZoom(double factor) {
        zoomFactor = factor;
    }

    public static boolean isZooming() {
        return zooming;
    }

    public static double getZoomFactor() {
        return 1.0 / zoomFactor;
    }
}
