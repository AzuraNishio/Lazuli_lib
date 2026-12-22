package nishio.lazuli_lib.core.world_rendering;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderPassRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.core.shaders.LazuliShader;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public record LazuliRenderContext(Matrix4f viewProjMatrix, LevelTerrainRenderContext context, float tickDelta) {
    public static LazuliRenderContext CTX = null;

    public Camera camera() {
        return context.gameRenderer().mainCamera();
    }

    public LazuliRenderContext getInstance(){
        return CTX;
    }

    public Matrix4f getWorldRenderMatrix(){
        Matrix4f matrix = new Matrix4f();

        return matrix;
    }

    public LazuliBufferBuilder getLazuliBB(
            PrimitiveTopology drawMode,
            LazuliShader shader
    ) {
        return new LazuliBufferBuilder(
                drawMode,
                shader.vertexFormat,
                Transform3D.ZERO,
                camera(),
                getWorldRenderMatrix(),
                shader
        );
    }
}
