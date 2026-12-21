package nishio.lazuli_lib.core.shaders;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.framebuffers.LazuliFramebufferUtills;
import nishio.lazuli_lib.core.miscellaneous.LazuliClock;
import nishio.lazuli_lib.core.world_rendering.LapisRenderer;
import nishio.lazuli_lib.internals.*;
import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec2;

public class LazuliFramebufferShader extends LazuliShaderTop<LazuliFramebufferShader> {
    private LazuliBlendMode blendMode;
    private LazuliTrueFramebufferShader processor;

    public LazuliFramebufferShader(Identifier fragmentPath, Identifier vertexPath, LazuliBlendMode blendMode,
                                   List<String> samplers) {
        super(fragmentPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION, samplers);
        this.blendMode = blendMode;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }

    public LazuliFramebufferShader(Identifier fragmentPath, Identifier vertexPath, LazuliBlendMode blendMode) {
        super(fragmentPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION, new ArrayList<>());
        this.blendMode = blendMode;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }

    public LazuliFramebufferShader(Identifier fragmentPath, Identifier vertexPath) {
        super(fragmentPath, fragmentPath, vertexPath, DefaultVertexFormat.POSITION, new ArrayList<>());
        this.blendMode = LazuliBlendMode.DEFAULT;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }


    public LazuliFramebufferShader(Identifier fragmentPath) {
        super(fragmentPath, fragmentPath, Identifier.tryBuild(Lazuli_Lib.MOD_ID, "full_screen"), DefaultVertexFormat.POSITION, new ArrayList<>());
        this.blendMode = LazuliBlendMode.DEFAULT;
        this.samplers.add("InputColor");
        this.samplers.add("InputDepth");
    }

    @Override
    public LazuliFramebufferShader updateAutomaticUniforms() {

        return this;
    }

    @Override
    public LazuliFramebufferShader addDefaultUniforms() {

        return this;
    }

    @Override
    public void reload(ResourceManager resourceManager){
        //this.getProgram().reload(resourceManager);
    }

    @Override
    public void minecraftRegister() {
        LazuliPostProcessingRegistry.register((client, factory) -> {
            //RenderTarget framebuffer = client.getMainRenderTarget();

            try {
                processor = new LazuliTrueFramebufferShader(Minecraft.getInstance().getResourceManager(), fragmentId);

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
    public Identifier jsonId(){return Identifier.tryBuild("minecraft", fragmentId.getPath());}

    public LazuliTrueFramebufferShader getProgram() {
        return processor;
    }

    public LazuliFramebufferShader setBlendMode(LazuliBlendMode mode){
        this.blendMode = mode;
        return this;
    }

    public void renderToFramebuffer(float tickDelta, RenderTarget inBuffer, RenderTarget outBuffer) {
        getProgram().render(tickDelta, inBuffer, outBuffer);
    }

    public void renderToFramebuffer(float tickDelta, RenderTarget inBuffer, RenderTarget outBuffer, Vec2 A, Vec2 B, Vec2 C, Vec2 D) {
        getProgram().render(tickDelta, inBuffer, outBuffer, A, B, C, D);
    }

    public void renderToFramebuffer(float tickDelta, RenderTarget outBuffer) {
        getProgram().render(tickDelta, outBuffer);
    }

    public void renderToFramebuffer(float tickDelta, RenderTarget outBuffer, Vec2 A, Vec2 B, Vec2 C, Vec2 D) {
        getProgram().render(tickDelta, outBuffer, A, B, C, D);
    }

    public void renderToScreen(float tickDelta) {
        RenderTarget main = null; //Minecraft.getInstance().getMainRenderTarget();
        LazuliFramebufferUtills.copyToSwap(main);
        getProgram().render(tickDelta, LazuliFramebufferUtills.getSwapBuffer(), main, true);
    }

    public void renderToScreen() {
        RenderTarget main = null; //Minecraft.getInstance().getMainRenderTarget();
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