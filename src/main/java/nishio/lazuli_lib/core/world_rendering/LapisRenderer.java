package nishio.lazuli_lib.core.world_rendering;
/** Convenience wrappers around RenderSystem. */

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTranslucentRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.core.shaders.LazuliShader;
import nishio.lazuli_lib.internals.Lazuli_Lib;
import nishio.lazuli_lib.internals.Lazuli_Lib_Client;
import org.joml.*;
import org.jspecify.annotations.NonNull;
import org.lwjgl.util.spvc.SpvcCombinedImageSampler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LapisRenderer {
    private static final TextureHandle DEFAULT_TEXTURE = Minecraft.getInstance().getTextureManager().getTexture(Lazuli_Lib.id("shaders/missing_texture.png"));
    static boolean cull = false;
    static boolean depth_test = true;
    static Map<String, TextureHandle> textures = new HashMap<>();
    static Map<String, Object> uniforms = new HashMap<>();
    static float shaderR = 1f, shaderG = 1f, shaderB = 1f, shaderA = 1f;
    public static final StagedVertexBuffer STAGED_BUFFER_INSTANCE = new StagedVertexBuffer(() -> "Lazuli Buffer", RenderType.BIG_BUFFER_SIZE);
    private static List<BufferRenderCall> renderCalls = new ArrayList<>();
    private static StagedVertexBuffer.Draw currentDraw;

    public record FixedRenderState(
            boolean cull,
            boolean depth_test
    ){
        @Override
        public @NonNull String toString() {
            return "".concat(cull? "cull_" : "").concat(depth_test? "depthtest_" : "");
        }
    }

    record BufferRenderCall(
            StagedVertexBuffer.Draw draw,
            FixedRenderState state,
            Map<String, Object> uniforms,
            Map<String, TextureHandle> textures,
            LazuliShader shader,
            float shaderR,
            float shaderG,
            float shaderB,
            float shaderA
    ){ }

    // Render state setters
    public static void setShaderTexture(String sampler, Identifier textureId) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(textureId);

        textures.put(sampler, texture);
    }

    public static void setShaderColor(float r, float g, float b, float a) {shaderR = r; shaderG = g; shaderB = b; shaderA = a;}
    public static void setShaderColor(double r, double g, double b, double a) {shaderR = (float) r; shaderG = (float) g; shaderB = (float) b; shaderA = (float) a;}

    public static void enableCull() {
        cull = true;
    }
    public static void disableCull() {
        cull = false;
    }

    public static void enableDepthTest() {
        depth_test = true;
    }
    public static void disableDepthTest() {
        depth_test = false;
    }

    public static void cleanupRenderSystem() {
        LapisRenderer.setShaderColor(1f,1f,1f,1f);
        LapisRenderer.enableDepthTest();
        LapisRenderer.disableCull();
        uniforms.clear();
        textures.clear();
    }

    public static void setUniform(String name, float value) {uniforms.put(name, value);}
    public static void setUniform(String name, double value) {uniforms.put(name, (float) value);}
    public static void setUniform(String name, int value) {uniforms.put(name, value);}
    public static void setUniform(String name, Matrix4f value) {uniforms.put(name, value);}
    public static void setUniform(String name, Vector4f value) {uniforms.put(name, value);}
    public static void setUniform(String name, float a, float b, float c, float d) {uniforms.put(name, new Vector4f(a, b, c, d));}
    public static void setUniform(String name, double a, double b, double c, double d) {uniforms.put(name, new Vector4f((float) a, (float) b, (float) c, (float) d));}
    public static void setUniform(String name, Vector3f value) {uniforms.put(name, value);}
    public static void setUniform(String name, Vec3 value) {uniforms.put(name, value.toVector3f());}
    public static void setUniform(String name, float a, float b, float c) {uniforms.put(name, new Vector3f(a, b, c));}
    public static void setUniform(String name, double a, double b, double c) {uniforms.put(name, new Vector3f((float) a, (float) b, (float) c));}
    public static void setUniform(String name, Vector2f value) {uniforms.put(name, value);}
    public static void setUniform(String name, float a, float b) {uniforms.put(name, new Vector2f(a, b));}
    public static void setUniform(String name, double a, double b) {uniforms.put(name, new Vector2f((float) a, (float) b));}

    public static FixedRenderState getRenderState(){
        return new FixedRenderState(
                cull,
                depth_test
        );
    }


    public static VertexConsumer getVertexConsumer(PrimitiveTopology drawMode, VertexFormat vertexFormat) {
        currentDraw = STAGED_BUFFER_INSTANCE.appendDraw(vertexFormat, drawMode, drawMode == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);
        return STAGED_BUFFER_INSTANCE.getVertexBuilder(currentDraw);
    }

    public static void renderCurrentBuffer(LazuliBufferBuilder bb) {
        renderCalls.add(new BufferRenderCall(
                currentDraw,
                getRenderState(),
                new HashMap<>(uniforms),
                new HashMap<>(textures),
                bb.shader,
                shaderR,
                shaderG,
                shaderB,
                shaderA
        ));
    }

    public static void runRenderCalls(LevelTranslucentRenderContext context){
        if (context.oitStage() != null) {
            return;
        }

        if (renderCalls.isEmpty()) {
            return;
        }

        for (BufferRenderCall call : renderCalls) {
            StagedVertexBuffer.ExecuteInfo info = STAGED_BUFFER_INSTANCE.getExecuteInfo(call.draw);

            if (info == null) {
                continue;
            }

            RenderPass renderPass = context.renderPass();
            GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
                    .writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(call.shaderR, call.shaderG, call.shaderB, call.shaderA), new Vector3f(), new Matrix4f());

            renderPass.pushDebugGroup(() -> "LazuliLib render call");
            try {

                RenderPipeline pipeline = call.shader.getProgram(call.state);
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, renderPass.activeSubpass()));

                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", dynamicTransforms);

                if (call.shader.hasUniforms()) {
                    renderPass.setUniform("LazuliCustomUniforms", call.shader.writeUniforms(call.uniforms));
                }

                for (String sampler : call.shader.getSamplers()) {
                    var texture = call.textures.getOrDefault(sampler, DEFAULT_TEXTURE);
                    renderPass.setUniform(sampler, texture.textureView(), texture.sampler());
                }
                renderPass.setVertexBuffer(0, info.vertexBuffer().slice());
                renderPass.setIndexBuffer(info.indexBuffer(), info.indexType());


                // The base vertex is the starting index when we copied the data into the vertex buffer divided by vertex size
                renderPass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);

            } finally {
                call.shader.closeUniforms();
                renderPass.popDebugGroup();
            }
        }

        renderCalls.clear();
    }
}