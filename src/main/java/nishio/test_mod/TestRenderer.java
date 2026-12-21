package nishio.test_mod;
/** Renderer utility for the test mod. */

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.core.miscellaneous.LazuliMathUtils;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.core.world_rendering.LazuliBufferBuilder;
import nishio.lazuli_lib.core.events.LazuliRenderEvents;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.world_rendering.LazuliVertex;
import nishio.lazuli_lib.internals.Lazuli_Lib;

import java.util.Random;

public class TestRenderer {
    static Vec3 head = new Vec3(0, 100, 340);
    static Vec3 dir = new Vec3(0, 0, 1);
    static RenderTarget BUFFER_1;// = new SimpleFramebuffer(2000, 2000, false, false);
    static RenderTarget BUFFER_2;// = new SimpleFramebuffer(2000, 2000, false, false);
    static boolean activeBuffer = true;
    static RenderTarget main;// = new SimpleFramebuffer(128, 128, false, false);
    static boolean beggining = true;
    static float cicle = 0;
    static RenderTarget mainB;
    static RenderTarget outB;

    private static final Random RANDOM   = new Random();
    public static void register(){
        LazuliClock.Cronometer cronometer = LazuliClock.newCronometer();


        LazuliRenderEvents.registerPostCallback((context, viewProjectionMatrix, tickDelta) -> {
            TestModShaders.RED_FRAMEBUFFER_SHADER.renderToScreen();
        });


        LazuliRenderEvents.registerRenderCallback((context) -> {
            LazuliBufferBuilder bb =  context.getLazuliBB(PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
            bb.setCamera(context.camera());

            LapisRenderer.setShader(TestModShaders.RIPPLES_GEOMETRY_SHADER);
            //LapisRenderer.setShader(GameRenderer.getPositionColorProgram());


            LazuliVertex v1 = new LazuliVertex().pos(-1, 100, 0).color(0f, 0f, 0f, 1f);
            LazuliVertex v2 = new LazuliVertex().pos(-1, 100, 1).color(0f, 1f, 0f, 1f);
            LazuliVertex v3 = new LazuliVertex().pos(1, 100, 1).color(1f, 1f, 0f, 1f);
            LazuliVertex v4 = new LazuliVertex().pos(1, 100, 0).color(1f, 0f, 0f, 1f);

            bb.addVertex(v1).addVertex(v2).addVertex(v3).addVertex(v4);

            bb.draw();


        });
    }



    private static Vec3 randomDir() {
        double angle = RANDOM.nextDouble() * Math.PI * 2.0;
        return new Vec3(Math.cos(angle), 0, Math.sin(angle)).normalize();
    }


}
