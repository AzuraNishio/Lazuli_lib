package nishio.lazuli_lib.core.shaders;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.internals.LazuliLog;
import nishio.lazuli_lib.internals.LazuliShaderTop;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

import java.util.*;

public class LazuliShader extends LazuliShaderTop<LazuliShader> {
    private BindGroupLayout CUSTOM_UNIFORMS_GROUP;
    private BlendFunction blendMode = BlendFunction.TRANSLUCENT;
    private RenderPipeline.Snippet programSnippet;
    private final Map<LapisRenderer.FixedRenderState, RenderPipeline> pipelines = new HashMap<>();

    public LazuliShader setBlendMode(BlendFunction blendMode) {
        this.blendMode = blendMode;
        return this;
    }

    public LazuliShader(Identifier fragmentPath, Identifier vertexPath,
                        VertexFormat vertexFormat) {
        super(fragmentPath.withPrefix(vertexPath.getPath()), fragmentPath, vertexPath, vertexFormat, new ArrayList<>());
    }

    public LazuliShader(Identifier fragmentPath,
                        VertexFormat vertexFormat) {
        Identifier vertexPath = null;
        super(fragmentPath.withPrefix(vertexPath.getPath()), fragmentPath, vertexPath, vertexFormat, new ArrayList<>());
    }



    public LazuliShader(JsonObject shaderJson, Identifier jsonPath) {
        super(shaderJson, jsonPath);
    }


    @Override
    public void reload(ResourceManager resourceManager) {

    }
    @Override
    public void minecraftRegister(){
        super.minecraftRegister();

        // Build BindGroupLayout
        var builder = BindGroupLayout.builder();

        if (this.hasUniforms()) {
            // UNIFORM_BUFFER is used to pass floats, vec3, yada yada...
            builder = builder.withUniform("LazuliCustomUniforms", UniformType.UNIFORM_BUFFER);
        }


        CUSTOM_UNIFORMS_GROUP = builder.build();

        var snippet_builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                // Basic uniforms for world rendering
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withFragmentShader(this.fragmentId.withPrefix("core/"))
                .withVertexShader(this.vertexId.withPrefix("core/"))
                .withVertexBinding(0, vertexFormat)

                // Note that this simply does not matter at all
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(this.blendMode));


        if (this.hasUniforms()){
            snippet_builder = snippet_builder.withBindGroupLayout(CUSTOM_UNIFORMS_GROUP);
        }

        for (String sampler : this.samplers){
            snippet_builder = snippet_builder.withBindGroupLayout(BindGroupLayout.builder().withUniform(sampler, UniformType.COMBINED_IMAGE_SAMPLER).build());
        }

        this.programSnippet = snippet_builder.buildSnippet();
    }


    @Override
    public LazuliShader register(){
        super.register();

        LazuliResourceGenerator.registerShader(this);
        return this;
    }

    @Override
    public LazuliShader updateAutomaticUniforms() {

        return this;
    }

    @Override
    public String jsonPath(){return "core/";}

    @Override
    public String basePath() {
        return "/shaders/core/";
    }

    @Override
    public JsonObject toJson() {
        JsonObject shaderJson = super.toJson();

        JsonObject blendModeJson = new JsonObject();
//        blendModeJson.addProperty("func", blendMode.equation());
//        blendModeJson.addProperty("srcrgb", blendMode.src());
//        blendModeJson.addProperty("dstrgb", blendMode.dst());

        shaderJson.add("blend", blendModeJson);

        return shaderJson;
    }

    public RenderPipeline getProgram(LapisRenderer.FixedRenderState state) {
        return pipelines.computeIfAbsent(state, s ->
                RenderPipeline.builder(this.programSnippet)
                        .withLocation(this.fragmentId.withPrefix(this.vertexId.getNamespace()).withPrefix(state.toString()))
                .withCull(s.cull())
                .withDepthStencilState(s.depth_test()? Optional.of(DepthStencilState.DEFAULT) : Optional.empty())
                .build());
    }
}