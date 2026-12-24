package nishio.test_mod;
/** Renderer utility for the test mod. */

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.UniformType;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.core.shaders.LazuliDefaultShaders;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.core.world_rendering.LazuliBufferBuilder;
import nishio.lazuli_lib.core.events.LazuliRenderEvents;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.world_rendering.LazuliVertex;
import nishio.lazuli_lib.core.world_rendering.Transform3D;
import nishio.lazuli_lib.internals.Lazuli_Lib;
import org.joml.Quaternionf;

import java.nio.ByteBuffer;
import java.util.*;

import static net.minecraft.client.renderer.PostChain.MAIN_TARGET_ID;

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
    private static PostChain postChain;

    public static void register(){
        LazuliClock.Cronometer cronometer = LazuliClock.newCronometer();


        LazuliRenderEvents.registerRenderCallback((context) -> {
            LazuliBufferBuilder bb =  context.getLazuliBB(PrimitiveTopology.QUADS, LazuliDefaultShaders.POSITION_COLOR);
            bb.setCamera(context.camera());

            //LapisRenderer.setUniform("test", Math.sin(LazuliClock.lerpedSeconds()));

            // Displace all render space by 0, 80, 0
            bb.setRenderSpace(new Transform3D(new Vec3(0, 87, 0), new Quaternionf()));
            // Tilt render space to render the cube rotated
            bb.getRenderSpace().rotateAroundZ(LazuliClock.lerpedSeconds() * 30);
            bb.getRenderSpace().rotateAroundX(LazuliClock.lerpedSeconds() * 20);
            bb.getRenderSpace().rotateAroundY(LazuliClock.lerpedSeconds() * 45);

            for (int i = 0; i < 4; i++) {
                double size = 1.5 + (i * 0.25);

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

                bb.drawAndReset();

            }
            // Render BufferBuilder

        });

        LazuliRenderEvents.registerRenderCallback((context) -> {
            LazuliBufferBuilder bb =  context.getLazuliBB(PrimitiveTopology.QUADS, LazuliDefaultShaders.WIREFRAME);
            bb.setCamera(context.camera());

            LapisRenderer.setShaderColor(1.0, 0.5, 0.0, 1.0);

            bb.setRenderSpace(new Transform3D(new Vec3(0, 80, 0), new Quaternionf()));
            // Tilt render space to render the cube rotated
            bb.getRenderSpace().rotateAroundZ(LazuliClock.lerpedSeconds() * -30);
            bb.getRenderSpace().rotateAroundX(LazuliClock.lerpedSeconds() * 20);
            bb.getRenderSpace().rotateAroundY(LazuliClock.lerpedSeconds() * -35);

            for (int i = 0; i < 1; i++) {
                double size = 1;

                // Create 4 vertices for the bottom face
                LazuliVertex v1b = new LazuliVertex().pos(-size,-size,-size).uv(0f,0f);
                LazuliVertex v2b = new LazuliVertex().pos( size,-size,-size).uv(1f,0f);
                LazuliVertex v3b = new LazuliVertex().pos( size,-size, size).uv(1f,1f);
                LazuliVertex v4b = new LazuliVertex().pos(-size,-size, size).uv(0f,1f);

                // Create another 4 vertices for the bottom face
                LazuliVertex v1t = new LazuliVertex().pos(-size, size,-size).uv(1f,0f);
                LazuliVertex v2t = new LazuliVertex().pos( size, size,-size).uv(1f,1f);
                LazuliVertex v3t = new LazuliVertex().pos( size, size, size).uv(0f,1f);
                LazuliVertex v4t = new LazuliVertex().pos(-size, size, size).uv(0f,0f);

                // Add all 6 faces
                bb.addVertex(v1t).addVertex(v2t).addVertex(v3t).addVertex(v4t); // y+ face
                bb.addVertex(v1b).addVertex(v2b).addVertex(v3b).addVertex(v4b); // y- face

                bb.addVertex(v2b).addVertex(v2t).addVertex(v3t).addVertex(v3b); // x+ face
                bb.addVertex(v1b).addVertex(v1t).addVertex(v4t).addVertex(v4b); // x- face

                bb.addVertex(v1b).addVertex(v2b).addVertex(v2t).addVertex(v1t); // z+ face
                bb.addVertex(v3b).addVertex(v4b).addVertex(v4t).addVertex(v3t); // z- face}

                bb.drawAndReset();

            }
            // Render BufferBuilder

        });

        LazuliRenderEvents.registerRenderCallback((context) -> {
            LazuliBufferBuilder bb =  context.getLazuliBB(PrimitiveTopology.QUADS, LazuliDefaultShaders.POSITION_TEXTURE);
            bb.setCamera(context.camera());

            LapisRenderer.setShaderColor(1.0, 0.8, 0.7, 1.0);

            bb.setRenderSpace(new Transform3D(new Vec3(0, 73, 0), new Quaternionf()));
            // Tilt render space to render the cube rotated
            bb.getRenderSpace().rotateAroundZ(LazuliClock.lerpedSeconds() * -30);
            bb.getRenderSpace().rotateAroundX(LazuliClock.lerpedSeconds() * 20);
            bb.getRenderSpace().rotateAroundY(LazuliClock.lerpedSeconds() * -35);

            for (int i = 0; i < 1; i++) {
                double size = 1;

                // Create 4 vertices for the bottom face
                LazuliVertex v1b = new LazuliVertex().pos(-size,-size,-size).uv(0f,0f);
                LazuliVertex v2b = new LazuliVertex().pos( size,-size,-size).uv(1f,0f);
                LazuliVertex v3b = new LazuliVertex().pos( size,-size, size).uv(1f,1f);
                LazuliVertex v4b = new LazuliVertex().pos(-size,-size, size).uv(0f,1f);

                // Create another 4 vertices for the bottom face
                LazuliVertex v1t = new LazuliVertex().pos(-size, size,-size).uv(1f,0f);
                LazuliVertex v2t = new LazuliVertex().pos( size, size,-size).uv(1f,1f);
                LazuliVertex v3t = new LazuliVertex().pos( size, size, size).uv(0f,1f);
                LazuliVertex v4t = new LazuliVertex().pos(-size, size, size).uv(0f,0f);

                // Add all 6 faces
                bb.addVertex(v1t).addVertex(v2t).addVertex(v3t).addVertex(v4t); // y+ face
                bb.addVertex(v1b).addVertex(v2b).addVertex(v3b).addVertex(v4b); // y- face

                bb.addVertex(v2b).addVertex(v2t).addVertex(v3t).addVertex(v3b); // x+ face
                bb.addVertex(v1b).addVertex(v1t).addVertex(v4t).addVertex(v4b); // x- face

                bb.addVertex(v1b).addVertex(v2b).addVertex(v2t).addVertex(v1t); // z+ face
                bb.addVertex(v3b).addVertex(v4b).addVertex(v4t).addVertex(v3t); // z- face}

                bb.drawAndReset();

            }
            // Render BufferBuilder

        });


        LazuliRenderEvents.registerRenderCallback((context) -> {
            LazuliBufferBuilder bb =  context.getLazuliBB(PrimitiveTopology.QUADS, LazuliDefaultShaders.POSITION_TEXTURE);
            bb.setCamera(context.camera());

            LapisRenderer.setShaderColor(1.0, 1.0, 1.0, 1.0);
            LapisRenderer.setShaderTexture("Texture", Lazuli_Lib.id("icon.png"))
            ;
            bb.setRenderSpace(new Transform3D(new Vec3(0, 66, 0), new Quaternionf()));
            // Tilt render space to render the cube rotated
            bb.getRenderSpace().rotateAroundZ(LazuliClock.lerpedSeconds() * -30);
            bb.getRenderSpace().rotateAroundX(LazuliClock.lerpedSeconds() * 20);
            bb.getRenderSpace().rotateAroundY(LazuliClock.lerpedSeconds() * -35);

            for (int i = 0; i < 1; i++) {
                double size = 1;

                // Create 4 vertices for the bottom face
                LazuliVertex v1b = new LazuliVertex().pos(-size,-size,-size).uv(0f,0f);
                LazuliVertex v2b = new LazuliVertex().pos( size,-size,-size).uv(1f,0f);
                LazuliVertex v3b = new LazuliVertex().pos( size,-size, size).uv(1f,1f);
                LazuliVertex v4b = new LazuliVertex().pos(-size,-size, size).uv(0f,1f);

                // Create another 4 vertices for the bottom face
                LazuliVertex v1t = new LazuliVertex().pos(-size, size,-size).uv(1f,0f);
                LazuliVertex v2t = new LazuliVertex().pos( size, size,-size).uv(1f,1f);
                LazuliVertex v3t = new LazuliVertex().pos( size, size, size).uv(0f,1f);
                LazuliVertex v4t = new LazuliVertex().pos(-size, size, size).uv(0f,0f);

                // Add all 6 faces
                bb.addVertex(v1t).addVertex(v2t).addVertex(v3t).addVertex(v4t); // y+ face
                bb.addVertex(v1b).addVertex(v2b).addVertex(v3b).addVertex(v4b); // y- face

                bb.addVertex(v2b).addVertex(v2t).addVertex(v3t).addVertex(v3b); // x+ face
                bb.addVertex(v1b).addVertex(v1t).addVertex(v4t).addVertex(v4b); // x- face

                bb.addVertex(v1b).addVertex(v2b).addVertex(v2t).addVertex(v1t); // z+ face
                bb.addVertex(v3b).addVertex(v4b).addVertex(v4t).addVertex(v3t); // z- face}

                bb.drawAndReset();

            }
            // Render BufferBuilder

        });

        LevelRenderEvents.END_MAIN.register((a) -> {

            a.renderPass().close();


            TestModShaders.TEST_PASS.uniforms.put("flash", (float) Math.sin(LazuliClock.lerpedSeconds() * 6.0) + 1f);

            TestModShaders.TEST_PASS.render();
        });
    }


    private static Vec3 randomDir() {
        double angle = RANDOM.nextDouble() * Math.PI * 2.0;
        return new Vec3(Math.cos(angle), 0, Math.sin(angle)).normalize();
    }


}
