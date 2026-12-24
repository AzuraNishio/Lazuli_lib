package nishio.lazuli_lib.core.shaders;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import nishio.lazuli_lib.core.registry.LazuliShaderRegistry;
import nishio.lazuli_lib.core.tools.LazuliShaderDevTools;
import nishio.lazuli_lib.internals.Lazuli_Lib;
import nishio.test_mod.TestModClient;

public class LazuliDefaultShaders {
        public static LazuliShader POSITION_COLOR;
        public static LazuliShader POSITION_TEXTURE;
        public static LazuliShader POSITION_TEXTURE_SPRITE_SHEET;
        public static LazuliShader WIREFRAME;


        public static void registerShaders() {
            POSITION_COLOR                = new LazuliShader(Lazuli_Lib.id("position_color"           ), Lazuli_Lib.id("position_color"), DefaultVertexFormat.POSITION_COLOR).register();
            WIREFRAME                     = new LazuliShader(Lazuli_Lib.id("wireframe"                ), Lazuli_Lib.id("position_tex"  ), DefaultVertexFormat.POSITION_TEX  ).register();
            POSITION_TEXTURE              = new LazuliShader(Lazuli_Lib.id("position_tex"             ), Lazuli_Lib.id("position_tex"  ), DefaultVertexFormat.POSITION_TEX  ).register();

            LazuliShaderRegistry.close();
        }
    }