package nishio.lazuli_lib.internals;
/** Registry for custom post processing pipelines. */

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceProvider;

public class LazuliPostProcessingRegistry {

    @FunctionalInterface
    public interface LazuliPostProcessingCallback {
        void register(Minecraft client, ResourceProvider factory);
    }

    private static final List<LazuliPostProcessingCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    public static void register(LazuliPostProcessingCallback callback) {
        CALLBACKS.add(callback);
    }

    public static void runCallbacks(Minecraft client, ResourceProvider factory) {
        for (LazuliPostProcessingCallback callback : CALLBACKS) {
            callback.register(client, factory);
        }
    }
}
