
package nishio.lazuli_lib.core.events;

import net.fabricmc.fabric.api.client.rendering.v1.level.*;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;

import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.core.world_rendering.LazuliRenderContext;
import nishio.lazuli_lib.internals.LazuliRenderEvents.LazuliPostCallback;
import nishio.lazuli_lib.internals.LazuliRenderEvents.LazuliRenderCallback;

import org.joml.Matrix4f;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

public class LazuliRenderEvents {

    private static final List<LazuliRenderCallback> RENDER_CALLBACKS =
            new CopyOnWriteArrayList<>();

    private static final List<LazuliPostCallback> POST_CALLBACKS =
            new CopyOnWriteArrayList<>();

    public static final AtomicReference<Float> time =
            new AtomicReference<>(0f);

    private static Camera camera;
    private static float tickDelta;

    // Captured frame data.
    private static Matrix4f viewMatrix = new Matrix4f();
    private static boolean frameReady = false;

    public static void registerLazuliRenderPhases() {

        LevelExtractionEvents.END_EXTRACTION.register(
                LazuliRenderEvents::extract
        );

        LevelRenderEvents.BEFORE_RENDER_PASS.register(
                LazuliRenderEvents::render
        );

        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(
                LapisRenderer::runRenderCalls
        );

        LevelRenderEvents.END_MAIN.register(
                LazuliRenderEvents::postRender
        );

        LevelRenderEvents.AFTER_RENDER_PASS.register(_ -> LapisRenderer.STAGED_BUFFER_INSTANCE.endFrame());

    }

    private static void extract(LevelExtractionContext context) {
        camera = context.camera();

        DeltaTracker deltaTracker = context.deltaTracker();
        tickDelta = deltaTracker.getGameTimeDeltaPartialTick(false);

        time.updateAndGet(v -> v + deltaTracker.getGameTimeDeltaTicks());

        viewMatrix = new Matrix4f()
                .rotate(camera.rotation())
                .invert();

        frameReady = camera != null;
    }

    private static void render(LevelTerrainRenderContext context) {
        if (!frameReady) {
            return;
        }

        frameReady = false;

        // Set render state to a friendly one
//        LapisRenderer.disableCull();
//        LapisRenderer.enableDepthTest();
//        LapisRenderer.setShaderColor(1f, 1f, 1f, 1f);

        LazuliRenderContext renderContext =
                new LazuliRenderContext(
                        new Matrix4f(viewMatrix),
                        context,
                        tickDelta
                );

        LazuliRenderContext.CTX = renderContext;

        for (LazuliRenderCallback callback : RENDER_CALLBACKS) {
            LapisRenderer.setShaderColor(1f, 1f, 1f, 1f);
            LapisRenderer.disableCull();
            LapisRenderer.enableBlend();
            callback.render(renderContext);
        }

        // This uploads everthing taht was rendererd at once
        LapisRenderer.STAGED_BUFFER_INSTANCE.upload();
    }

    private static void postRender(LevelRenderPassRenderContext context) {
        for (LazuliPostCallback callback : POST_CALLBACKS) {
            //TODO figure post processing later
            //callback.post(null, new Matrix4f(viewMatrix), tickDelta);
        }
    }

    public static void registerRenderCallback(LazuliRenderCallback callback) {
        RENDER_CALLBACKS.add(callback);
    }

    public static void registerPostCallback(LazuliPostCallback callback) {
        POST_CALLBACKS.add(callback);
    }
}
