package nishio.test_mod;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.shaders.LazuliFramebufferShader;
import nishio.lazuli_lib.core.shaders.LazuliShader;
import nishio.lazuli_lib.core.shaders.LazuliSimplePostShader;
import nishio.lazuli_lib.core.tools.LazuliShaderDevTools;

public class TestModShaders {
    public static LazuliShader RIPPLES_GEOMETRY_SHADER;
    public static LazuliShader TEST;
    public static LazuliFramebufferShader RIPPLES_FRAMEBUFFER_SHADER;
    public static LazuliShader RED_FRAMEBUFFER_SHADER;
    public static LazuliFramebufferShader WHITE_SHADER;
    public static LazuliSimplePostShader TEST_PASS;

    public static void registerShaders() {
        LazuliShaderDevTools.enableFastShaderReloading();
        LazuliShaderDevTools.enableGlCompilerErrorMessages();

        TEST = new LazuliShader(TestModClient.id("test"), TestModClient.id("test"), DefaultVertexFormat.POSITION_COLOR).register();
        TEST_PASS = new LazuliSimplePostShader(TestModClient.id("test")).register();

        //RED_FRAMEBUFFER_SHADER = new LazuliShader(TestModClient.id("red"), Lazuli_Lib.id("full_screen"), DefaultVertexFormat.POSITION).register();
        LazuliShaderRegistry.close();
    }
}