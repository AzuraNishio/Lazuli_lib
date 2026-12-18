package nishio.lazuli_lib.internals.native_renderer_bridge;

public interface NativeShaderProgram {

    // Load must delete existing shader and reload if it already exists
    void load(String fragment_code, String vertex_code) throws LazuliShaderError;
    boolean isReady();
    void close();

    void enable();
    
    void disable();
}
