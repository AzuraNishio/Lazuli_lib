package nishio.lazuli_lib.internals;

import com.google.gson.JsonSyntaxException;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Objects;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class LazuliTrueFramebufferShader implements AutoCloseable {
    public final ResourceProvider resourceFactory;
    public final String name;

    public final Identifier id;
    public float time;
    public float lastTickDelta;
    private Matrix4f projectionMatrix;
    private final int texFilter;

    private static MappableRingBuffer uniformData = null;


    public LazuliTrueFramebufferShader(ResourceManager resourceManager, Identifier id) throws IOException, JsonSyntaxException {
        this.resourceFactory = resourceManager;
        this.time = 0.0F;
        this.lastTickDelta = 0.0F;
        this.name = id.toString();
        this.id = id;
        this.texFilter = 9728;

    }

    public void reload(ResourceManager resourceManager){
//        try {
//            this.program = new EffectInstance(resourceManager, this.id.getPath());
//        } catch (IOException ignored) {
//            ignored.printStackTrace();
//        }
    }

    public void render(float tickDelta, RenderTarget outBuffer) {
        this.render(tickDelta, outBuffer, outBuffer, new Vec2(0,0), new Vec2(1, 0), new Vec2(1, 1), new Vec2(0, 1), false, false);
    }

    public void render(float tickDelta, RenderTarget inBuffer, RenderTarget outBuffer) {
        this.render(tickDelta, inBuffer, outBuffer, new Vec2(0,0), new Vec2(1, 0), new Vec2(1, 1), new Vec2(0, 1), true, false);
    }

    public void render(float tickDelta, RenderTarget inBuffer, RenderTarget outBuffer, boolean viewport) {
        this.render(tickDelta, inBuffer, outBuffer, new Vec2(0,0), new Vec2(1, 0), new Vec2(1, 1), new Vec2(0, 1), true, viewport);
    }

    public void render(float tickDelta, RenderTarget outBuffer,  Vec2 A, Vec2 B, Vec2 C, Vec2 D) {
        this.render(tickDelta, outBuffer, outBuffer, A, B, C, D, false, false);
    }

    public void render(float tickDelta, RenderTarget inBuffer, RenderTarget outBuffer,  Vec2 A, Vec2 B, Vec2 C, Vec2 D) {
        this.render(tickDelta, inBuffer, outBuffer, A, B, C, D, true, false);
    }

    public void render(float tickDelta, RenderTarget inBuffer, RenderTarget outBuffer,  Vec2 A, Vec2 B, Vec2 C, Vec2 D, boolean useDefaultInput, boolean viewport) {
        this.time += tickDelta;
        if(this.time > 20.0F) {
            this.time -= 20.0F;
        }

        int i = 9728;

        int j = this.getTexFilter();
        //inBuffer.setFilterMode(j);
        //outBuffer.setFilterMode(j);

        this.projectionMatrix = (new Matrix4f()).setOrtho(0.0F, (float)outBuffer.width, 0.0F, (float)outBuffer.height, 0.1F, 1000.0F);
        apply(inBuffer, outBuffer, A, B, C, D, false, useDefaultInput, viewport);


        //inBuffer.setFilterMode(9728);
        //outBuffer.setFilterMode(9728);
    }


    public void close() {
        //this.program.close();
    }

    public void apply(RenderTarget in, RenderTarget out, Vec2 A, Vec2 B, Vec2 C, Vec2 D, boolean clear, boolean useIn, boolean viewport){
//        uniformData.rotate();
//        Minecraft minecraft = Minecraft.getInstance();
//
//        GameRenderer gr = minecraft.gameRenderer;
//        PostChain postChain = minecraft.getShaderManager().getPostChain(
//                Identifier.withDefaultNamespace("outline_sky_pre_translucid"),
//                LevelTargetBundle.MAIN_TARGETS
//        );
//
//        if (postChain == null) return;
//
//        var encoder = RenderSystem.getDevice().createCommandEncoder();
//
//        try (GpuBuffer.MappedView view = encoder.mapBuffer(uniformData.currentBuffer(), false, true)) {
//            ByteBuffer data = view.data();
//            data.putFloat(0, progress);
//            data.putFloat(4, effect_decay);
//            data.putFloat(8, rain);
//            data.putFloat(12, love);
//        }
//
//        var pass = postChain.passes.get(0);
//        pass.customUniforms.put("KawaiiInfo", uniformData.currentBuffer());
//
//        FrameGraphBuilder frame = new FrameGraphBuilder();
//        var mainTarget = minecraft.getMainRenderTarget();
//
//        var targets = PostChain.TargetBundle.of(
//                MAIN_TARGET_ID,
//                frame.importExternal("main", mainTarget)
//        );
//
//        postChain.addToFrame(frame, mainTarget.width, mainTarget.height, targets);
//        frame.execute(gr.resourcePool);
    }




    public int getTexFilter() {
        return this.texFilter;
    }
}
