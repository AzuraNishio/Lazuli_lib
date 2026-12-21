package nishio.lazuli_lib.internals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.world_rendering.LazuliVertex;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public abstract class LazuliShaderTop<T extends LazuliShaderTop<T>> {
    public Identifier vertexId;
    public Identifier fragmentId;
    public Boolean doFastReloading = true;
    protected final Identifier jsonId;
    protected final VertexFormat vertexFormat;
    protected final List<String> samplers;
    protected boolean hasTimeUniform = false;
    protected boolean hasTicksUniform = false;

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

    public abstract T addDefaultUniforms();
    //public abstract AbstractUniform getUniformByNameOrDummy(String name);

    @Deprecated
    public T addSampler(String s){
        this.samplers.add(s);
        return self();
    }

    public abstract void minecraftRegister();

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
}