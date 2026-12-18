package nishio.lazuli_lib.core.shaders;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.internals.LazuliShaderTop;
import nishio.lazuli_lib.internals.LazulidefaultUniforms;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LazuliShader extends LazuliShaderTop<LazuliShader> {
    private LazuliBlendMode blendMode = LazuliBlendMode.DEFAULT;
    private ShaderProgram program;

    public LazuliShader setBlendMode(LazuliBlendMode blendMode) {
        this.blendMode = blendMode;
        return this;
    }

    public LazuliShader(String namespace, String jsonPath, String fragmentPath, String vertexPath,
                        VertexFormat vertexFormat, Map<String, LazuliUniform<?>> uniforms, List<String> samplers) {
        super(namespace, jsonPath, fragmentPath, vertexPath, vertexFormat, uniforms, samplers);
    }

    public LazuliShader(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath,
                        VertexFormat vertexFormat, Map<String, LazuliUniform<?>> uniforms, List<String> samplers) {
        super(jsonPath, fragmentPath, vertexPath, vertexFormat, uniforms, samplers);
    }

    public LazuliShader(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath,
                        VertexFormat vertexFormat) {
        super(jsonPath, fragmentPath, vertexPath, vertexFormat, new HashMap<>(), new ArrayList<>());
    }

    public LazuliShader(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath) {
        super(jsonPath, fragmentPath, vertexPath, VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, new HashMap<>(), new ArrayList<>());
    }

    public LazuliShader(Identifier fragmentPath, Identifier vertexPath) {
        super(fragmentPath, fragmentPath, vertexPath, VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, new HashMap<>(), new ArrayList<>());
    }

    public LazuliShader(Identifier fragmentPath) {
        super(fragmentPath, fragmentPath, Identifier.of("minecraft", "position_color_tex_lightmap"), VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, new HashMap<>(), new ArrayList<>());
    }

    public LazuliShader(JsonObject shaderJson, Identifier jsonPath) {
        super(shaderJson, jsonPath);
    }

    @Override
    public LazuliShader addDefaultUniforms() {
        for(LazuliUniform<?> u : LazulidefaultUniforms.defaultUniforms){
            uniforms.put(u.name, u);
        }
        return this;
    }

    @Override
    public void minecraftRegister() {
        if (jsonId.getNamespace() != "sodium") {
            CoreShaderRegistrationCallback.EVENT.register(ctx -> {
                ctx.register(jsonId, vertexFormat, shaderProgram -> {
                    this.program = shaderProgram;
                });
            });
        }
    }

    public LazuliShader register(){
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

    public ShaderProgram getProgram() {
        return program;
    }

    public LazuliShader setSampler(String sampler, Identifier texture) {
        LapisRenderer.setShaderTexture(samplers.indexOf(sampler), texture);
        return this;
    }

    public LazuliShader setUniform(String name, Object value) {
        uniforms.get(name).setShaderUniformGeneric(this.getProgram(), value);
        return this;
    }

    @Override
    public Uniform getUniformByNameOrDummy(String name){
        return getProgram().getUniformOrDefault(name);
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