package nishio.lazuli_lib.core.shaders;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec2f;
import nishio.lazuli_lib.core.framebuffers.LazuliFramebufferUtills;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.internals.*;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LazuliFramebufferShader extends LazuliShaderTop<LazuliFramebufferShader> {
    private LazuliBlendMode blendMode;
    private LazuliTrueFramebufferShader processor;

    public LazuliFramebufferShader(Identifier fragmentPath, Identifier vertexPath, LazuliBlendMode blendMode,
                                   Map<String, LazuliUniform<?>> uniforms, List<String> samplers) {
        super(fragmentPath, fragmentPath, vertexPath, VertexFormats.POSITION, uniforms, samplers);
        this.blendMode = blendMode;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }

    public LazuliFramebufferShader(Identifier fragmentPath, Identifier vertexPath, LazuliBlendMode blendMode) {
        super(fragmentPath, fragmentPath, vertexPath, VertexFormats.POSITION, new HashMap<>(), new ArrayList<>());
        this.blendMode = blendMode;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }

    public LazuliFramebufferShader(Identifier fragmentPath, Identifier vertexPath) {
        super(fragmentPath, fragmentPath, vertexPath, VertexFormats.POSITION, new HashMap<>(), new ArrayList<>());
        this.blendMode = LazuliBlendMode.DEFAULT;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }


    public LazuliFramebufferShader(Identifier fragmentPath) {
        super(fragmentPath, fragmentPath, Identifier.of(Lazuli_Lib.MOD_ID, "full_screen"), VertexFormats.POSITION, new HashMap<>(), new ArrayList<>());
        this.blendMode = LazuliBlendMode.DEFAULT;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }

    @Override
    public LazuliFramebufferShader updateAutomaticUniforms() {
        if(this.hasTicksUniform){
            self().getUniformByNameOrDummy("Tick").set((float) LazuliClock.lerpedTicks());
        }
        if(this.hasTimeUniform){
            self().getUniformByNameOrDummy("Time").set((float) LazuliClock.lerpedSeconds());
        }
        return this;
    }

    @Override
    public LazuliFramebufferShader addDefaultUniforms() {
        for(LazuliUniform<?> u : LazulidefaultUniforms.defaultFramebufferUniforms){
            uniforms.put(u.name, u);
        }
        return this;
    }

    @Override
    public void reload(ResourceManager resourceManager){
        this.getProgram().reload(resourceManager);
    }

    @Override
    public void minecraftRegister() {
        LazuliPostProcessingRegistry.register((client, factory) -> {
            Framebuffer framebuffer = client.getFramebuffer();

            try {
                processor = new LazuliTrueFramebufferShader(MinecraftClient.getInstance().getResourceManager(), fragmentId);

                LazuliLog.Shaders.info("Post-processing shader '{}' registered in callback.", fragmentId.getPath());

            } catch (IOException e) {
                LazuliLog.Shaders.error("Failed to load post-processing shader: {} <============================================================================================", fragmentId.getPath());
                LazuliLog.Shaders.error("================================================[stack trace]================================================");
                e.printStackTrace();
                LazuliLog.Shaders.error("================================================[  closing  ]================================================");
            }
        });
    }

    public LazuliFramebufferShader register(){
        LazuliResourceGenerator.registerShader(this);
        return this;
    }

    @Override
    public String jsonPath(){return "program/";}

    @Override
    public String basePath() {
        return "/shaders/program/";
    }

    @Override
    public Identifier jsonId(){return Identifier.of("minecraft", fragmentId.getPath());}

    public LazuliTrueFramebufferShader getProgram() {
        return processor;
    }

    public LazuliFramebufferShader setBlendMode(LazuliBlendMode mode){
        this.blendMode = mode;
        return this;
    }

    @Override
    public Uniform getUniformByNameOrDummy(String name){
        return getProgram().getProgram().getUniformByNameOrDummy(name);
    }

    public void renderToFramebuffer(float tickDelta, Framebuffer inBuffer, Framebuffer outBuffer) {
        getProgram().render(tickDelta, inBuffer, outBuffer);
    }

    public void renderToFramebuffer(float tickDelta, Framebuffer inBuffer, Framebuffer outBuffer, Vec2f A, Vec2f B, Vec2f C, Vec2f D) {
        getProgram().render(tickDelta, inBuffer, outBuffer, A, B, C, D);
    }

    public void renderToFramebuffer(float tickDelta, Framebuffer outBuffer) {
        getProgram().render(tickDelta, outBuffer);
    }

    public void renderToFramebuffer(float tickDelta, Framebuffer outBuffer, Vec2f A, Vec2f B, Vec2f C, Vec2f D) {
        getProgram().render(tickDelta, outBuffer, A, B, C, D);
    }

    public void renderToScreen(float tickDelta) {
        Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
        LazuliFramebufferUtills.copyToSwap(main);
        getProgram().render(tickDelta, LazuliFramebufferUtills.getSwapBuffer(), main, true);
    }

    public void renderToScreen() {
        Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
        LazuliFramebufferUtills.copyToSwap(main);
        getProgram().render(0, LazuliFramebufferUtills.getSwapBuffer(), main, true);
    }

    public LazuliFramebufferShader setSampler(String sampler, Identifier texture) {
        LapisRenderer.setShaderTexture(samplers.indexOf(sampler), texture);
        return this;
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