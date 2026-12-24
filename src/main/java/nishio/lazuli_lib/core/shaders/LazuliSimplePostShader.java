package nishio.lazuli_lib.core.shaders;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.*;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;
import nishio.lazuli_lib.internals.LazuliShaderTop;
import nishio.lazuli_lib.internals.Lazuli_Lib;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static net.minecraft.client.renderer.LevelTargetBundle.MAIN_TARGET_ID;

public class LazuliSimplePostShader extends LazuliShaderTop<LazuliSimplePostShader> {
    private BindGroupLayout CUSTOM_UNIFORMS_GROUP;
    private BlendFunction blendMode = BlendFunction.TRANSLUCENT;
    public Map<String, Object> uniforms = new HashMap<>();
    public MappableRingBuffer uniformUbo;

    public class LazuliPostShaderReloadListener implements IdentifiableResourceReloadListener {
        @Override
        public Identifier getFabricId() {
            return Identifier.fromNamespaceAndPath("kawaii4200", "reload");
        }

        @Override
        public CompletableFuture<Void> reload(SharedState state, Executor prepareExecutor, PreparationBarrier barrier, Executor applyExecutor) {
            return CompletableFuture
                    .runAsync(() -> {
                    }, prepareExecutor)
                    .thenCompose(barrier::wait)
                    .thenRunAsync(() -> {

                        if (uniformUbo != null) {
                            uniformUbo.close();
                        }
                        uniformUbo = null;
                    }, applyExecutor);
        }
    }

    public LazuliSimplePostShader setBlendMode(BlendFunction blendMode) {
        this.blendMode = blendMode;
        return this;
    }

    public LazuliSimplePostShader(Identifier fragmentPath, Identifier vertexPath) {
        super(fragmentPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION_COLOR, new ArrayList<>());
    }

    public LazuliSimplePostShader(Identifier fragmentPath) {
        Identifier vertexPath = Lazuli_Lib.id("screentriangle");
        super(fragmentPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION_COLOR, new ArrayList<>());
    }

    private MappableRingBuffer getUniformUbo(){
        if (uniformUbo == null) {
            uniformUbo = new MappableRingBuffer(
                    this.jsonId::toString,
                    130,
                    this.uniformDataLayout.size()
            );
        }
        return uniformUbo;
    }

    public LazuliSimplePostShader(JsonObject shaderJson, Identifier jsonPath) {
        super(shaderJson, jsonPath);
    }


    @Override
    public void reload(ResourceManager resourceManager) {

    }
    @Override
    public void minecraftRegister(){
        super.minecraftRegister();
    }


    @Override
    public LazuliSimplePostShader register(){
        super.register();

        LazuliResourceGenerator.registerShader(this);

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
                .registerReloadListener(new LazuliPostShaderReloadListener());

        return this;
    }

    @Override
    public LazuliSimplePostShader updateAutomaticUniforms() {

        return this;
    }

    @Override
    public String jsonPath(){return "core/";}

    @Override
    public String basePath() {
        return "/shaders/program/";
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = new JsonObject();

        // region fist pass
        JsonObject pass1 = new JsonObject();

        // Adding the vertex and fragment shaders
        pass1.addProperty("vertex_shader"  , this.vertexId().withPrefix("program/").toString());
        pass1.addProperty("fragment_shader", this.fragmentId().withPrefix("program/").toString());
        pass1.addProperty("output", "swap");

        JsonArray inputs = new JsonArray();
        JsonObject InSampler = new JsonObject();

        InSampler.addProperty("sampler_name", "In");
        InSampler.addProperty("target", "minecraft:main");

        inputs.add(InSampler);

        pass1.add("inputs", inputs);

        // Adding Uniforms
        JsonObject uniforms = new JsonObject();
        JsonArray lazuliCustomUniforms = new JsonArray();

        for (String uniform : this.getUniforms()){
            LazuliUniformType type = getUniformType(uniform);
            JsonObject uniformJson = new JsonObject();
            uniformJson.addProperty("name", uniform);
            uniformJson.addProperty("type", type.toString().toLowerCase());

            switch (type){
                case FLOAT -> uniformJson.addProperty("value", 1f);
                case VEC2 -> {
                    var a = new JsonArray();
                    a.add(1f);
                    a.add(1f);
                    uniformJson.add("value",a);
                }
                case VEC3 -> {
                    var a = new JsonArray();
                    a.add(1f);
                    a.add(1f);
                    a.add(1f);
                    uniformJson.add("value",a);
                }
                case VEC4 -> {
                    var a = new JsonArray();
                    a.add(1f);
                    a.add(1f);
                    a.add(1f);
                    a.add(1f);
                    uniformJson.add("value",a);
                }
            }
            lazuliCustomUniforms.add(uniformJson);
        }

        uniforms.add("LazuliCustomUniforms", lazuliCustomUniforms);
        pass1.add("uniforms", uniforms);
        //endregion

        // region second pass
        JsonObject pass2 = new JsonObject();

        // Adding the vertex and fragment shaders
        pass2.addProperty("vertex_shader"  , "lazuli_lib:program/screentriangle");
        pass2.addProperty("fragment_shader", "lazuli_lib:program/blitz");
        pass2.addProperty("output", "minecraft:main");

        inputs = new JsonArray();
        InSampler = new JsonObject();

        InSampler.addProperty("sampler_name", "In");
        InSampler.addProperty("target", "swap");

        inputs.add(InSampler);

        pass2.add("inputs", inputs);

        // Adding Uniforms
        uniforms = new JsonObject();

        pass2.add("uniforms", uniforms);
        //endregion


        JsonArray passes = new JsonArray();
        passes.add(pass1);
        passes.add(pass2);

        json.add("passes", passes);

        JsonObject targets = new JsonObject();
        targets.add("swap", new JsonObject());
        json.add("targets", targets);

        return json;
    }


    public void render(){
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer gameRenderer = minecraft.gameRenderer;

        PostChain postChain = minecraft.getShaderManager().getPostChain(
                Identifier.withDefaultNamespace("%s/%s".formatted(this.fragmentId.getNamespace(), this.fragmentId.getPath())),
                LevelTargetBundle.MAIN_TARGETS
        );

        if (postChain == null) return;

        if (this.hasUniforms()) {
            this.getUniformUbo().rotate();

            var encoder = RenderSystem.getDevice().createCommandEncoder();

            if (this.uniformUbo.currentBuffer().isClosed()) return;
            try (GpuBufferSlice.MappedView view = this.getUniformUbo().currentBuffer().map( false, true)) {
                this.uniformDataLayout.buildPacket(uniforms).write(view.data());
            }

            postChain.passes.get(0).customUniforms.put("LazuliCustomUniforms", this.getUniformUbo().currentBuffer());
        }
        FrameGraphBuilder frame = new FrameGraphBuilder();
        var mainTarget = gameRenderer.mainRenderTarget();

        var targets = PostChain.TargetBundle.of(
                MAIN_TARGET_ID,
                frame.importExternal("main", mainTarget)
        );

        postChain.addToFrame(frame, mainTarget.width, mainTarget.height, targets);
        frame.execute(gameRenderer.resourcePool);
    }

    public void setUniform(String name, float value) {uniforms.put(name, value);}
    public void setUniform(String name, double value) {uniforms.put(name, (float) value);}
    public void setUniform(String name, int value) {uniforms.put(name, value);}
    public void setUniform(String name, Matrix4f value) {uniforms.put(name, value);}
    public void setUniform(String name, Vector4f value) {uniforms.put(name, value);}
    public void setUniform(String name, float a, float b, float c, float d) {uniforms.put(name, new Vector4f(a, b, c, d));}
    public void setUniform(String name, double a, double b, double c, double d) {uniforms.put(name, new Vector4f((float) a, (float) b, (float) c, (float) d));}
    public void setUniform(String name, Vector3f value) {uniforms.put(name, value);}
    public void setUniform(String name, Vec3 value) {uniforms.put(name, value.toVector3f());}
    public void setUniform(String name, float a, float b, float c) {uniforms.put(name, new Vector3f(a, b, c));}
    public void setUniform(String name, double a, double b, double c) {uniforms.put(name, new Vector3f((float) a, (float) b, (float) c));}
    public void setUniform(String name, Vector2f value) {uniforms.put(name, value);}
    public void setUniform(String name, float a, float b) {uniforms.put(name, new Vector2f(a, b));}
    public void setUniform(String name, double a, double b) {uniforms.put(name, new Vector2f((float) a, (float) b));}

}