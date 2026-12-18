package nishio.lazuli_lib.core.registry;
/* Handles registration of shaders and post processors. */

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import nishio.lazuli_lib.internals.*;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LazuliShaderRegistry {
    public static void close(){
        LazuliResourceGenerator.gen();
    }
}
