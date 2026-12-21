package nishio.lazuli_lib.core.tools;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import nishio.lazuli_lib.internals.LazuliLog;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;
import org.lwjgl.opengl.GL43;
import org.lwjgl.opengl.GLDebugMessageCallback;

public class LazuliShaderDevTools {
    private static boolean wasFocused = true;
    public static boolean doFastReload = false;
    public static void enableFastShaderReloading(){
        doFastReload = true;
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            ClientTickEvents.START_CLIENT_TICK.register(t -> {

                if (Minecraft.getInstance().isWindowActive() && !wasFocused) {
                    if (Minecraft.getInstance().level != null){
                        LazuliResourceGenerator.reload();
                    }
                }
                wasFocused = Minecraft.getInstance().isWindowActive();
            });
        }
    }

    public static void enableGlCompilerErrorMessages(){
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            //TODO figure this out
//            GL43.glDebugMessageCallback((source, type, id, severity, length, message, userParam) -> {
//                if (type == GL43.GL_DEBUG_TYPE_ERROR) {
//                    String msg = GLDebugMessageCallback.getMessage(length, message);
//                    if (Minecraft.getInstance().player != null) {
//                        //TODO check if this works the same
//                        Minecraft.getInstance().player.sendSystemMessage(Component.nullToEmpty("§eShader compilation error: §c".concat(msg)));
//                    } else {
//                        LazuliLog.Shaders.error("Shader compilation error: ".concat(msg));
//                    }
//                }
//            }, 0L);
        });
    }
}
