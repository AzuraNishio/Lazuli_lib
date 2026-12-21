package nishio.lazuli_lib.core.shaders;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.internals.AbstractUniformTemp;
import nishio.lazuli_lib.internals.LazuliShaderTop;
import nishio.lazuli_lib.internals.LazulidefaultUniforms;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

import java.util.*;

public class LazuliShader extends LazuliShaderTop<LazuliShader> {
    private LazuliBlendMode blendMode = LazuliBlendMode.DEFAULT;
    private RenderPipeline program;

    public LazuliShader setBlendMode(LazuliBlendMode blendMode) {
        this.blendMode = blendMode;
        return this;
    }

    public LazuliShader(String namespace, String jsonPath, String fragmentPath, String vertexPath,
                        VertexFormat vertexFormat, List<String> samplers) {
        super(namespace, jsonPath, fragmentPath, vertexPath, vertexFormat, samplers);
    }

    public LazuliShader(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath,
                        VertexFormat vertexFormat, List<String> samplers) {
        super(jsonPath, fragmentPath, vertexPath, vertexFormat, samplers);
    }

    public LazuliShader(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath,
                        VertexFormat vertexFormat) {
        super(jsonPath, fragmentPath, vertexPath, vertexFormat, new ArrayList<>());
    }

    public LazuliShader(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath) {
        super(jsonPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, new ArrayList<>());
    }

    public LazuliShader(Identifier fragmentPath, Identifier vertexPath) {
        super(fragmentPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, new ArrayList<>());
    }

    public LazuliShader(Identifier fragmentPath, Identifier vertexPath, VertexFormat format) {
        super(fragmentPath, fragmentPath, vertexPath, format, new ArrayList<>());
    }

    public LazuliShader(Identifier fragmentPath) {
        super(fragmentPath, fragmentPath, Identifier.tryBuild("minecraft", "position_color_tex_lightmap"), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, new ArrayList<>());
    }


    public LazuliShader(JsonObject shaderJson, Identifier jsonPath) {
        super(shaderJson, jsonPath);
    }

    @Override
    public LazuliShader addDefaultUniforms() {

        return this;
    }

    @Override
    public void minecraftRegister() {

    }

    public LazuliShader register(){
        this.program = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(this.jsonId.withPrefix(this.vertexId.getNamespace()))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)

                .withFragmentShader(this.fragmentId.withPrefix("core/"))
                .withVertexShader(this.vertexId.withPrefix("core/"))
			    .withVertexBinding(0, vertexFormat)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                //TODO somehow connect LazuliBlend here VVVVVV

                .withDepthStencilState(Optional.empty())
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withCull(false)
                
                .build();

        LazuliResourceGenerator.registerShader(this);
        return this;
    }

    @Override
    public LazuliShader updateAutomaticUniforms() {
        if(this.hasTicksUniform){
            self().getUniformByNameOrDummy("Tick").set((float) LazuliClock.lerpedTicks());
        }
        if(this.hasTimeUniform){
            self().getUniformByNameOrDummy("Time").set((float) LazuliClock.lerpedSeconds());
        }
        return this;
    }

    @Override
    public String jsonPath(){return "core/";}

    @Override
    public String basePath() {
        return "/shaders/core/";
    }

    public RenderPipeline getProgram() {
        return program;
    }

    public AbstractUniformTemp getUniformByNameOrDummy(String name){
        return AbstractUniformTemp.getFromProgram(this.getProgram(), name);
    }

    @Override
    public JsonObject toJson() {
        JsonObject shaderJson = super.toJson();

        JsonObject blendModeJson = new JsonObject();
        blendModeJson.addProperty("func", blendMode.equation());
        blendModeJson.addProperty("srcrgb", blendMode.src());
        blendModeJson.addProperty("dstrgb", blendMode.dst());

        shaderJson.add("blend", blendModeJson);

        return shaderJson;
    }
}