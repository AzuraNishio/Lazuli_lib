package nishio.lazuli_lib.core.world_rendering;
/** Convenience wrappers around RenderSystem. */

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTranslucentRenderContext;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.shaders.LazuliShader;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LapisRenderer {
    static boolean blend = false;
    static boolean cull = false;
    static Map<Integer, Identifier> textures = new HashMap<>();
    static LazuliShader currentShader = null;
    static float shaderR = 1f, shaderG = 1f, shaderB = 1f, shaderA = 1f;
    public static final StagedVertexBuffer STAGED_BUFFER_INSTANCE = new StagedVertexBuffer(() -> "Lazuli Buffer", RenderType.BIG_BUFFER_SIZE);
    private static List<BufferRenderCall> renderCalls = new ArrayList<>();
    private static StagedVertexBuffer.Draw currentDraw;

    record BufferRenderCall(
            StagedVertexBuffer.Draw draw,
            boolean blend,
            boolean cull,
            Map<Integer, Identifier> textures,
            LazuliShader shader,
            float shaderR,
            float shaderG,
            float shaderB,
            float shaderA
    ){
        
    }     
    
    
    public static void setCurrentShader(LazuliShader shader) {currentShader = shader;}

    public static void setShaderTexture(int slot, Identifier texture) {
        textures.put(slot, texture);
    }

    public static void enableBlend() {
        blend = true;
    }
    public static void disableBlend() {
        blend = false;
    }

    //overloaded method
    public static void setShaderColor(float r, float g, float b, float a) {shaderR = r; shaderG = g; shaderB = b; shaderA = a;}

    public static void disableCull() {
        cull = false;
    }

    public static void enableCull() {
        cull = true;
    }

    public static void assertOnRenderThread() {}

    public static void cleanupRenderSystem() {
        LazuliGeometryBuilder.disableLongRangeClamping();
        LapisRenderer.disableBlend();
        LapisRenderer.setShaderColor(1f,1f,1f,1f);
        //LapisRenderer.setShader(GameRenderer::getPositionColorShader);
    }

    public static void enableLongRangeClamping(){
        LazuliGeometryBuilder.enableLongRangeClamping();
    }

    public static void disableLongRangeClamping(){
        LazuliGeometryBuilder.disableLongRangeClamping();
    }

    public static void setLongRangeClamping(boolean bol){
        LazuliGeometryBuilder.setLongRangeClamping(bol);
    }


    public static VertexConsumer getVertexConsumer(PrimitiveTopology drawMode, VertexFormat vertexFormat) {
        currentDraw = STAGED_BUFFER_INSTANCE.appendDraw(vertexFormat, drawMode, drawMode == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);
        return STAGED_BUFFER_INSTANCE.getVertexBuilder(currentDraw);
    }

    public static void renderCurrentBuffer() {
        renderCalls.add(new BufferRenderCall(
                currentDraw,
                blend,
                cull,
                new HashMap<>(textures),
                currentShader,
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
                // the pipeline is only really used here!
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(call.shader.getProgram(), renderPass.activeSubpass()));

                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", dynamicTransforms);

                // Bind texture if applicable:
                // Sampler0 is used for texture inputs in vertices
                // renderPass.setUniform("Sampler0", draw.textureSetup.texure0(), draw.textureSetup.sampler0());

                renderPass.setVertexBuffer(0, info.vertexBuffer().slice());
                renderPass.setIndexBuffer(info.indexBuffer(), info.indexType());

                // The base vertex is the starting index when we copied the data into the vertex buffer divided by vertex size
                renderPass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
            } finally {
                renderPass.popDebugGroup();
            }
        }

        renderCalls.clear();
    }
}