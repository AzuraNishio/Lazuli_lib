package nishio.lazuli_lib.core.registry;
/* Handles registration of shaders and post processors. */

import nishio.lazuli_lib.internals.resources.LazuliResourceGenerator;

public class LazuliShaderRegistry {
    public static void close(){
        LazuliResourceGenerator.gen();
    }
}
