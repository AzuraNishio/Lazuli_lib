package nishio.lazuli_lib.internals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.DynamicGpuDataStorageMapped;
import nishio.lazuli_lib.core.shaders.LazuliUniformType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public abstract class LazuliShaderTop<T extends LazuliShaderTop<T>> {
    public Identifier vertexId;
    public Identifier fragmentId;
    public Boolean doFastReloading = true;
    protected final Identifier jsonId;
    public final VertexFormat vertexFormat;
    protected final List<String> samplers;
    protected LazuliDynamicGpuDataLayout uniformDataLayout = LazuliDynamicGpuDataLayout.empty();
    private DynamicGpuDataStorageMapped<LazuliDynamicGpuDataLayout.LazuliDynamicGpuData> customUniforms;
    protected boolean hasTimeUniform = false;
    protected boolean hasTicksUniform = false;
    private boolean registered = false;
    private boolean hasUniforms = false;


    protected LazuliShaderTop(String namespace, String jsonPath, String fragmentPath, String vertexPath,
                              VertexFormat vertexFormat, List<String> samplers) {
        this.vertexId = Identifier.tryBuild(namespace, vertexPath);
        this.fragmentId = Identifier.tryBuild(namespace, fragmentPath);
        this.jsonId = Identifier.tryBuild(namespace, jsonPath);
        this.vertexFormat = vertexFormat;
        this.samplers = samplers;
    }

    protected LazuliShaderTop(Identifier jsonPath, Identifier fragmentPath, Identifier vertexPath,
                              VertexFormat vertexFormat, List<String> samplers) {
        this.vertexId = vertexPath;
        this.fragmentId = fragmentPath;
        this.jsonId = jsonPath;
        this.vertexFormat = vertexFormat;
        this.samplers = samplers;
    }

    protected LazuliShaderTop(JsonObject shaderJson, Identifier jsonPath) {
        this.vertexId = Identifier.tryParse(shaderJson.get("vertex").getAsString());
        this.fragmentId = Identifier.tryParse(shaderJson.get("fragment").getAsString());
        this.jsonId = jsonPath;
        this.vertexFormat = DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP;
        this.samplers = new ArrayList<>();
        for (JsonElement samplerElement :shaderJson.get("samplers").getAsJsonArray().asList()){
            this.samplers.add(samplerElement.getAsJsonObject().get("name").getAsString());
        }

        for (JsonElement uniformElement : shaderJson.get("uniforms").getAsJsonArray().asList()) {
            JsonObject uniformObject = uniformElement.getAsJsonObject();
            String name = uniformObject.get("name").getAsString();
            String type = uniformObject.get("type").getAsString();
            int count = uniformObject.get("count").getAsInt();
            float[] values = new float[count];
            List<JsonElement> valueList = uniformObject.get("values").getAsJsonArray().asList();
            for (int i = 0; i < valueList.size(); i++) {
                values[i] = valueList.get(i).getAsFloat();
            }
            //TODO something something
        }
    }

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }


    public abstract T updateAutomaticUniforms();

    public T addSampler(String s){
        if (registered) throw new IllegalStateException("You CAN NOT add samplers to a shader after it has been registered, OKAY? >:3");
        this.samplers.add(s);
        return self();
    }

    public void minecraftRegister(){
        this.registered = true;
    };

    public Identifier vertexId() { return vertexId; }
    public Identifier jsonId() { return jsonId; }
    public Identifier fragmentId() { return fragmentId; }

    public abstract String jsonPath();

    public abstract String basePath();

    public List<String> getVertexAttributesNames() {
        //TODO make this here actually work with "this.vertexFormat.getElements()"
        return new ArrayList<>();
    }


    public void reload(ResourceManager resourceManager) { }


    public JsonObject toJson() {
        JsonObject shaderJson = new JsonObject();

        // Adding the vertex and fragment shaders
        shaderJson.addProperty("vertex", this.vertexId().toString());
        shaderJson.addProperty("fragment", this.fragmentId().toString());

        // Adding Attributes
        JsonArray attributesJson = new JsonArray();
        for (String attribute : this.getVertexAttributesNames()) {
            attributesJson.add(attribute);
        }
        shaderJson.add("attributes", attributesJson);

        // Adding Samplers
        JsonArray samplersJson = new JsonArray();
        for (String sampler : this.samplers) {
            JsonObject samplerJson = new JsonObject();
            samplerJson.addProperty("name", sampler);
            samplersJson.add(samplerJson);
        }
        shaderJson.add("samplers", samplersJson);

        // Adding Uniforms
        JsonArray uniformJson = new JsonArray();

        shaderJson.add("uniforms", uniformJson);

        return shaderJson;
    }

    public T addUniform(String name, LazuliUniformType type) {
        if (registered) throw new IllegalStateException("Cannot add uniforms when shader is already registered! >~< ");
        hasUniforms = true;
        this.uniformDataLayout.addUniform(name, type);
        return (T) this;
    }

    public boolean hasUniforms(){
        return this.hasUniforms;
    }

    public T register(){
        if (registered) throw new IllegalStateException("Uhhh you should NOT be registering a shader twice OwO");

        return (T) this;
    }

    public GpuBufferSlice writeUniforms(Map<String, Object> uniforms) {
        if (this.customUniforms == null){
            this.customUniforms = new DynamicGpuDataStorageMapped<>(
                    "LazuliCustomUniforms",
                    this.uniformDataLayout.size(),
                    128,
                    3
            );
        }
        return this.customUniforms.writeData(this.uniformDataLayout.buildPacket(uniforms));
    }

    public boolean isRegistered() {
        return registered;
    }

    public boolean uniformExists(String uniform) {
        return this.uniformDataLayout.uniforms().containsKey(uniform);
    }

    public List<String> getUniforms() {
        return this.uniformDataLayout.uniform_order();
    }

    public LazuliUniformType getUniformType(String name) {
        return this.uniformDataLayout.uniforms().get(name);
    }

    public void closeUniforms(){
    };

    public boolean hasSampler(String uniformName) {
        return this.samplers.contains(uniformName);
    }

    public List<String> getSamplers() {
        return this.samplers;
    }
}