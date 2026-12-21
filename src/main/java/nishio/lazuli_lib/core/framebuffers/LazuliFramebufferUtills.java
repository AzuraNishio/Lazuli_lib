package nishio.lazuli_lib.core.framebuffers;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.shaders.LazuliBlendMode;
import nishio.lazuli_lib.core.shaders.LazuliFramebufferShader;
import nishio.lazuli_lib.core.shaders.LazuliShader;
import nishio.lazuli_lib.internals.Lazuli_Lib;
import org.joml.Vector4f;

public class LazuliFramebufferUtills {
    private static RenderTarget swap;
    private static RenderTarget swap2;
    private static int resX;
    private static int resY;
    public static LazuliFramebufferShader copy;

    public static RenderTarget getSwapBuffer(){
        if (swap == null){
            Minecraft cli = Minecraft.getInstance();
            //swap = new TextureTarget(cli.getMainRenderTarget().viewWidth, cli.getMainRenderTarget().viewHeight, true, true);
        }
        return swap;
    }

    public static RenderTarget getSwapBuffer2(){
        if (swap2 == null){
            Minecraft cli = Minecraft.getInstance();
            //swap2 = new TextureTarget(cli.getMainRenderTarget().viewWidth, cli.getMainRenderTarget().viewHeight, true, true);
        }
        return swap2;
    }

    public static RenderTarget copyToSwap(RenderTarget in){
//        getSwapBuffer().clear(false);
//        getSwapBuffer().bindWrite(false);
//        in.bindRead();
        copy.renderToFramebuffer(0, in, getSwapBuffer());
        return getSwapBuffer();
    }

    public static RenderTarget copyToSwap2(RenderTarget in){
//        getSwapBuffer().clear(false);
//        getSwapBuffer2().bindWrite(false);
//        in.bindRead();
        copy.renderToFramebuffer(0, in, getSwapBuffer2());
        return getSwapBuffer2();
    }

    public static RenderTarget copyFromSwap(RenderTarget out){
//        out.bindWrite(false);
        copy.renderToFramebuffer(0, getSwapBuffer(), out);
        return getSwapBuffer();
    }

    public static RenderTarget copyFromSwap(RenderTarget out, boolean viewport){
//        out.bindWrite(viewport);
        copy.renderToFramebuffer(0, getSwapBuffer(), out);
        return getSwapBuffer();
    }

    public static void register() {
        copy = new LazuliFramebufferShader(
                Identifier.tryBuild(Lazuli_Lib.MOD_ID, "raw_copy")
        ).addDefaultUniforms().register();

        copy.doFastReloading = false;

        LazuliShaderRegistry.close();

        ClientTickEvents.START_CLIENT_TICK.register((t) ->{

//            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
//
//            if (resX != main.viewWidth || resY != main.viewHeight) {
//                resX = main.viewWidth;
//                resY = main.viewHeight;
//                if (swap != null){
//                    swap.resize(resX, resY, false);
//                }
//
//                if (swap2 != null){
//                    swap2.resize(resX, resY, false);
//                }
//            }
        });
    }
}
