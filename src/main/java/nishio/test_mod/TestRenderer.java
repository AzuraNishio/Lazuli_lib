package nishio.test_mod;
/** Renderer utility for the test mod. */

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.core.world_rendering.LazuliBufferBuilder;
import nishio.lazuli_lib.core.events.LazuliRenderEvents;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.world_rendering.LazuliVertex;
import nishio.lazuli_lib.core.world_rendering.Transform3D;
import org.joml.Quaternionf;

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


        LazuliRenderEvents.registerRenderCallback((context) -> {
            LazuliBufferBuilder bb =  context.getLazuliBB(PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
            bb.setCamera(context.camera());

            LapisRenderer.setCurrentShader(TestModShaders.TEST);
            //LapisRenderer.setShader(GameRenderer.getPositionColorProgram());


            // Displace all render space by 0, 80, 0
            bb.setRenderSpace(new Transform3D(new Vec3(0, 87, 0), new Quaternionf()));
            // Tilt render space to render the cube rotated
            bb.getRenderSpace().rotateAroundZ(LazuliClock.lerpedSeconds() * 30);
            bb.getRenderSpace().rotateAroundX(LazuliClock.lerpedSeconds() * 20);
            bb.getRenderSpace().rotateAroundY(LazuliClock.lerpedSeconds() * 45);

            for (int i = 0; i < 4; i++) {
                double size = 2 + (i * 0.25);

                // Create 4 vertices for the bottom face
                LazuliVertex v1b = new LazuliVertex().pos(-size,-size,-size).color(0f, 0f, 0f, 1f - 0.25f * i);
                LazuliVertex v2b = new LazuliVertex().pos( size,-size,-size).color(0f, 1f, 0f, 1f - 0.25f * i);
                LazuliVertex v3b = new LazuliVertex().pos( size,-size, size).color(0f, 1f, 1f, 1f - 0.25f * i);
                LazuliVertex v4b = new LazuliVertex().pos(-size,-size, size).color(0f, 0f, 1f, 1f - 0.25f * i);

                // Create another 4 vertices for the bottom face
                LazuliVertex v1t = new LazuliVertex().pos(-size, size,-size).color(1f, 0f, 0f, 1f - 0.25f * i);
                LazuliVertex v2t = new LazuliVertex().pos( size, size,-size).color(1f, 1f, 0f, 1f - 0.25f * i);
                LazuliVertex v3t = new LazuliVertex().pos( size, size, size).color(1f, 1f, 1f, 1f - 0.25f * i);
                LazuliVertex v4t = new LazuliVertex().pos(-size, size, size).color(1f, 0f, 1f, 1f - 0.25f * i);

                // Add all 6 faces
                bb.addVertex(v1t).addVertex(v2t).addVertex(v3t).addVertex(v4t); // y+ face
                bb.addVertex(v1b).addVertex(v2b).addVertex(v3b).addVertex(v4b); // y- face

                bb.addVertex(v2b).addVertex(v2t).addVertex(v3t).addVertex(v3b); // x+ face
                bb.addVertex(v1b).addVertex(v1t).addVertex(v4t).addVertex(v4b); // x- face

                bb.addVertex(v1b).addVertex(v2b).addVertex(v2t).addVertex(v1t); // z+ face
                bb.addVertex(v3b).addVertex(v4b).addVertex(v4t).addVertex(v3t); // z- face}
            }
            // Render BufferBuilder
            bb.draw();

        });
    }



    private static Vec3 randomDir() {
        double angle = RANDOM.nextDouble() * Math.PI * 2.0;
        return new Vec3(Math.cos(angle), 0, Math.sin(angle)).normalize();
    }


}
